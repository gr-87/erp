package com.erp.ai.service;

import com.erp.ai.domain.vo.ChatHistoryVO;
import com.erp.ai.domain.vo.ChatMessageVO;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * AI聊天服务接口
 */
public interface AiChatService {

    /**
     * 普通对话
     */
    String chat(String conversationId, String message);

    /**
     * 流式对话
     */
    Flux<String> chatStream(String conversationId, String message);

    /**
     * 创建新会话
     */
    String createNewChat();

    /**
     * 获取会话历史列表
     */
    List<ChatHistoryVO> getChatHistory();

    /**
     * 获取会话的消息记录
     */
    List<ChatMessageVO> getChatMessages(String conversationId);

    /**
     * 删除会话
     */
    void deleteChat(String conversationId);

    /**
     * 重命名会话
     */
    void renameChat(String conversationId, String newTitle);
}
