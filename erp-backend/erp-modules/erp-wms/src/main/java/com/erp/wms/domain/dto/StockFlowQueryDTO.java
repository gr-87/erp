package com.erp.wms.domain.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 库存流水查询DTO
 */
@Data
public class StockFlowQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 商品ID */
    private Long goodsId;

    /** 仓库ID */
    private Long warehouseId;

    /** 流水类型(1采购入库 2采购退货 3销售出库 4销售退货 5调拨入 6调拨出 7盘盈 8盘亏) */
    private Integer flowType;

    /** 单据号 */
    private String billNo;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;
}
