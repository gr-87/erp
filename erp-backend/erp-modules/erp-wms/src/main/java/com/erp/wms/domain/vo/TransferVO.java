package com.erp.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 调拨单VO
 */
@Data
public class TransferVO {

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

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 调拨原因 */
    private String transferReason;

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
