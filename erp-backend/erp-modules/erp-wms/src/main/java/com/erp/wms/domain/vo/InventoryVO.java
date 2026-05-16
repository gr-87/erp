package com.erp.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 盘点单VO
 */
@Data
public class InventoryVO {

    private Long id;

    /** 盘点单号 */
    private String inventoryNo;

    /** 盘点仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 盘点类型 */
    private Integer inventoryType;

    /** 盘点类型名称 */
    private String inventoryTypeName;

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

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 制单人姓名 */
    private String operatorName;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;
}
