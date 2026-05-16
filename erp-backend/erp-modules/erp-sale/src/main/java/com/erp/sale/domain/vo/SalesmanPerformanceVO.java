package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售员业绩统计VO
 */
@Data
public class SalesmanPerformanceVO {

    /** 销售员ID */
    private Long salesmanId;

    /** 销售员姓名 */
    private String salesmanName;

    /** 销售额 */
    private BigDecimal totalAmount;

    /** 订单数 */
    private Integer orderCount;

    /** 完成率 */
    private BigDecimal completionRate;
}
