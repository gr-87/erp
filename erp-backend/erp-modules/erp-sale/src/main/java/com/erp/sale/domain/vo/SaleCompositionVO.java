package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售构成分析VO
 */
@Data
public class SaleCompositionVO {

    /** 分类/客户名称 */
    private String name;

    /** 销售额 */
    private BigDecimal amount;

    /** 占比 */
    private BigDecimal percentage;
}
