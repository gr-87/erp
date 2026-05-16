package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单列表VO
 */
@Data
public class PurOrderVO {

    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectDate;

    /** 仓库名称 */
    private String warehouseName;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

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

    /** 创建时间 */
    private LocalDateTime createTime;
}
