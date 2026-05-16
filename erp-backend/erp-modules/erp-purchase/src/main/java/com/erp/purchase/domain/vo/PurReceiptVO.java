package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购入库列表VO
 */
@Data
public class PurReceiptVO {

    private Long id;

    /** 入库单号 */
    private String receiptNo;

    /** 采购订单号 */
    private String orderNo;

    /** 供应商名称 */
    private String supplierName;

    /** 仓库名称 */
    private String warehouseName;

    /** 入库日期 */
    private LocalDate receiptDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 经办人姓名 */
    private String operatorName;

    /** 创建时间 */
    private LocalDateTime createTime;
}
