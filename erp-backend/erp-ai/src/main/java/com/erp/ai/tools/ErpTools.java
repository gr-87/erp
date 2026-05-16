package com.erp.ai.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.ai.service.SuperSqlService;
import com.erp.finance.domain.entity.FinPayable;
import com.erp.finance.domain.entity.FinReceivable;
import com.erp.finance.mapper.FinPayableMapper;
import com.erp.finance.mapper.FinReceivableMapper;
import com.erp.pos.domain.entity.PosSale;
import com.erp.pos.mapper.PosSaleMapper;
import com.erp.purchase.domain.entity.WmsStock;
import com.erp.purchase.mapper.WmsStockMapper;
import com.erp.sale.domain.entity.SaleOrder;
import com.erp.sale.mapper.SaleOrderMapper;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * ERP业务工具函数
 * 提供给 AI Function Calling 调用的业务数据查询方法
 */
@Component
@ConditionalOnProperty(prefix = "erp.ai", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ErpTools {

    private static final Logger log = LoggerFactory.getLogger(ErpTools.class);

    private final WmsStockMapper stockMapper;
    private final FinPayableMapper payableMapper;
    private final FinReceivableMapper receivableMapper;
    private final PosSaleMapper posSaleMapper;
    private final SaleOrderMapper saleOrderMapper;
    private final SuperSqlService superSqlService;

    public ErpTools(WmsStockMapper stockMapper,
                    FinPayableMapper payableMapper,
                    FinReceivableMapper receivableMapper,
                    PosSaleMapper posSaleMapper,
                    SaleOrderMapper saleOrderMapper,
                    SuperSqlService superSqlService) {
        this.stockMapper = stockMapper;
        this.payableMapper = payableMapper;
        this.receivableMapper = receivableMapper;
        this.posSaleMapper = posSaleMapper;
        this.saleOrderMapper = saleOrderMapper;
        this.superSqlService = superSqlService;
    }

    /**
     * 自然语言查询工具（SuperSQL）
     * 用于处理复杂的、无法用预定义工具满足的查询需求
     */
    public Function<NaturalQueryRequest, String> naturalQuery() {
        return request -> {
            try {
                if (request == null || request.query() == null || request.query().trim().isEmpty()) {
                    return "请提供要查询的内容";
                }
                
                String query = request.query().trim();
                log.info("自然语言查询: {}", query);
                
                // 调用 SuperSQL 服务
                SuperSqlService.SuperSqlResult result = superSqlService.query(query);
                
                // 格式化结果
                String formattedResult = superSqlService.formatResult(result);
                
                // 如果生成了 SQL，添加到结果中（用于调试）
                if (result.success() && result.sql() != null && !result.sql().startsWith("--")) {
                    formattedResult += "\n\n💡 执行的 SQL:\n```sql\n" + result.sql() + "\n```";
                }
                
                return formattedResult;
                
            } catch (Exception e) {
                log.error("自然语言查询失败: {}", e.getMessage());
                return "查询失败: " + e.getMessage();
            }
        };
    }

    /**
     * 查询指定商品的库存数量
     */
    public Function<StockQueryRequest, String> queryStock() {
        return request -> {
            try {
                String goodsName = request.goodsName();
                if (goodsName == null || goodsName.trim().isEmpty()) {
                    return "请提供要查询的商品名称";
                }
                
                log.info("查询库存: {}", goodsName);
                
                LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
                wrapper.like(WmsStock::getGoodsName, goodsName.trim());
                List<WmsStock> stocks = stockMapper.selectList(wrapper);
                
                if (stocks.isEmpty()) {
                    return "未找到商品【" + goodsName + "】的库存记录，请确认商品名称是否正确";
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("商品【").append(goodsName).append("】的库存情况：\n\n");
                
                BigDecimal totalQty = BigDecimal.ZERO;
                for (WmsStock stock : stocks) {
                    sb.append("• ").append(stock.getGoodsName())
                      .append("\n  仓库ID: ").append(stock.getWarehouseId())
                      .append(" | 数量: ").append(stock.getStockQty()).append("件");
                    if (stock.getStockQty().compareTo(new BigDecimal("10")) < 0) {
                        sb.append(" ⚠️库存偏低");
                    }
                    sb.append("\n");
                    totalQty = totalQty.add(stock.getStockQty());
                }
                sb.append("\n📦 总计库存: ").append(totalQty).append("件");
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryStock error", e);
                return "查询库存时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询库存预警商品列表
     */
    public Function<EmptyRequest, String> queryLowStockGoods() {
        return request -> {
            try {
                LambdaQueryWrapper<WmsStock> wrapper = new LambdaQueryWrapper<>();
                wrapper.lt(WmsStock::getStockQty, 10);
                wrapper.orderByAsc(WmsStock::getStockQty);
                List<WmsStock> lowStockList = stockMapper.selectList(wrapper);
                
                if (lowStockList.isEmpty()) {
                    return "✅ 当前没有库存预警的商品，库存状况良好！";
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("⚠️ 库存预警商品（共").append(lowStockList.size()).append("个）：\n\n");
                
                int outOfStock = 0;
                for (WmsStock item : lowStockList) {
                    sb.append("• ").append(item.getGoodsName())
                      .append("：剩余 ").append(item.getStockQty()).append("件");
                    if (item.getStockQty().compareTo(BigDecimal.ZERO) == 0) {
                        sb.append(" 🔴已断货");
                        outOfStock++;
                    } else if (item.getStockQty().compareTo(new BigDecimal("5")) < 0) {
                        sb.append(" 🟠紧急");
                    }
                    sb.append("\n");
                }
                
                sb.append("\n📊 统计：预警商品 ").append(lowStockList.size()).append(" 个");
                if (outOfStock > 0) {
                    sb.append("，其中断货 ").append(outOfStock).append(" 个");
                }
                sb.append("\n💡 建议：请及时补充库存，避免影响销售。");
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryLowStockGoods error", e);
                return "查询库存预警时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询客户的应收账款情况
     */
    public Function<CustomerQueryRequest, String> queryReceivable() {
        return request -> {
            try {
                String customerName = request.customerName();
                if (customerName == null || customerName.trim().isEmpty()) {
                    return "请提供要查询的客户名称";
                }
                
                LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
                wrapper.like(FinReceivable::getCustomerName, customerName.trim())
                       .ne(FinReceivable::getStatus, 2); // 排除已结清
                List<FinReceivable> receivables = receivableMapper.selectList(wrapper);
                
                if (receivables.isEmpty()) {
                    return "未找到客户【" + customerName + "】的未结应收账款，可能已全部结清或客户名称有误";
                }
                
                BigDecimal totalAmount = BigDecimal.ZERO;
                BigDecimal totalUnreceived = BigDecimal.ZERO;
                StringBuilder sb = new StringBuilder();
                sb.append("客户【").append(customerName).append("】的应收账款明细：\n\n");
                
                for (FinReceivable r : receivables) {
                    sb.append("• 单号: ").append(r.getReceivableNo())
                      .append("\n  应收: ¥").append(r.getReceivableAmount())
                      .append(" | 未收: ¥").append(r.getUnreceiveAmount());
                    
                    // 计算账龄
                    if (r.getCreateTime() != null) {
                        long days = java.time.temporal.ChronoUnit.DAYS.between(
                            r.getCreateTime().toLocalDate(), LocalDate.now());
                        if (days > 30) {
                            sb.append(" | 账龄: ").append(days).append("天");
                            if (days > 90) sb.append(" ⚠️");
                        }
                    }
                    sb.append("\n");
                    
                    totalAmount = totalAmount.add(r.getReceivableAmount());
                    totalUnreceived = totalUnreceived.add(r.getUnreceiveAmount());
                }
                
                sb.append("\n💰 汇总：应收总额 ¥").append(totalAmount)
                  .append(" | 未收款 ¥").append(totalUnreceived);
                
                if (totalUnreceived.compareTo(new BigDecimal("5000")) > 0) {
                    sb.append("\n⚠️ 提示：未收款超过5000元，请关注回款情况");
                }
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryReceivable error", e);
                return "查询应收账款时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询供应商的应付账款情况
     */
    public Function<SupplierQueryRequest, String> queryPayable() {
        return request -> {
            try {
                String supplierName = request.supplierName();
                if (supplierName == null || supplierName.trim().isEmpty()) {
                    return "请提供要查询的供应商名称";
                }
                
                LambdaQueryWrapper<FinPayable> wrapper = new LambdaQueryWrapper<>();
                wrapper.like(FinPayable::getSupplierName, supplierName.trim())
                       .ne(FinPayable::getStatus, 2); // 排除已结清
                List<FinPayable> payables = payableMapper.selectList(wrapper);
                
                if (payables.isEmpty()) {
                    return "未找到供应商【" + supplierName + "】的未结应付账款，可能已全部付清或供应商名称有误";
                }
                
                BigDecimal totalAmount = BigDecimal.ZERO;
                BigDecimal totalUnpaid = BigDecimal.ZERO;
                StringBuilder sb = new StringBuilder();
                sb.append("供应商【").append(supplierName).append("】的应付账款明细：\n\n");
                
                for (FinPayable p : payables) {
                    sb.append("• 单号: ").append(p.getPayableNo())
                      .append("\n  应付: ¥").append(p.getPayableAmount())
                      .append(" | 未付: ¥").append(p.getUnpaidAmount());
                    
                    // 计算账龄
                    if (p.getCreateTime() != null) {
                        long days = java.time.temporal.ChronoUnit.DAYS.between(
                            p.getCreateTime().toLocalDate(), LocalDate.now());
                        if (days > 30) {
                            sb.append(" | 账龄: ").append(days).append("天");
                        }
                    }
                    sb.append("\n");
                    
                    totalAmount = totalAmount.add(p.getPayableAmount());
                    totalUnpaid = totalUnpaid.add(p.getUnpaidAmount());
                }
                
                sb.append("\n💰 汇总：应付总额 ¥").append(totalAmount)
                  .append(" | 未付款 ¥").append(totalUnpaid);
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryPayable error", e);
                return "查询应付账款时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询库存总览统计
     */
    public Function<EmptyRequest, String> queryStockOverview() {
        return request -> {
            try {
                List<WmsStock> allStocks = stockMapper.selectList(null);
                
                if (allStocks.isEmpty()) {
                    return "当前系统暂无库存数据";
                }
                
                BigDecimal totalQty = BigDecimal.ZERO;
                BigDecimal totalAmount = BigDecimal.ZERO;
                int lowStockCount = 0;
                int outOfStockCount = 0;
                
                for (WmsStock stock : allStocks) {
                    totalQty = totalQty.add(stock.getStockQty());
                    if (stock.getCostAmount() != null) {
                        totalAmount = totalAmount.add(stock.getCostAmount());
                    }
                    if (stock.getStockQty().compareTo(new BigDecimal("10")) < 0) {
                        lowStockCount++;
                        if (stock.getStockQty().compareTo(BigDecimal.ZERO) == 0) {
                            outOfStockCount++;
                        }
                    }
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("📦 库存总览统计\n\n");
                sb.append("• 商品种类：").append(allStocks.size()).append(" 种\n");
                sb.append("• 库存总数量：").append(totalQty).append(" 件\n");
                sb.append("• 库存总金额：¥").append(totalAmount).append("\n");
                sb.append("• 预警商品数：").append(lowStockCount).append(" 个");
                if (outOfStockCount > 0) {
                    sb.append("（其中断货 ").append(outOfStockCount).append(" 个）");
                }
                
                if (lowStockCount > 0) {
                    sb.append("\n\n⚠️ 有 ").append(lowStockCount).append(" 个商品库存偏低，建议及时补货");
                }
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryStockOverview error", e);
                return "查询库存总览时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询今日零售销售数据
     */
    public Function<EmptyRequest, String> queryTodaySales() {
        return request -> {
            try {
                LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
                
                LambdaQueryWrapper<PosSale> wrapper = new LambdaQueryWrapper<>();
                wrapper.between(PosSale::getCreateTime, todayStart, todayEnd)
                       .eq(PosSale::getStatus, 1); // 已完成的销售单
                List<PosSale> todaySales = posSaleMapper.selectList(wrapper);
                
                if (todaySales.isEmpty()) {
                    return "📊 今日暂无零售销售记录";
                }
                
                BigDecimal totalAmount = BigDecimal.ZERO;
                BigDecimal totalReceived = BigDecimal.ZERO;
                
                for (PosSale sale : todaySales) {
                    if (sale.getTotalAmount() != null) {
                        totalAmount = totalAmount.add(sale.getTotalAmount());
                    }
                    if (sale.getReceivedAmount() != null) {
                        totalReceived = totalReceived.add(sale.getReceivedAmount());
                    }
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("📊 今日零售销售统计\n\n");
                sb.append("• 日期：").append(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).append("\n");
                sb.append("• 销售单数：").append(todaySales.size()).append(" 单\n");
                sb.append("• 销售总额：¥").append(totalAmount).append("\n");
                sb.append("• 实收金额：¥").append(totalReceived).append("\n");
                
                if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal avgAmount = totalAmount.divide(new BigDecimal(todaySales.size()), 2, BigDecimal.ROUND_HALF_UP);
                    sb.append("• 平均客单价：¥").append(avgAmount);
                }
                
                return sb.toString();
            } catch (Exception e) {
                log.error("queryTodaySales error", e);
                return "查询今日销售时发生错误：" + e.getMessage();
            }
        };
    }

    /**
     * 查询销售订单报表
     */
    public Function<SalesReportRequest, String> querySalesReport() {
        return request -> {
            try {
                LocalDate startDate;
                LocalDate endDate;
                
                // 解析日期，默认查询本月
                if (request.startDate() == null || request.startDate().trim().isEmpty()) {
                    startDate = LocalDate.now().withDayOfMonth(1);
                } else {
                    startDate = LocalDate.parse(request.startDate().trim());
                }
                
                if (request.endDate() == null || request.endDate().trim().isEmpty()) {
                    endDate = LocalDate.now();
                } else {
                    endDate = LocalDate.parse(request.endDate().trim());
                }
                
                LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
                wrapper.between(SaleOrder::getCreateTime, 
                               LocalDateTime.of(startDate, LocalTime.MIN),
                               LocalDateTime.of(endDate, LocalTime.MAX));
                List<SaleOrder> orders = saleOrderMapper.selectList(wrapper);
                
                if (orders.isEmpty()) {
                    return "📊 " + startDate + " 至 " + endDate + " 期间暂无销售订单记录";
                }
                
                BigDecimal totalAmount = BigDecimal.ZERO;
                int pendingCount = 0;
                int completedCount = 0;
                
                for (SaleOrder order : orders) {
                    if (order.getTotalAmount() != null) {
                        totalAmount = totalAmount.add(order.getTotalAmount());
                    }
                    if (order.getStatus() != null) {
                        if (order.getStatus() == 3 || order.getStatus() == 4) { // 已完成
                            completedCount++;
                        } else if (order.getStatus() < 3) { // 待处理
                            pendingCount++;
                        }
                    }
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append("📊 销售订单报表\n\n");
                sb.append("• 统计周期：").append(startDate).append(" 至 ").append(endDate).append("\n");
                sb.append("• 订单总数：").append(orders.size()).append(" 单\n");
                sb.append("• 订单总额：¥").append(totalAmount).append("\n");
                sb.append("• 已完成：").append(completedCount).append(" 单\n");
                sb.append("• 待处理：").append(pendingCount).append(" 单\n");
                
                if (orders.size() > 0) {
                    BigDecimal avgAmount = totalAmount.divide(new BigDecimal(orders.size()), 2, BigDecimal.ROUND_HALF_UP);
                    sb.append("• 平均订单金额：¥").append(avgAmount);
                }
                
                return sb.toString();
            } catch (Exception e) {
                log.error("querySalesReport error", e);
                return "查询销售报表时发生错误：" + e.getMessage();
            }
        };
    }

    // ==================== 请求参数记录类 ====================
    
    /**
     * 自然语言查询请求
     */
    public record NaturalQueryRequest(
        @JsonProperty(value = "query", defaultValue = "")
        @JsonPropertyDescription("自然语言查询语句，如：'有多少条采购申请'、'统计每个供应商的采购总额'")
        String query
    ) {
        public NaturalQueryRequest {
            if (query == null) {
                query = "";
            }
        }
        
        // 无参构造器，用于处理空 JSON
        public NaturalQueryRequest() {
            this("");
        }
    }
    
    /**
     * 库存查询请求
     */
    public record StockQueryRequest(
        @JsonProperty(value = "goodsName", defaultValue = "")
        @JsonPropertyDescription("商品名称，支持模糊匹配")
        String goodsName
    ) {
        public StockQueryRequest {
            if (goodsName == null) {
                goodsName = "";
            }
        }
        
        public StockQueryRequest() {
            this("");
        }
    }
    
    /**
     * 客户查询请求
     */
    public record CustomerQueryRequest(
        @JsonProperty(value = "customerName", defaultValue = "")
        @JsonPropertyDescription("客户名称，支持模糊匹配")
        String customerName
    ) {
        public CustomerQueryRequest {
            if (customerName == null) {
                customerName = "";
            }
        }
        
        public CustomerQueryRequest() {
            this("");
        }
    }
    
    /**
     * 供应商查询请求
     */
    public record SupplierQueryRequest(
        @JsonProperty(value = "supplierName", defaultValue = "")
        @JsonPropertyDescription("供应商名称，支持模糊匹配")
        String supplierName
    ) {
        public SupplierQueryRequest {
            if (supplierName == null) {
                supplierName = "";
            }
        }
        
        public SupplierQueryRequest() {
            this("");
        }
    }
    
    /**
     * 空请求（用于无参数的查询）
     */
    public record EmptyRequest() {}
    
    /**
     * 销售报表查询请求
     */
    public record SalesReportRequest(
        @JsonProperty(value = "startDate", defaultValue = "")
        @JsonPropertyDescription("开始日期，格式：yyyy-MM-dd，不填则默认为本月第一天")
        String startDate,
        @JsonProperty(value = "endDate", defaultValue = "")
        @JsonPropertyDescription("结束日期，格式：yyyy-MM-dd，不填则默认为今天")
        String endDate
    ) {
        public SalesReportRequest {
            if (startDate == null) {
                startDate = "";
            }
            if (endDate == null) {
                endDate = "";
            }
        }
        
        public SalesReportRequest() {
            this("", "");
        }
    }
}
