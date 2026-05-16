package com.erp.purchase.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 采购入库查询DTO
 */
@Data
public class PurReceiptQueryDTO {

    /** 入库单号 */
    private String receiptNo;

    /** 采购订单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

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
