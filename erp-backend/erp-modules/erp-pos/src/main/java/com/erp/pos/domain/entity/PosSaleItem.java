package com.erp.pos.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 零售明细实体
 */
@Data
@TableName("pos_sale_item")
public class PosSaleItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 零售单ID */
    private Long saleId;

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

    /** 数量 */
    private BigDecimal qty;

    /** 单价 */
    private BigDecimal price;

    /** 折扣率(%) */
    private BigDecimal discountRate;

    /** 金额 */
    private BigDecimal amount;

    /** 成本价 */
    private BigDecimal costPrice;
}
