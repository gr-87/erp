package com.erp.finance.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 付款单详情VO
 */
@Data
public class PaymentDetailVO {

    private Long id;

    /** 付款单号 */
    private String paymentNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 付款日期 */
    private LocalDate paymentDate;

    /** 付款总金额 */
    private BigDecimal totalAmount;

    /** 付款方式(1银行转账 2现金 3支票) */
    private Integer paymentMethod;

    /** 付款账户 */
    private String bankAccount;

    /** 付款凭证URL */
    private String voucherUrl;

    /** 状态(0待审核 1已审核 2已驳回) */
    private Integer status;

    /** 制单人姓名 */
    private String operatorName;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 付款明细 */
    private List<PaymentItemVO> items;

    @Data
    public static class PaymentItemVO {
        private Long id;
        private Long payableId;
        private String payableNo;
        private BigDecimal payableAmount;
        private BigDecimal unpaidAmount;
        private BigDecimal thisPayAmount;
        private String remark;
    }
}
