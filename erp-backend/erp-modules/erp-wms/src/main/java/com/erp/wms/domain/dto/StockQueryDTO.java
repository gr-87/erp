package com.erp.wms.domain.dto;

import lombok.Data;

/**
 * 库存查询DTO
 */
@Data
public class StockQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 仓库ID */
    private Long warehouseId;

    /** 分类ID */
    private Long categoryId;

    /** 是否预警(1是 0否) */
    private Integer warning;
}
