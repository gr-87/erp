package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售发货明细实体
 */
@Data
@TableName("sale_delivery_item")
public class SaleDeliveryItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发货单ID */
    private Long deliveryId;

    /** 订单明细ID */
    private Long orderItemId;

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

    /** 订购数量 */
    private BigDecimal orderQty;

    /** 发货数量 */
    private BigDecimal deliveryQty;

    /** 单价 */
    private BigDecimal price;

    /** 金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;
}
