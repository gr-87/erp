package com.erp.ai.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 工具定义
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ToolDefinition {
    
    /**
     * 类型，固定为 "function"
     */
    private String type;
    
    /**
     * 函数定义
     */
    private FunctionDefinition function;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FunctionDefinition {
        /**
         * 函数名称
         */
        private String name;
        
        /**
         * 函数描述
         */
        private String description;
        
        /**
         * 参数定义
         */
        private Map<String, Object> parameters;
    }
}
