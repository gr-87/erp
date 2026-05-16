package com.erp.finance.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 费用单查询DTO
 */
@Data
public class ExpenseQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 费用单号 */
    private String expenseNo;

    /** 费用类型ID */
    private Long expenseTypeId;

    /** 部门ID */
    private Long deptId;

    /** 状态(0待审核 1已审核 2已驳回 3已支付) */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
