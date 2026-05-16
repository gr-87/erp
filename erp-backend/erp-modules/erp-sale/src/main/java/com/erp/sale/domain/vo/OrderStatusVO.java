package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单状态分布VO
 */
@Data
public class OrderStatusVO {

    /** 状态码 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 数量 */
    private Integer count;

    /** 占比 */
    private BigDecimal percentage;
}
