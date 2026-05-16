package com.erp.ai.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话历史VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistoryVO {
    
    /** 会话ID */
    private String chatId;
    
    /** 会话标题 */
    private String title;
    
    /** 创建时间戳 */
    private Long timestamp;
    
    /** 格式化的时间 */
    private String createTime;
}
