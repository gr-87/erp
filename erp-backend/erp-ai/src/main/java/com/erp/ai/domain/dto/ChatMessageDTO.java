package com.erp.ai.domain.dto;

import lombok.Data;

/**
 * 聊天消息DTO
 */
@Data
public class ChatMessageDTO {

    /** 消息内容 */
    private String message;

    /** 会话ID */
    private String conversationId;
}
