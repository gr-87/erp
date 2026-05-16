package com.erp.ai.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 聊天消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatMessage {
    
    /**
     * 角色: system, user, assistant, tool
     */
    private String role;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 工具调用列表 (assistant 消息可能包含)
     */
    @JsonProperty("tool_calls")
    private List<ToolCall> toolCalls;
    
    /**
     * 工具调用 ID (tool 消息需要)
     */
    @JsonProperty("tool_call_id")
    private String toolCallId;
    
    /**
     * 工具名称 (tool 消息需要)
     */
    private String name;
    
    /**
     * 创建 system 消息
     */
    public static ChatMessage system(String content) {
        return ChatMessage.builder()
                .role("system")
                .content(content)
                .build();
    }
    
    /**
     * 创建 user 消息
     */
    public static ChatMessage user(String content) {
        return ChatMessage.builder()
                .role("user")
                .content(content)
                .build();
    }
    
    /**
     * 创建 assistant 消息
     */
    public static ChatMessage assistant(String content) {
        return ChatMessage.builder()
                .role("assistant")
                .content(content)
                .build();
    }
    
    /**
     * 创建 assistant 消息 (带工具调用)
     */
    public static ChatMessage assistantWithTools(List<ToolCall> toolCalls) {
        return ChatMessage.builder()
                .role("assistant")
                .content("")
                .toolCalls(toolCalls)
                .build();
    }
    
    /**
     * 创建 tool 消息
     */
    public static ChatMessage tool(String toolCallId, String name, String content) {
        return ChatMessage.builder()
                .role("tool")
                .toolCallId(toolCallId)
                .name(name)
                .content(content)
                .build();
    }
}
