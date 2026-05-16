package com.erp.ai.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DashScope 聊天请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashScopeChatRequest {
    
    /**
     * 模型名称
     */
    private String model;
    
    /**
     * 消息列表
     */
    private List<ChatMessage> messages;
    
    /**
     * 工具列表
     */
    private List<ToolDefinition> tools;
    
    /**
     * 是否流式输出
     */
    private Boolean stream;
    
    /**
     * 温度参数
     */
    private Double temperature;
    
    /**
     * 最大 token 数
     */
    @JsonProperty("max_tokens")
    private Integer maxTokens;
    
    /**
     * 是否并行调用工具
     */
    @JsonProperty("parallel_tool_calls")
    private Boolean parallelToolCalls;
}
