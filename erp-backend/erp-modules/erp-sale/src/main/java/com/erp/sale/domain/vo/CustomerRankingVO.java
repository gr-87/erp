package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 客户销售排行VO
 */
@Data
public class CustomerRankingVO {

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 销售额 */
    private BigDecimal totalAmount;

    /** 订单数 */
    private Integer orderCount;

    /** 平均订单金额 */
    private BigDecimal avgAmount;
}
