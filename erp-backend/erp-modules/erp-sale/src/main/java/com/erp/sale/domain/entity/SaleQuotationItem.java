package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售报价明细实体
 */
@Data
@TableName("sale_quotation_item")
public class SaleQuotationItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 报价单ID */
    private Long quotationId;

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

    /** 报价单价 */
    private BigDecimal price;

    /** 金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;
}
