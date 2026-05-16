package com.erp.ai.controller;

import com.erp.ai.domain.dto.ChatMessageDTO;
import com.erp.ai.domain.dto.RenameChatDTO;
import com.erp.ai.domain.vo.ChatHistoryVO;
import com.erp.ai.domain.vo.ChatMessageVO;
import com.erp.ai.service.AiChatService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * AI聊天控制器
 * 提供智能对话和会话历史管理功能
 */
@Tag(name = "AI智能助手")
@RestController
@RequestMapping("/api/v1/ai")
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    // ==================== 对话接口 ====================

    @Operation(summary = "发送消息（普通模式）")
    @PostMapping("/chat")
    public R<String> chat(@RequestBody ChatMessageDTO dto) {
        String response = aiChatService.chat(dto.getConversationId(), dto.getMessage());
        return R.ok(response);
    }

    @Operation(summary = "发送消息（流式模式）")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody ChatMessageDTO dto) {
        return aiChatService.chatStream(dto.getConversationId(), dto.getMessage());
    }

    // ==================== 会话历史管理接口 ====================

    @Operation(summary = "创建新会话")
    @PostMapping("/history/new")
    public R<Map<String, String>> createNewChat() {
        String chatId = aiChatService.createNewChat();
        return R.ok(Map.of("chatId", chatId));
    }

    @Operation(summary = "获取会话历史列表")
    @GetMapping("/history")
    public R<List<ChatHistoryVO>> getChatHistory() {
        List<ChatHistoryVO> history = aiChatService.getChatHistory();
        return R.ok(history);
    }

    @Operation(summary = "获取会话消息记录")
    @GetMapping("/history/{chatId}/messages")
    public R<List<ChatMessageVO>> getChatMessages(@PathVariable String chatId) {
        List<ChatMessageVO> messages = aiChatService.getChatMessages(chatId);
        return R.ok(messages);
    }

    @Operation(summary = "删除会话")
    @DeleteMapping("/history/{chatId}")
    public R<Void> deleteChat(@PathVariable String chatId) {
        aiChatService.deleteChat(chatId);
        return R.ok();
    }

    @Operation(summary = "重命名会话")
    @PutMapping("/history/{chatId}/title")
    public R<Void> renameChat(@PathVariable String chatId, @RequestBody RenameChatDTO dto) {
        aiChatService.renameChat(chatId, dto.getTitle());
        return R.ok();
    }
}
