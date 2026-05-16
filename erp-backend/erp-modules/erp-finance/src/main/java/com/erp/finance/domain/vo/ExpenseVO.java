package com.erp.finance.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用单VO
 */
@Data
public class ExpenseVO {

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

    /** 申请人姓名 */
    private String applicantName;

    /** 费用说明 */
    private String description;

    /** 状态(0待审核 1已审核 2已驳回 3已支付) */
    private Integer status;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
