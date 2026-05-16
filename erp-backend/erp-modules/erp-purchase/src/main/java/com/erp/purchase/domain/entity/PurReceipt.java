package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购入库单实体
 */
@Data
@TableName("pur_receipt")
public class PurReceipt {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 入库单号 */
    private String receiptNo;

    /** 关联采购订单ID */
    private Long orderId;

    /** 采购订单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 入库仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 入库日期 */
    private LocalDate receiptDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态(0草稿 1已确认) */
    private Integer status;

    /** 经办人ID */
    private Long operatorId;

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
