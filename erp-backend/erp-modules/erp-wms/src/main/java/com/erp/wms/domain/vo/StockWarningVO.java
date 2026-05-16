package com.erp.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 库存预警VO
 */
@Data
public class StockWarningVO {

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 规格型号 */
    private String spec;

    /** 单位名称 */
    private String unitName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 当前库存数量 */
    private BigDecimal currentQty;

    /** 安全库存 */
    private Integer safeStock;

    /** 缺货数量 */
    private BigDecimal shortageQty;
}
