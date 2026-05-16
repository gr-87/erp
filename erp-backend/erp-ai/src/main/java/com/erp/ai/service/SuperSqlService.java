package com.erp.ai.service;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.erp.ai.client.DashScopeClient;
import com.erp.ai.domain.dto.ChatMessage;
import com.erp.ai.domain.dto.DashScopeChatRequest;
import com.erp.ai.domain.dto.DashScopeChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Text-to-SQL 服务
 * 使用 LLM 将自然语言转换为 SQL 查询
 * 
 * @author ERP Team
 */
@Service
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class SuperSqlService {

    private static final Logger log = LoggerFactory.getLogger(SuperSqlService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Lazy  // 使用延迟加载打破循环依赖
    @Autowired
    private DashScopeClient dashScopeClient;
    
    @Autowired
    private DataSource dataSource;
    
    // 缓存数据库结构信息
    private String databaseSchema = null;

    /**
     * 执行自然语言查询
     */
    public SuperSqlResult query(String naturalLanguageQuery) {
        log.info("Text-to-SQL 查询: {}", naturalLanguageQuery);
        
        try {
            // 1. 获取数据库结构信息
            String schema = getDatabaseSchema();
            
            // 2. 使用 LLM 生成 SQL
            String generatedSql = generateSqlWithLLM(naturalLanguageQuery, schema);
            log.info("生成 SQL: {}", generatedSql);
            
            // 3. 安全检查
            if (!isSafeQuery(generatedSql)) {
                throw new SecurityException("不允许的 SQL 操作，只允许 SELECT 查询");
            }
            
            // 4. 执行查询
            List<Map<String, Object>> data = executeQuery(generatedSql);
            log.info("查询完成: {} 条记录", data.size());
            
            return new SuperSqlResult(
                true,
                generatedSql,
                data,
                data.size(),
                "查询成功"
            );
            
        } catch (Exception e) {
            log.error("查询失败: {}", e.getMessage());
            return new SuperSqlResult(
                false,
                null,
                new ArrayList<>(),
                0,
                "查询失败: " + e.getMessage()
            );
        }
    }

    /**
     * 使用 LLM 生成 SQL
     */
    private String generateSqlWithLLM(String naturalLanguageQuery, String schema) {
        String systemPrompt = """
            你是一个专业的 SQL 查询生成助手。根据用户的自然语言查询和数据库结构，生成准确的 SQL 查询语句。
            
            要求：
            1. 只生成 SELECT 查询语句
            2. 不要包含任何解释，只返回 SQL 语句
            3. SQL 语句要准确、高效
            4. 使用标准 SQL 语法
            5. 表名和字段名要与数据库结构完全匹配
            6. 如果需要统计，使用 COUNT、SUM 等聚合函数
            7. 如果需要条件查询，使用 WHERE 子句
            8. 如果需要排序，使用 ORDER BY 子句
            9. 重要: 所有查询都必须加上 WHERE deleted = 0 条件(排除已删除的记录)
            """;
        
        String userPrompt = String.format("""
            数据库结构：
            %s
            
            用户查询：%s
            
            请生成对应的 SQL 查询语句：
            """, schema, naturalLanguageQuery);
        
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(ChatMessage.system(systemPrompt));
        messages.add(ChatMessage.user(userPrompt));
        
        DashScopeChatRequest request = DashScopeChatRequest.builder()
                .messages(messages)
                .temperature(0.3)
                .build();
        
        try {
            DashScopeChatResponse response = dashScopeClient.chat(request)
                    .timeout(java.time.Duration.ofSeconds(30))
                    .block(java.time.Duration.ofSeconds(35));
            
            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                throw new RuntimeException("LLM 返回空响应");
            }
            
            String content = response.getChoices().get(0).getMessage().getContent();
            return cleanSqlResponse(content);
            
        } catch (Exception e) {
            log.error("LLM 调用失败: {}", e.getMessage());
            
            // 检查是否是超时异常
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("timeout") || errorMsg.contains("Timeout"))) {
                throw new RuntimeException("生成 SQL 超时，请稍后重试", e);
            }
            
            // 检查是否有嵌套的异常原因
            Throwable cause = e.getCause();
            if (cause != null) {
                throw new RuntimeException("生成 SQL 失败: " + cause.getMessage(), e);
            }
            
            throw new RuntimeException("生成 SQL 失败: " + e.getMessage(), e);
        }
    }

    /**
     * 清理 LLM 返回的 SQL
     */
    private String cleanSqlResponse(String response) {
        if (response == null) {
            return "";
        }
        
        // 移除 markdown 代码块标记
        response = response.replaceAll("```sql\\s*", "");
        response = response.replaceAll("```\\s*", "");
        
        // 移除多余的空白
        response = response.trim();
        
        // 如果包含多个语句，只取第一个
        if (response.contains(";")) {
            response = response.split(";")[0].trim();
        }
        
        return response;
    }

    /**
     * 获取数据库结构信息(简化版,只包含核心业务表)
     */
    private String getDatabaseSchema() {
        if (databaseSchema != null) {
            return databaseSchema;
        }
        
        try {
            // 简化版:只返回核心业务表的结构
            // 避免扫描所有表导致性能问题
            String simplifiedSchema = """
                # ERP 核心业务表结构
                
                ## 一、采购管理模块
                
                ### pur_request (采购申请单表)
                - id (BIGINT) // 主键ID
                - request_no (VARCHAR) // 申请单号
                - request_date (DATE) // 申请日期
                - applicant_id (BIGINT) // 申请人ID
                - total_amount (DECIMAL) // 申请总金额
                - status (TINYINT) // 状态(0草稿 1待审核 2已审核 3已驳回 4已转订单)
                - deleted (TINYINT) // 逻辑删除(0未删除 1已删除)
                
                ### pur_order (采购订单表)
                - id (BIGINT) // 主键ID
                - order_no (VARCHAR) // 订单号
                - supplier_id (BIGINT) // 供应商ID
                - supplier_name (VARCHAR) // 供应商名称
                - order_date (DATE) // 订单日期
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - payable_amount (DECIMAL) // 应付金额
                - paid_amount (DECIMAL) // 已付金额
                - status (TINYINT) // 状态(0草稿 1待审核 2已审核 3部分入库 4已完成 5已关闭)
                - deleted (TINYINT) // 逻辑删除
                
                ### pur_receipt (采购入库单表)
                - id (BIGINT) // 主键ID
                - receipt_no (VARCHAR) // 入库单号
                - order_id (BIGINT) // 关联采购订单ID
                - supplier_id (BIGINT) // 供应商ID
                - warehouse_id (BIGINT) // 入库仓库ID
                - receipt_date (DATE) // 入库日期
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - status (TINYINT) // 状态(0草稿 1已确认)
                - deleted (TINYINT) // 逻辑删除
                
                ### pur_return (采购退货单表)
                - id (BIGINT) // 主键ID
                - return_no (VARCHAR) // 退货单号
                - receipt_id (BIGINT) // 关联入库单ID
                - supplier_id (BIGINT) // 供应商ID
                - return_date (DATE) // 退货日期
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - return_reason (VARCHAR) // 退货原因
                - status (TINYINT) // 状态(0草稿 1已确认)
                - deleted (TINYINT) // 逻辑删除
                
                ## 二、销售管理模块
                
                ### sale_quotation (销售报价单表)
                - id (BIGINT) // 主键ID
                - quotation_no (VARCHAR) // 报价单号
                - customer_id (BIGINT) // 客户ID
                - customer_name (VARCHAR) // 客户名称
                - quotation_date (DATE) // 报价日期
                - total_amount (DECIMAL) // 总金额
                - status (TINYINT) // 状态(0草稿 1已发送 2已确认 3已失效 4已转订单)
                - salesman_id (BIGINT) // 销售员ID
                - deleted (TINYINT) // 逻辑删除
                
                ### sale_order (销售订单表)
                - id (BIGINT) // 主键ID
                - order_no (VARCHAR) // 订单号
                - customer_id (BIGINT) // 客户ID
                - customer_name (VARCHAR) // 客户名称
                - order_date (DATE) // 订单日期
                - delivery_address (VARCHAR) // 收货地址
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - discount_amount (DECIMAL) // 优惠金额
                - receivable_amount (DECIMAL) // 应收金额
                - received_amount (DECIMAL) // 已收金额
                - settlement_type (TINYINT) // 结算方式(1现结 2账期)
                - status (TINYINT) // 状态(0草稿 1待审核 2已审核 3部分发货 4已发货 5已完成 6已关闭)
                - payment_status (TINYINT) // 付款状态(0未付 1部分付 2已付清)
                - salesman_id (BIGINT) // 销售员ID
                - deleted (TINYINT) // 逻辑删除
                
                ### sale_delivery (销售发货单表)
                - id (BIGINT) // 主键ID
                - delivery_no (VARCHAR) // 发货单号
                - order_id (BIGINT) // 关联销售订单ID
                - customer_id (BIGINT) // 客户ID
                - customer_name (VARCHAR) // 客户名称
                - warehouse_id (BIGINT) // 发货仓库ID
                - delivery_date (DATE) // 发货日期
                - delivery_address (VARCHAR) // 收货地址
                - logistics_company (VARCHAR) // 物流公司
                - logistics_no (VARCHAR) // 物流单号
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - status (TINYINT) // 状态(0草稿 1已确认)
                - deleted (TINYINT) // 逻辑删除
                
                ### sale_return (销售退货单表)
                - id (BIGINT) // 主键ID
                - return_no (VARCHAR) // 退货单号
                - delivery_id (BIGINT) // 关联发货单ID
                - customer_id (BIGINT) // 客户ID
                - customer_name (VARCHAR) // 客户名称
                - return_date (DATE) // 退货日期
                - total_qty (DECIMAL) // 总数量
                - total_amount (DECIMAL) // 总金额
                - return_reason (VARCHAR) // 退货原因
                - status (TINYINT) // 状态(0草稿 1已确认)
                - deleted (TINYINT) // 逻辑删除
                
                ## 三、库存管理模块
                
                ### wms_stock (库存表)
                - id (BIGINT) // 主键ID
                - warehouse_id (BIGINT) // 仓库ID
                - goods_id (BIGINT) // 商品ID
                - goods_code (VARCHAR) // 商品编码
                - goods_name (VARCHAR) // 商品名称
                - stock_qty (DECIMAL) // 库存数量
                - lock_qty (DECIMAL) // 锁定数量
                - available_qty (DECIMAL) // 可用数量
                - cost_price (DECIMAL) // 成本单价
                - cost_amount (DECIMAL) // 成本金额
                
                ### wms_stock_flow (库存流水表)
                - id (BIGINT) // 主键ID
                - warehouse_id (BIGINT) // 仓库ID
                - goods_id (BIGINT) // 商品ID
                - flow_type (TINYINT) // 流水类型(1采购入库 2采购退货 3销售出库 4销售退货)
                - flow_qty (DECIMAL) // 流水数量(正入负出)
                - before_qty (DECIMAL) // 变动前数量
                - after_qty (DECIMAL) // 变动后数量
                - bill_type (VARCHAR) // 单据类型
                - bill_no (VARCHAR) // 单据号
                - create_time (DATETIME) // 创建时间
                
                ## 四、基础数据模块
                
                ### base_goods (商品表)
                - id (BIGINT) // 主键ID
                - goods_code (VARCHAR) // 商品编码
                - goods_name (VARCHAR) // 商品名称
                - category_id (BIGINT) // 分类ID
                - spec (VARCHAR) // 规格型号
                - unit_id (BIGINT) // 单位ID
                - sale_price (DECIMAL) // 销售价
                - cost_price (DECIMAL) // 成本价
                - status (TINYINT) // 状态(0停用 1启用)
                - deleted (TINYINT) // 逻辑删除
                
                ### base_customer (客户表)
                - id (BIGINT) // 主键ID
                - customer_name (VARCHAR) // 客户名称
                - contact (VARCHAR) // 联系人
                - phone (VARCHAR) // 联系电话
                - address (VARCHAR) // 地址
                - credit_limit (DECIMAL) // 信用额度
                - status (TINYINT) // 状态(0停用 1启用)
                - deleted (TINYINT) // 逻辑删除
                
                ### base_supplier (供应商表)
                - id (BIGINT) // 主键ID
                - supplier_name (VARCHAR) // 供应商名称
                - contact (VARCHAR) // 联系人
                - phone (VARCHAR) // 联系电话
                - address (VARCHAR) // 地址
                - status (TINYINT) // 状态(0停用 1启用)
                - deleted (TINYINT) // 逻辑删除
                
                ### base_warehouse (仓库表)
                - id (BIGINT) // 主键ID
                - warehouse_name (VARCHAR) // 仓库名称
                - warehouse_code (VARCHAR) // 仓库编码
                - address (VARCHAR) // 地址
                - status (TINYINT) // 状态(0停用 1启用)
                - deleted (TINYINT) // 逻辑删除
                
                ## 五、财务管理模块
                
                ### fin_payable (应付账款表)
                - id (BIGINT) // 主键ID
                - payable_no (VARCHAR) // 应付单号
                - supplier_id (BIGINT) // 供应商ID
                - supplier_name (VARCHAR) // 供应商名称
                - bill_type (VARCHAR) // 单据类型(RECEIPT入库 RETURN退货)
                - bill_no (VARCHAR) // 单据号
                - bill_date (DATE) // 单据日期
                - payable_amount (DECIMAL) // 应付金额
                - paid_amount (DECIMAL) // 已付金额
                - unpaid_amount (DECIMAL) // 未付金额
                - status (TINYINT) // 状态(0未付 1部分付 2已付)
                - due_date (DATE) // 到期日期
                
                ### fin_receivable (应收账款表)
                - id (BIGINT) // 主键ID
                - receivable_no (VARCHAR) // 应收单号
                - customer_id (BIGINT) // 客户ID
                - customer_name (VARCHAR) // 客户名称
                - bill_type (VARCHAR) // 单据类型(DELIVERY发货 SALE_RETURN退货)
                - bill_no (VARCHAR) // 单据号
                - bill_date (DATE) // 单据日期
                - receivable_amount (DECIMAL) // 应收金额
                - received_amount (DECIMAL) // 已收金额
                - unreceive_amount (DECIMAL) // 未收金额
                - status (TINYINT) // 状态(0未收 1部分收 2已收)
                - due_date (DATE) // 到期日期
                
                ## 六、零售管理模块
                
                ### pos_sale (零售销售单表)
                - id (BIGINT) // 主键ID
                - sale_no (VARCHAR) // 销售单号
                - sale_date (DATE) // 销售日期
                - total_amount (DECIMAL) // 总金额
                - discount_amount (DECIMAL) // 优惠金额
                - receivable_amount (DECIMAL) // 应收金额
                - received_amount (DECIMAL) // 实收金额
                - payment_method (TINYINT) // 支付方式(1现金 2微信 3支付宝 4银行卡)
                - cashier_id (BIGINT) // 收银员ID
                - deleted (TINYINT) // 逻辑删除
                
                ## 重要提示
                1. 所有表都有 deleted 字段,查询时必须加上 WHERE deleted = 0 条件(除非明确要查询已删除数据)
                2. 日期字段使用 DATE 类型,格式为 'YYYY-MM-DD'
                3. 金额字段使用 DECIMAL(12,2) 类型
                4. 状态字段使用 TINYINT 类型,不同表的状态值含义不同,请参考注释
                5. 表之间的关联关系:
                   - 采购: 申请单 -> 订单 -> 入库单 -> 应付账款
                   - 销售: 报价单 -> 订单 -> 发货单 -> 应收账款
                   - 库存: 入库/出库 -> 库存流水 -> 库存
                """;
            
            databaseSchema = simplifiedSchema;
            
            return databaseSchema;
            
        } catch (Exception e) {
            log.error("加载数据库 Schema 失败: {}", e.getMessage());
            return "无法获取数据库结构信息";
        }
    }

    /**
     * 执行 SQL 查询
     */
    private List<Map<String, Object>> executeQuery(String sql) {
        try {
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            log.error("SQL 执行失败: {}", e.getMessage());
            throw new RuntimeException("SQL 执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * SQL 安全检查
     */
    private boolean isSafeQuery(String sql) {
        if (StringUtils.isBlank(sql)) {
            return false;
        }
        
        String upperSql = sql.toUpperCase().trim();
        
        // 移除注释
        upperSql = upperSql.replaceAll("--.*", "");
        upperSql = upperSql.replaceAll("/\\*.*?\\*/", "");
        
        // 只允许 SELECT 开头
        if (!upperSql.startsWith("SELECT")) {
            log.warn("SQL Security Check Failed: Not a SELECT query");
            return false;
        }
        
        // 禁止危险操作
        String[] dangerousKeywords = {
            "DROP", "DELETE", "UPDATE", "INSERT", "TRUNCATE",
            "ALTER", "CREATE", "GRANT", "REVOKE", "EXEC"
        };
        
        for (String keyword : dangerousKeywords) {
            if (Pattern.compile("\\b" + keyword + "\\b").matcher(upperSql).find()) {
                log.warn("SQL Security Check Failed: Contains dangerous keyword: {}", keyword);
                return false;
            }
        }
        
        return true;
    }

    /**
     * 格式化查询结果
     */
    public String formatResult(SuperSqlResult result) {
        if (!result.success()) {
            return "❌ " + result.message();
        }
        
        if (result.data().isEmpty()) {
            return "📊 查询成功，但没有找到符合条件的数据";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("📊 查询结果（共 ").append(result.rowCount()).append(" 条）\n\n");
        
        // 限制显示行数
        int maxRows = Math.min(result.data().size(), 10);
        for (int i = 0; i < maxRows; i++) {
            Map<String, Object> row = result.data().get(i);
            sb.append("【").append(i + 1).append("】\n");
            
            for (Map.Entry<String, Object> entry : row.entrySet()) {
                sb.append("  ").append(entry.getKey()).append(": ")
                  .append(entry.getValue()).append("\n");
            }
            sb.append("\n");
        }
        
        if (result.data().size() > maxRows) {
            sb.append("... 还有 ").append(result.data().size() - maxRows).append(" 条数据未显示\n");
        }
        
        return sb.toString();
    }

    /**
     * 查询结果
     */
    public record SuperSqlResult(
        boolean success,
        String sql,
        List<Map<String, Object>> data,
        int rowCount,
        String message
    ) {}
}
