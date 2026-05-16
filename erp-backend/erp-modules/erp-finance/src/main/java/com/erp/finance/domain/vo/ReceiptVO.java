package com.erp.finance.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款单VO
 */
@Data
public class ReceiptVO {

    private Long id;

    /** 收款单号 */
    private String receiptNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 收款日期 */
    private LocalDate receiptDate;

    /** 收款总金额 */
    private BigDecimal totalAmount;

    /** 收款方式(1银行转账 2现金 3支票 4微信 5支付宝) */
    private Integer receiptMethod;

    /** 收款账户 */
    private String bankAccount;

    /** 状态(0待审核 1已审核 2已驳回) */
    private Integer status;

    /** 制单人姓名 */
    private String operatorName;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
