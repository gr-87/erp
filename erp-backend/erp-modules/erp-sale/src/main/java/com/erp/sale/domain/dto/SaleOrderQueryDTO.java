package com.erp.sale.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 销售订单查询DTO
 */
@Data
public class SaleOrderQueryDTO {

    /** 订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 销售员ID */
    private Long salesmanId;

    /** 状态 */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
