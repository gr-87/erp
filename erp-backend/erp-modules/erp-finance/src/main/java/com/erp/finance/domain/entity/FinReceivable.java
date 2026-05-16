package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应收账款实体
 */
@Data
@TableName("fin_receivable")
public class FinReceivable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 应收单号 */
    private String receivableNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 单据类型(DELIVERY发货 RETURN退货) */
    private String billType;

    /** 单据ID */
    private Long billId;

    /** 单据号 */
    private String billNo;

    /** 单据日期 */
    private LocalDate billDate;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 已收金额 */
    private BigDecimal receivedAmount;

    /** 未收金额 */
    private BigDecimal unreceiveAmount;

    /** 状态(0未收 1部分收 2已收) */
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
