package com.erp.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存VO
 */
@Data
public class StockVO {

    private Long id;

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

    /** 分类名称 */
    private String categoryName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 当前库存数量 */
    private BigDecimal currentQty;

    /** 锁定数量 */
    private BigDecimal lockQty;

    /** 可用数量 */
    private BigDecimal availableQty;

    /** 成本单价 */
    private BigDecimal costPrice;

    /** 成本金额 */
    private BigDecimal costAmount;

    /** 安全库存 */
    private Integer safeStock;

    /** 是否预警 */
    private Boolean warning;

    /** 商品图片 */
    private String imageUrl;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
