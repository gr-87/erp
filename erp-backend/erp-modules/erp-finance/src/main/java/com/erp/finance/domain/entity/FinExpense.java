package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用单实体
 */
@Data
@TableName("fin_expense")
public class FinExpense {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 费用单号 */
    private String expenseNo;

    /** 费用类型ID */
    private Long expenseTypeId;

    /** 费用类型名称 */
    private String expenseTypeName;

    /** 部门ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 费用日期 */
    private LocalDate expenseDate;

    /** 费用金额 */
    private BigDecimal amount;

    /** 支付方式(1银行转账 2现金 3支票) */
    private Integer paymentMethod;

    /** 申请人ID */
    private Long applicantId;

    /** 申请人姓名 */
    private String applicantName;

    /** 费用说明 */
    private String description;

    /** 凭证URL */
    private String voucherUrl;

    /** 状态(0待审核 1已审核 2已驳回 3已支付) */
    private Integer status;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 支付时间 */
    private LocalDateTime payTime;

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
