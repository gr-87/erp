package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 收款明细实体
 */
@Data
@TableName("fin_receipt_item")
public class FinReceiptItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 收款单ID */
    private Long receiptId;

    /** 应收单ID */
    private Long receivableId;

    /** 应收单号 */
    private String receivableNo;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 未收金额 */
    private BigDecimal unreceivedAmount;

    /** 本次收款金额 */
    private BigDecimal thisReceiptAmount;

    /** 备注 */
    private String remark;
}
