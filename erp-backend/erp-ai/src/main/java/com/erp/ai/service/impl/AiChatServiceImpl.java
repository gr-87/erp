package com.erp.ai.service.impl;

import com.erp.ai.client.DashScopeClient;
import com.erp.ai.domain.dto.*;
import com.erp.ai.domain.vo.ChatHistoryVO;
import com.erp.ai.domain.vo.ChatMessageVO;
import com.erp.ai.memory.RedisChatMemory;
import com.erp.ai.service.AiChatService;
import com.erp.ai.tools.ToolExecutor;
import com.erp.framework.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AI聊天服务实现
 * 使用 DashScope API 手动处理 Function Calling
 */
@Service
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class AiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatServiceImpl.class);
    private static final int MAX_TOOL_CALLS = 5; // 最大工具调用次数，防止无限循环

    private final DashScopeClient dashScopeClient;
    private final ToolExecutor toolExecutor;
    private final RedisChatMemory redisChatMemory;

    public AiChatServiceImpl(DashScopeClient dashScopeClient, 
                             ToolExecutor toolExecutor,
                             RedisChatMemory redisChatMemory) {
        this.dashScopeClient = dashScopeClient;
        this.toolExecutor = toolExecutor;
        this.redisChatMemory = redisChatMemory;
    }

    @Override
    public String chat(String conversationId, String message) {
        String userId = getUserId();
        String sessionId = getOrCreateSessionId(conversationId, userId, message);
        
        try {
            // 构建消息列表
            List<ChatMessage> messages = buildMessages(sessionId, message);
            
            // 执行聊天（可能包含多轮工具调用）
            String response = executeChatWithTools(messages);
            
            // 保存对话历史
            redisChatMemory.addMessage(sessionId, "user", message);
            redisChatMemory.addMessage(sessionId, "assistant", response);
            redisChatMemory.updateChatActivity(userId, sessionId);
            
            return response;
        } catch (Exception e) {
            log.error("AI 聊天失败: {}", e.getMessage());
            return "抱歉，AI服务暂时不可用，请稍后再试。错误信息：" + e.getMessage();
        }
    }

    @Override
    public Flux<String> chatStream(String conversationId, String message) {
        String userId = getUserId();
        String sessionId = getOrCreateSessionId(conversationId, userId, message);
        
        // 更新会话活动时间
        redisChatMemory.updateChatActivity(userId, sessionId);
        
        try {
            // 构建消息列表
            List<ChatMessage> messages = buildMessages(sessionId, message);
            
            return Flux.create(sink -> {
                try {
                    // 如果是新会话，先发送会话ID
                    if (conversationId == null || conversationId.isEmpty()) {
                        sink.next("[CHAT_ID:" + sessionId + "]");
                    }
                    
                    // 执行聊天并流式输出
                    String response = executeChatWithToolsStreaming(messages, sink);
                    
                    // 保存对话历史
                    redisChatMemory.addMessage(sessionId, "user", message);
                    redisChatMemory.addMessage(sessionId, "assistant", response);
                    
                    sink.complete();
                } catch (Exception e) {
                    log.error("AI 流式聊天失败: {}", e.getMessage());
                    sink.error(e);
                }
            });
        } catch (Exception e) {
            log.error("AI 流式聊天初始化失败: {}", e.getMessage());
            return Flux.just("抱歉，AI服务暂时不可用：" + e.getMessage());
        }
    }
    
    /**
     * 执行聊天（流式输出，包含工具调用处理）
     */
    private String executeChatWithToolsStreaming(List<ChatMessage> messages, reactor.core.publisher.FluxSink<String> sink) {
        int toolCallCount = 0;
        StringBuilder fullResponse = new StringBuilder();
        
        while (toolCallCount < MAX_TOOL_CALLS) {
            // 构建请求
            DashScopeChatRequest request = DashScopeChatRequest.builder()
                    .messages(messages)
                    .tools(toolExecutor.getToolDefinitions())
                    .parallelToolCalls(true)
                    .temperature(0.7)
                    .build();
            
            // 调用 API
            DashScopeChatResponse response = dashScopeClient.chat(request).block();
            
            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                String errorMsg = "抱歉，AI 服务返回了空响应";
                streamText(errorMsg, sink);
                return errorMsg;
            }
            
            DashScopeChatResponse.Choice choice = response.getChoices().get(0);
            ChatMessage assistantMessage = choice.getMessage();
            
            // 检查是否有工具调用
            if (assistantMessage.getToolCalls() != null && !assistantMessage.getToolCalls().isEmpty()) {
                // 添加 assistant 消息到历史
                messages.add(assistantMessage);
                
                // 显示工具调用提示
                String toolHint = "\n\n🔧 正在查询数据...\n\n";
                streamText(toolHint, sink);
                
                // 执行所有工具调用
                for (ToolCall toolCall : assistantMessage.getToolCalls()) {
                    String toolName = toolCall.getFunction().getName();
                    String arguments = toolCall.getFunction().getArguments();
                    
                    log.info("调用工具: {}", toolName);
                    String toolResult = toolExecutor.executeTool(toolName, arguments);
                    
                    // 添加工具结果到消息列表
                    messages.add(ChatMessage.tool(toolCall.getId(), toolName, toolResult));
                }
                
                toolCallCount++;
                // 继续循环，再次调用 API
            } else {
                // 没有工具调用，流式输出最终结果
                String content = assistantMessage.getContent();
                streamText(content, sink);
                fullResponse.append(content);
                return fullResponse.toString();
            }
        }
        
        String errorMsg = "抱歉，工具调用次数超过限制";
        streamText(errorMsg, sink);
        return errorMsg;
    }
    
    /**
     * 流式输出文本
     */
    private void streamText(String text, reactor.core.publisher.FluxSink<String> sink) {
        if (text == null || text.isEmpty()) {
            return;
        }
        
        for (char c : text.toCharArray()) {
            sink.next(String.valueOf(c));
            try {
                Thread.sleep(2); // 2ms 延迟
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    @Override
    public String createNewChat() {
        try {
            String userId = getUserId();
            String chatId = generateChatId();
            
            log.info("创建新会话: userId={}, chatId={}", userId, chatId);
            
            // 保存到历史记录
            redisChatMemory.saveToHistory(userId, chatId, "新对话");
            
            return chatId;
        } catch (Exception e) {
            log.error("创建新会话失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建新会话失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ChatHistoryVO> getChatHistory() {
        String userId = getUserId();
        List<RedisChatMemory.ChatHistoryItem> historyItems = redisChatMemory.getChatHistory(userId);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        
        return historyItems.stream()
                .map(item -> {
                    LocalDateTime dateTime = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(item.timestamp()), 
                        ZoneId.systemDefault()
                    );
                    return new ChatHistoryVO(
                        item.chatId(),
                        item.title(),
                        item.timestamp(),
                        dateTime.format(formatter)
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessageVO> getChatMessages(String conversationId) {
        List<RedisChatMemory.ChatMessageItem> messages = redisChatMemory.getAllMessages(conversationId);
        
        return messages.stream()
                .map(msg -> new ChatMessageVO(msg.role(), msg.content(), msg.timestamp()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteChat(String conversationId) {
        String userId = getUserId();
        redisChatMemory.deleteChat(userId, conversationId);
    }

    @Override
    public void renameChat(String conversationId, String newTitle) {
        redisChatMemory.renameChat(conversationId, newTitle);
    }

    // ==================== 私有方法 ====================

    /**
     * 构建消息列表（包含历史消息）
     */
    private List<ChatMessage> buildMessages(String sessionId, String userMessage) {
        List<ChatMessage> messages = new ArrayList<>();
        
        // 添加系统消息
        messages.add(dashScopeClient.getSystemMessage());
        
        // 添加历史消息
        List<RedisChatMemory.ChatMessageItem> history = redisChatMemory.getAllMessages(sessionId);
        for (RedisChatMemory.ChatMessageItem item : history) {
            messages.add(ChatMessage.builder()
                    .role(item.role())
                    .content(item.content())
                    .build());
        }
        
        // 添加当前用户消息
        messages.add(ChatMessage.user(userMessage));
        
        return messages;
    }

    /**
     * 执行聊天（非流式，包含工具调用处理）
     */
    private String executeChatWithTools(List<ChatMessage> messages) {
        int toolCallCount = 0;
        
        while (toolCallCount < MAX_TOOL_CALLS) {
            // 构建请求
            DashScopeChatRequest request = DashScopeChatRequest.builder()
                    .messages(messages)
                    .tools(toolExecutor.getToolDefinitions())
                    .parallelToolCalls(true)
                    .temperature(0.7)
                    .build();
            
            // 调用 API
            DashScopeChatResponse response = dashScopeClient.chat(request).block();
            
            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                return "抱歉，AI 服务返回了空响应";
            }
            
            DashScopeChatResponse.Choice choice = response.getChoices().get(0);
            ChatMessage assistantMessage = choice.getMessage();
            
            // 检查是否有工具调用
            if (assistantMessage.getToolCalls() != null && !assistantMessage.getToolCalls().isEmpty()) {
                // 添加 assistant 消息到历史
                messages.add(assistantMessage);
                
                // 执行所有工具调用
                for (ToolCall toolCall : assistantMessage.getToolCalls()) {
                    String toolName = toolCall.getFunction().getName();
                    String arguments = toolCall.getFunction().getArguments();
                    
                    log.info("调用工具: {}", toolName);
                    String toolResult = toolExecutor.executeTool(toolName, arguments);
                    
                    // 添加工具结果到消息列表
                    messages.add(ChatMessage.tool(toolCall.getId(), toolName, toolResult));
                }
                
                toolCallCount++;
                // 继续循环，再次调用 API
            } else {
                // 没有工具调用，返回最终结果
                return assistantMessage.getContent();
            }
        }
        
        return "抱歉，工具调用次数超过限制";
    }

    private String getUserId() {
        try {
            Long userId = SecurityUtils.getUserId();
            return userId != null ? userId.toString() : "anonymous";
        } catch (Exception e) {
            return "anonymous";
        }
    }

    private String getOrCreateSessionId(String conversationId, String userId, String message) {
        if (conversationId != null && !conversationId.isEmpty()) {
            return conversationId;
        }
        
        // 创建新会话
        String newChatId = generateChatId();
        
        // 使用消息的前20个字符作为标题
        String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
        redisChatMemory.saveToHistory(userId, newChatId, title);
        
        return newChatId;
    }

    private String generateChatId() {
        return "chat_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
