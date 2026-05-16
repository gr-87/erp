package com.erp.ai.controller;

import com.erp.ai.client.DashScopeClient;
import com.erp.ai.domain.dto.ChatMessage;
import com.erp.ai.domain.dto.DashScopeChatRequest;
import com.erp.ai.domain.dto.DashScopeChatResponse;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 测试控制器
 * 用于测试 DashScope API 连接和功能
 */
@Tag(name = "AI测试", description = "AI功能测试接口")
@RestController
@RequestMapping("/ai/test")
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class AiTestController {

    private static final Logger log = LoggerFactory.getLogger(AiTestController.class);

    @Autowired
    private DashScopeClient dashScopeClient;

    @Operation(summary = "测试简单对话", description = "测试 DashScope API 基本连接")
    @GetMapping("/simple")
    public R<Map<String, Object>> testSimpleChat(@RequestParam(defaultValue = "你好") String message) {
        log.info("测试简单对话: {}", message);
        
        try {
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(ChatMessage.system("你是一个有帮助的助手"));
            messages.add(ChatMessage.user(message));

            DashScopeChatRequest request = DashScopeChatRequest.builder()
                    .messages(messages)
                    .temperature(0.7)
                    .build();

            long startTime = System.currentTimeMillis();
            DashScopeChatResponse response = dashScopeClient.chat(request)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .block();
            long duration = System.currentTimeMillis() - startTime;

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("duration", duration + "ms");
            
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                String content = response.getChoices().get(0).getMessage().getContent();
                result.put("response", content);
                result.put("model", response.getModel());
                result.put("usage", response.getUsage());
            } else {
                result.put("response", "空响应");
            }

            return R.ok(result);
        } catch (Exception e) {
            log.error("测试失败", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            error.put("type", e.getClass().getSimpleName());
            return R.fail("测试失败: " + e.getMessage());
        }
    }

    @Operation(summary = "测试 SQL 生成", description = "测试自然语言转 SQL 功能")
    @GetMapping("/sql")
    public R<Map<String, Object>> testSqlGeneration(@RequestParam(defaultValue = "查询所有采购申请") String query) {
        log.info("测试 SQL 生成: {}", query);
        
        try {
            String schema = """
                表: pur_request (采购申请单)
                字段: id, request_no, request_date, total_amount, status, deleted
                """;

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(ChatMessage.system("你是 SQL 生成助手，只返回 SQL 语句，不要解释"));
            messages.add(ChatMessage.user("数据库结构:\n" + schema + "\n\n用户查询: " + query + "\n\n生成 SQL:"));

            DashScopeChatRequest request = DashScopeChatRequest.builder()
                    .messages(messages)
                    .temperature(0.3)
                    .build();

            long startTime = System.currentTimeMillis();
            DashScopeChatResponse response = dashScopeClient.chat(request)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .block();
            long duration = System.currentTimeMillis() - startTime;

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("duration", duration + "ms");
            result.put("query", query);
            
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                String sql = response.getChoices().get(0).getMessage().getContent();
                result.put("sql", sql);
            } else {
                result.put("sql", "空响应");
            }

            return R.ok(result);
        } catch (Exception e) {
            log.error("测试失败", e);
            return R.fail("测试失败: " + e.getMessage());
        }
    }

    @Operation(summary = "健康检查", description = "检查 AI 模块是否正常运行")
    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("aiEnabled", true);
        status.put("dashScopeClient", dashScopeClient != null ? "已初始化" : "未初始化");
        status.put("timestamp", System.currentTimeMillis());
        return R.ok(status);
    }
}
