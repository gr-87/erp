package com.erp.finance.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 付款单DTO
 */
@Data
public class PaymentDTO {

    /** 供应商ID */
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    /** 付款日期 */
    @NotNull(message = "付款日期不能为空")
    private LocalDate paymentDate;

    /** 付款总金额 */
    @NotNull(message = "付款金额不能为空")
    private BigDecimal totalAmount;

    /** 付款方式(1银行转账 2现金 3支票) */
    private Integer paymentMethod;

    /** 付款账户 */
    private String bankAccount;

    /** 付款凭证URL */
    private String voucherUrl;

    /** 备注 */
    private String remark;

    /** 付款明细 */
    @NotEmpty(message = "付款明细不能为空")
    private List<PaymentItemDTO> items;

    @Data
    public static class PaymentItemDTO {
        /** 应付单ID */
        @NotNull(message = "应付单ID不能为空")
        private Long payableId;

        /** 本次付款金额 */
        @NotNull(message = "付款金额不能为空")
        private BigDecimal thisPayAmount;

        /** 备注 */
        private String remark;
    }
}
