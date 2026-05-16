package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单明细实体
 */
@Data
@TableName("sale_order_item")
public class SaleOrderItem {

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

    /** 单位名称 */
    private String unitName;

    /** 订购数量 */
    private BigDecimal orderQty;

    /** 已发货数量 */
    private BigDecimal deliveredQty;

    /** 单价 */
    private BigDecimal price;

    /** 折扣率(%) */
    private BigDecimal discountRate;

    /** 金额 */
    private BigDecimal amount;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 税率(%) */
    private BigDecimal taxRate;

    /** 备注 */
    private String remark;
}
