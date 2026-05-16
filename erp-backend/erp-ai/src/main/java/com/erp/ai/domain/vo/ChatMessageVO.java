package com.erp.ai.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊天消息VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageVO {
    
    /** 角色：user/assistant */
    private String role;
    
    /** 消息内容 */
    private String content;
    
    /** 时间戳 */
    private String timestamp;
}
