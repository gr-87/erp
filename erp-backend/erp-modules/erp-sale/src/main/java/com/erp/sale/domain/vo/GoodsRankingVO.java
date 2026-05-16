package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品销售排行VO
 */
@Data
public class GoodsRankingVO {

    /** 商品ID */
    private Long goodsId;

    /** 商品名称 */
    private String goodsName;

    /** 商品编码 */
    private String goodsCode;

    /** 销售额 */
    private BigDecimal totalAmount;

    /** 销售数量 */
    private BigDecimal totalQty;

    /** 订单数 */
    private Integer orderCount;
}
