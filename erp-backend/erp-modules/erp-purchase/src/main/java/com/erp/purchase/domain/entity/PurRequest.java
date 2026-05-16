package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购申请单实体
 */
@Data
@TableName("pur_request")
public class PurRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 申请单号 */
    private String requestNo;

    /** 申请日期 */
    private LocalDate requestDate;

    /** 期望到货日期 */
    private LocalDate expectDate;

    /** 申请人ID */
    private Long applicantId;

    /** 申请部门ID */
    private Long deptId;

    /** 申请总金额 */
    private BigDecimal totalAmount;

    /** 状态(0草稿 1待审核 2已审核 3已驳回 4已转订单) */
    private Integer status;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 申请备注 */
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
