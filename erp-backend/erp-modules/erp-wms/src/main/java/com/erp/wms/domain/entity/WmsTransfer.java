package com.erp.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 调拨单实体
 */
@Data
@TableName("wms_transfer")
public class WmsTransfer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调拨单号 */
    private String transferNo;

    /** 调出仓库ID */
    private Long fromWarehouseId;

    /** 调出仓库名称 */
    private String fromWarehouseName;

    /** 调入仓库ID */
    private Long toWarehouseId;

    /** 调入仓库名称 */
    private String toWarehouseName;

    /** 调拨日期 */
    private LocalDate transferDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态(0草稿 1待审核 2已审核 3调出中 4已完成 5已取消) */
    private Integer status;

    /** 调拨原因 */
    private String transferReason;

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

    /** 调出时间 */
    private LocalDateTime outTime;

    /** 调出确认人ID */
    private Long outUserId;

    /** 调出确认人姓名 */
    private String outUserName;

    /** 调入时间 */
    private LocalDateTime inTime;

    /** 调入确认人ID */
    private Long inUserId;

    /** 调入确认人姓名 */
    private String inUserName;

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
