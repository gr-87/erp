package com.erp.purchase.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 采购申请查询DTO
 */
@Data
public class PurRequestQueryDTO {

    /** 申请单号 */
    private String requestNo;

    /** 状态 */
    private Integer status;

    /** 申请人ID */
    private Long applicantId;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
