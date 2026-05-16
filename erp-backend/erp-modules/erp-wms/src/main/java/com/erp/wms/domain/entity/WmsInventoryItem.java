package com.erp.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 盘点明细实体
 */
@Data
@TableName("wms_inventory_item")
public class WmsInventoryItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 盘点单ID */
    private Long inventoryId;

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

    /** 系统数量 */
    private BigDecimal systemQty;

    /** 实盘数量 */
    private BigDecimal actualQty;

    /** 差异数量 */
    private BigDecimal diffQty;

    /** 成本单价 */
    private BigDecimal costPrice;

    /** 差异金额 */
    private BigDecimal diffAmount;

    /** 备注 */
    private String remark;
}
