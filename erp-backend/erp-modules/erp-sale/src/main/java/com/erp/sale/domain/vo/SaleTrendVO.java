package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售趋势VO
 */
@Data
public class SaleTrendVO {

    /** 日期 */
    private String date;

    /** 销售额 */
    private BigDecimal amount;

    /** 订单数 */
    private Integer orderCount;

    /** 平均客单价 */
    private BigDecimal avgAmount;
}
