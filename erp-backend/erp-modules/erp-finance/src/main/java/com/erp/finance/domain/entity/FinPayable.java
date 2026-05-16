package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应付账款实体
 */
@Data
@TableName("fin_payable")
public class FinPayable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 应付单号 */
    private String payableNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 单据类型(RECEIPT入库 RETURN退货) */
    private String billType;

    /** 单据ID */
    private Long billId;

    /** 单据号 */
    private String billNo;

    /** 单据日期 */
    private LocalDate billDate;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 未付金额 */
    private BigDecimal unpaidAmount;

    /** 状态(0未付 1部分付 2已付) */
    private Integer status;

    /** 到期日期 */
    private LocalDate dueDate;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
