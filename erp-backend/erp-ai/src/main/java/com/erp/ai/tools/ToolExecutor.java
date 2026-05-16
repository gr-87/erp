package com.erp.ai.tools;

import com.erp.ai.domain.dto.ToolDefinition;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工具执行器
 * 负责执行 AI 调用的工具函数
 */
@Component
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ToolExecutor {

    private static final Logger log = LoggerFactory.getLogger(ToolExecutor.class);

    private final ErpTools erpTools;
    private final ObjectMapper objectMapper;

    public ToolExecutor(ErpTools erpTools, ObjectMapper objectMapper) {
        this.erpTools = erpTools;
        this.objectMapper = objectMapper;
    }

    /**
     * 执行工具函数
     *
     * @param toolName  工具名称
     * @param arguments 参数 JSON 字符串
     * @return 执行结果
     */
    public String executeTool(String toolName, String arguments) {
        try {
            return switch (toolName) {
                case "naturalQuery" -> {
                    ErpTools.NaturalQueryRequest request = parseArguments(arguments, ErpTools.NaturalQueryRequest.class);
                    yield erpTools.naturalQuery().apply(request);
                }
                case "queryStock" -> {
                    ErpTools.StockQueryRequest request = parseArguments(arguments, ErpTools.StockQueryRequest.class);
                    yield erpTools.queryStock().apply(request);
                }
                case "queryLowStockGoods" -> {
                    ErpTools.EmptyRequest request = new ErpTools.EmptyRequest();
                    yield erpTools.queryLowStockGoods().apply(request);
                }
                case "queryReceivable" -> {
                    ErpTools.CustomerQueryRequest request = parseArguments(arguments, ErpTools.CustomerQueryRequest.class);
                    yield erpTools.queryReceivable().apply(request);
                }
                case "queryPayable" -> {
                    ErpTools.SupplierQueryRequest request = parseArguments(arguments, ErpTools.SupplierQueryRequest.class);
                    yield erpTools.queryPayable().apply(request);
                }
                case "queryStockOverview" -> {
                    ErpTools.EmptyRequest request = new ErpTools.EmptyRequest();
                    yield erpTools.queryStockOverview().apply(request);
                }
                case "queryTodaySales" -> {
                    ErpTools.EmptyRequest request = new ErpTools.EmptyRequest();
                    yield erpTools.queryTodaySales().apply(request);
                }
                case "querySalesReport" -> {
                    ErpTools.SalesReportRequest request = parseArguments(arguments, ErpTools.SalesReportRequest.class);
                    yield erpTools.querySalesReport().apply(request);
                }
                default -> "未知的工具: " + toolName;
            };
        } catch (Exception e) {
            log.error("执行工具失败: {}", toolName, e);
            return "工具执行失败: " + e.getMessage();
        }
    }

    /**
     * 解析参数
     */
    private <T> T parseArguments(String arguments, Class<T> clazz) {
        try {
            if (arguments == null || arguments.trim().isEmpty() || arguments.trim().equals("{}")) {
                return clazz.getDeclaredConstructor().newInstance();
            }
            return objectMapper.readValue(arguments, clazz);
        } catch (Exception e) {
            log.warn("解析参数失败，使用默认值: {}", arguments, e);
            try {
                return clazz.getDeclaredConstructor().newInstance();
            } catch (Exception ex) {
                throw new RuntimeException("无法创建默认实例", ex);
            }
        }
    }

    /**
     * 获取所有工具定义
     */
    public List<ToolDefinition> getToolDefinitions() {
        List<ToolDefinition> tools = new ArrayList<>();

        // 0. 自然语言查询
        tools.add(createToolDefinition(
                "naturalQuery",
                "使用自然语言查询数据库，支持复杂的业务查询和多表关联。" +
                        "当用户的查询需求无法用其他预定义工具满足时使用此函数。" +
                        "例如：'有多少条采购申请'、'统计每个供应商的采购总额'、'查询本月新增的客户数量'。" +
                        "注意：只能执行 SELECT 查询，不能修改数据。",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "query", Map.of(
                                        "type", "string",
                                        "description", "自然语言查询语句"
                                )
                        ),
                        "required", List.of("query")
                )
        ));

        // 1. 查询商品库存
        tools.add(createToolDefinition(
                "queryStock",
                "查询指定商品的库存数量，需要提供商品名称（支持模糊匹配）。当用户询问某个商品的库存、存货、剩余数量时调用此函数。",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "goodsName", Map.of(
                                        "type", "string",
                                        "description", "商品名称，支持模糊匹配"
                                )
                        ),
                        "required", List.of("goodsName")
                )
        ));

        // 2. 查询库存预警商品
        tools.add(createToolDefinition(
                "queryLowStockGoods",
                "查询库存预警商品列表，返回库存数量低于预警值（10件）的商品。当用户询问库存不足、库存预警、需要补货的商品时调用此函数。",
                Map.of("type", "object", "properties", Map.of())
        ));

        // 3. 查询客户应收账款
        tools.add(createToolDefinition(
                "queryReceivable",
                "查询客户的应收账款情况，需要提供客户名称（支持模糊匹配）。当用户询问某客户欠款、应收款、未收款项时调用此函数。",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "customerName", Map.of(
                                        "type", "string",
                                        "description", "客户名称，支持模糊匹配"
                                )
                        ),
                        "required", List.of("customerName")
                )
        ));

        // 4. 查询供应商应付账款
        tools.add(createToolDefinition(
                "queryPayable",
                "查询供应商的应付账款情况，需要提供供应商名称（支持模糊匹配）。当用户询问欠某供应商多少钱、应付款、待付款项时调用此函数。",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "supplierName", Map.of(
                                        "type", "string",
                                        "description", "供应商名称，支持模糊匹配"
                                )
                        ),
                        "required", List.of("supplierName")
                )
        ));

        // 5. 查询库存总览
        tools.add(createToolDefinition(
                "queryStockOverview",
                "查询库存总览统计，包括商品种类数、库存总数量、库存总金额、预警商品数。当用户询问库存概况、库存统计、仓库总体情况时调用此函数。",
                Map.of("type", "object", "properties", Map.of())
        ));

        // 6. 查询今日销售
        tools.add(createToolDefinition(
                "queryTodaySales",
                "查询今日零售销售数据，包括销售单数、销售总额、实收金额。当用户询问今天卖了多少、今日销售额、今天营业额时调用此函数。",
                Map.of("type", "object", "properties", Map.of())
        ));

        // 7. 查询销售报表
        tools.add(createToolDefinition(
                "querySalesReport",
                "查询销售订单统计报表，可指定日期范围（格式：yyyy-MM-dd）。当用户询问某段时间的销售情况、销售报表、销售统计时调用此函数。",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "startDate", Map.of(
                                        "type", "string",
                                        "description", "开始日期，格式：yyyy-MM-dd，不填则默认为本月第一天"
                                ),
                                "endDate", Map.of(
                                        "type", "string",
                                        "description", "结束日期，格式：yyyy-MM-dd，不填则默认为今天"
                                )
                        )
                )
        ));

        return tools;
    }

    /**
     * 创建工具定义
     */
    private ToolDefinition createToolDefinition(String name, String description, Map<String, Object> parameters) {
        return ToolDefinition.builder()
                .type("function")
                .function(ToolDefinition.FunctionDefinition.builder()
                        .name(name)
                        .description(description)
                        .parameters(parameters)
                        .build())
                .build();
    }
}
