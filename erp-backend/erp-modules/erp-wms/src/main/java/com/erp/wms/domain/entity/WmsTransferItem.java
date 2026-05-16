package com.erp.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 调拨明细实体
 */
@Data
@TableName("wms_transfer_item")
public class WmsTransferItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调拨单ID */
    private Long transferId;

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

    /** 调拨数量 */
    private BigDecimal transferQty;

    /** 实际调出数量 */
    private BigDecimal actualOutQty;

    /** 实际调入数量 */
    private BigDecimal actualInQty;

    /** 成本单价 */
    private BigDecimal costPrice;

    /** 金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;
}
