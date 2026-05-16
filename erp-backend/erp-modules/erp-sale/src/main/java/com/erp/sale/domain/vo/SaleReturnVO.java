package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售退货列表VO
 */
@Data
public class SaleReturnVO {

    private Long id;

    /** 退货单号 */
    private String returnNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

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

    /** 质检结果 */
    private Integer qualityStatus;

    /** 质检结果名称 */
    private String qualityStatusName;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 创建时间 */
    private LocalDateTime createTime;
}
