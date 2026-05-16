package com.erp.ai.client;

import com.erp.ai.domain.dto.ChatMessage;
import com.erp.ai.domain.dto.DashScopeChatRequest;
import com.erp.ai.domain.dto.DashScopeChatResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * DashScope API 客户端
 */
@Component
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DashScopeClient {

    private static final Logger log = LoggerFactory.getLogger(DashScopeClient.class);

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public DashScopeClient(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${spring.ai.openai.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}") String baseUrl,
            @Value("${spring.ai.openai.chat.options.model:qwen-plus}") String model,
            ObjectMapper objectMapper,
            WebClient.Builder webClientBuilder) {
        
        this.model = model;
        this.objectMapper = objectMapper;
        
        // 清理 base URL - 移除末尾的斜杠
        String cleanBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        
        this.webClient = webClientBuilder
                .baseUrl(cleanBaseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
        
        log.info("DashScopeClient 初始化完成: baseUrl={}, model={}", cleanBaseUrl, model);
    }

    /**
     * 流式聊天
     */
    public Flux<DashScopeChatResponse> streamChat(DashScopeChatRequest request) {
        request.setModel(model);
        request.setStream(true);
        
        return webClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(String.class)
                .flatMap(chunk -> {
                    // 处理 SSE 数据块,可能包含多行
                    String[] lines = chunk.split("\n");
                    return Flux.fromArray(lines);
                })
                .filter(line -> line.startsWith("data: "))
                .map(line -> line.substring(6).trim())
                .filter(data -> !data.isEmpty() && !data.equals("[DONE]"))
                .mapNotNull(data -> {
                    try {
                        return objectMapper.readValue(data, DashScopeChatResponse.class);
                    } catch (Exception e) {
                        log.warn("解析 SSE 数据失败: {}", data);
                        return null;
                    }
                })
                .doOnError(e -> log.error("流式请求失败: {}", e.getMessage()))
                .onErrorResume(e -> Flux.empty());
    }

    /**
     * 非流式聊天
     */
    public Mono<DashScopeChatResponse> chat(DashScopeChatRequest request) {
        request.setModel(model);
        request.setStream(false);
        
        return webClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> !status.is2xxSuccessful(), 
                         response -> {
                             log.error("HTTP 错误: status={}", response.statusCode());
                             return response.bodyToMono(String.class)
                                     .flatMap(body -> {
                                         log.error("错误响应: {}", body);
                                         return Mono.error(new RuntimeException("API 调用失败: " + body));
                                     });
                         })
                .bodyToMono(DashScopeChatResponse.class)
                .doOnError(e -> log.error("API 调用失败: {}", e.getMessage()))
                .timeout(java.time.Duration.ofSeconds(60));
    }

    /**
     * 获取系统提示词
     */
    public ChatMessage getSystemMessage() {
        return ChatMessage.system("""
            你是ERP系统智能助手"小智"，专门帮助用户高效使用ERP系统。
            
            你的核心能力：
            1. 业务数据查询：可以查询库存、应收账款、应付账款、销售数据等实时业务数据
            2. 系统使用指导：解答ERP系统操作问题
            3. 业务流程咨询：提供采购、销售、财务等流程指导
            
            工具使用规则：
            
            【预定义工具 - 优先使用】
            当用户询问以下具体业务数据时，请优先使用对应的预定义工具：
            - 查询某商品库存 -> 使用 queryStock 工具
            - 查询库存预警/库存不足 -> 使用 queryLowStockGoods 工具
            - 查询客户欠款/应收账款 -> 使用 queryReceivable 工具
            - 查询供应商欠款/应付账款 -> 使用 queryPayable 工具
            - 查询库存总览/库存统计 -> 使用 queryStockOverview 工具
            - 查询今日销售/今天卖了多少 -> 使用 queryTodaySales 工具
            - 查询销售报表/销售统计 -> 使用 querySalesReport 工具
            
            【自然语言查询工具 - 复杂查询】
            当用户的查询需求无法用预定义工具满足时，使用 naturalQuery 工具：
            - 复杂的统计查询：如"统计每个供应商的采购总额和商品种类数"
            - 多表关联查询：如"查询有采购记录但没有销售记录的商品"
            - 数量统计：如"有多少条采购申请"、"本月新增了多少客户"
            - 趋势分析：如"对比最近三个月的销售趋势"
            - 其他复杂业务查询
            
            注意：naturalQuery 只能执行 SELECT 查询，不能修改数据。
            
            回复规范：
            - 使用简洁、专业的中文回复
            - 数据查询结果要清晰展示
            - 主动提供相关的业务建议
            - 如果查询结果为空，给出可能的原因和建议
            
            业务知识：
            - 采购流程：采购申请 -> 采购订单 -> 采购入库 -> 应付账款
            - 销售流程：报价单 -> 销售订单 -> 销售出库 -> 应收账款
            - 库存预警阈值默认为10件
            - 客户逾期未付款>5000元且超过15天会被锁定
            """);
    }
}
