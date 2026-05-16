package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购订单明细实体
 */
@Data
@TableName("pur_order_item")
public class PurOrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 规格型号 */
    private String spec;

    /** 单位ID */
    private Long unitId;

    /** 单位名称 */
    private String unitName;

    /** 订购数量 */
    private BigDecimal orderQty;

    /** 已入库数量 */
    private BigDecimal receivedQty;

    /** 单价 */
    private BigDecimal price;

    /** 金额 */
    private BigDecimal amount;

    /** 税率(%) */
    private BigDecimal taxRate;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 备注 */
    private String remark;
}
