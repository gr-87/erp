package com.erp.wms.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 盘点单查询DTO
 */
@Data
public class InventoryQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 盘点单号 */
    private String inventoryNo;

    /** 仓库ID */
    private Long warehouseId;

    /** 状态 */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
