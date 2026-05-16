package com.erp.finance.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 应收账款查询DTO
 */
@Data
public class ReceivableQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 客户ID */
    private Long customerId;

    /** 状态(0未收 1部分收 2已收) */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 是否逾期 */
    private Boolean overdue;
}
