package com.erp.pos.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 零售单查询DTO
 */
@Data
public class PosSaleQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 零售单号 */
    private String saleNo;

    /** 门店/仓库ID */
    private Long warehouseId;

    /** 收银员ID */
    private Long cashierId;

    /** 状态 */
    private Integer status;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
