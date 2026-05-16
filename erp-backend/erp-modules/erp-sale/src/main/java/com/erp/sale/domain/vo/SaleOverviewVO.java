package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售概览统计VO
 */
@Data
public class SaleOverviewVO {

    /** 总销售额 */
    private BigDecimal totalAmount;

    /** 订单数量 */
    private Integer orderCount;

    /** 平均客单价 */
    private BigDecimal avgOrderAmount;

    /** 毛利率 */
    private BigDecimal grossProfitRate;

    /** 退货率 */
    private BigDecimal returnRate;

    /** 环比数据 */
    private CompareData compareData;

    @Data
    public static class CompareData {
        /** 销售额环比 */
        private BigDecimal totalAmountRate;

        /** 订单数环比 */
        private BigDecimal orderCountRate;

        /** 客单价环比 */
        private BigDecimal avgOrderAmountRate;
    }
}
