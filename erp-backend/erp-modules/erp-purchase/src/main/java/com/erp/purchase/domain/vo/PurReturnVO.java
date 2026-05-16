package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购退货列表VO
 */
@Data
public class PurReturnVO {

    private Long id;

    /** 退货单号 */
    private String returnNo;

    /** 供应商名称 */
    private String supplierName;

    /** 仓库名称 */
    private String warehouseName;

    /** 退货日期 */
    private LocalDate returnDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 退货原因 */
    private String returnReason;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 经办人姓名 */
    private String operatorName;

    /** 创建时间 */
    private LocalDateTime createTime;
}
