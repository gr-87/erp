package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单实体
 */
@Data
@TableName("pur_order")
public class PurOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 关联申请单ID */
    private Long requestId;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectDate;

    /** 收货仓库ID */
    private Long warehouseId;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 状态(0草稿 1待审核 2已审核 3部分入库 4已完成 5已关闭) */
    private Integer status;

    /** 制单人ID */
    private Long operatorId;

    /** 审核人ID */
    private Long auditUserId;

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
