package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 付款明细实体
 */
@Data
@TableName("fin_payment_item")
public class FinPaymentItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 付款单ID */
    private Long paymentId;

    /** 应付单ID */
    private Long payableId;

    /** 应付单号 */
    private String payableNo;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 未付金额 */
    private BigDecimal unpaidAmount;

    /** 本次付款金额 */
    private BigDecimal thisPayAmount;

    /** 备注 */
    private String remark;
}
