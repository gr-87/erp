package com.erp.ai.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工具调用
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ToolCall {
    
    /**
     * 工具调用 ID
     */
    private String id;
    
    /**
     * 类型，固定为 "function"
     */
    private String type;
    
    /**
     * 函数调用信息
     */
    private FunctionCall function;
}
