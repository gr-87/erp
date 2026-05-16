package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款单实体
 */
@Data
@TableName("fin_receipt")
public class FinReceipt {

    @TableId(type = IdType.AUTO)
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

    /** 收款凭证URL */
    private String voucherUrl;

    /** 状态(0待审核 1已审核 2已驳回) */
    private Integer status;

    /** 制单人ID */
    private Long operatorId;

    /** 制单人姓名 */
    private String operatorName;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
