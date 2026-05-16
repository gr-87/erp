package com.erp.wms.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 盘点单实体
 */
@Data
@TableName("wms_inventory")
public class WmsInventory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 盘点单号 */
    private String inventoryNo;

    /** 盘点仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 盘点类型(1全盘 2抽盘) */
    private Integer inventoryType;

    /** 盘点日期 */
    private LocalDate inventoryDate;

    /** 盘盈总数量 */
    private BigDecimal totalProfitQty;

    /** 盘盈总金额 */
    private BigDecimal totalProfitAmount;

    /** 盘亏总数量 */
    private BigDecimal totalLossQty;

    /** 盘亏总金额 */
    private BigDecimal totalLossAmount;

    /** 状态(0草稿 1盘点中 2待审核 3已审核 4已取消) */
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
