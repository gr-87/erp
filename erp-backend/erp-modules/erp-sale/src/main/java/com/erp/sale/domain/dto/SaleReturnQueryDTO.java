package com.erp.sale.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 销售退货查询DTO
 */
@Data
public class SaleReturnQueryDTO {

    /** 退货单号 */
    private String returnNo;

    /** 客户ID */
    private Long customerId;

    /** 仓库ID */
    private Long warehouseId;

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
