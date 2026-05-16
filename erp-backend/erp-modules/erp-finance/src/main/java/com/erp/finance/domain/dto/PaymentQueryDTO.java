package com.erp.finance.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 付款单查询DTO
 */
@Data
public class PaymentQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 付款单号 */
    private String paymentNo;

    /** 供应商ID */
    private Long supplierId;

    /** 状态(0待审核 1已审核 2已驳回) */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
