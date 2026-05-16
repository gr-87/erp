package com.erp.finance.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 收款单查询DTO
 */
@Data
public class ReceiptQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 收款单号 */
    private String receiptNo;

    /** 客户ID */
    private Long customerId;

    /** 状态(0待审核 1已审核 2已驳回) */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
