package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售订单列表VO
 */
@Data
public class SaleOrderVO {

    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计发货日期 */
    private LocalDate expectDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 已收金额 */
    private BigDecimal receivedAmount;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 付款状态 */
    private Integer paymentStatus;

    /** 付款状态名称 */
    private String paymentStatusName;

    /** 销售员ID */
    private Long salesmanId;

    /** 销售员姓名 */
    private String salesmanName;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
