package com.erp.finance.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 应付账款查询DTO
 */
@Data
public class PayableQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 供应商ID */
    private Long supplierId;

    /** 状态(0未付 1部分付 2已付) */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 是否逾期 */
    private Boolean overdue;
}
