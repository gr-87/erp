package com.erp.wms.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 调拨单查询DTO
 */
@Data
public class TransferQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 调拨单号 */
    private String transferNo;

    /** 调出仓库ID */
    private Long fromWarehouseId;

    /** 调入仓库ID */
    private Long toWarehouseId;

    /** 状态 */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
