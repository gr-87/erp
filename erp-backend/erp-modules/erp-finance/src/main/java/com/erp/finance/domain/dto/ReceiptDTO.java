package com.erp.finance.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 收款单DTO
 */
@Data
public class ReceiptDTO {

    /** 客户ID */
    @NotNull(message = "客户不能为空")
    private Long customerId;

    /** 收款日期 */
    @NotNull(message = "收款日期不能为空")
    private LocalDate receiptDate;

    /** 收款总金额 */
    @NotNull(message = "收款金额不能为空")
    private BigDecimal totalAmount;

    /** 收款方式(1银行转账 2现金 3支票 4微信 5支付宝) */
    private Integer receiptMethod;

    /** 收款账户 */
    private String bankAccount;

    /** 收款凭证URL */
    private String voucherUrl;

    /** 备注 */
    private String remark;

    /** 收款明细 */
    @NotEmpty(message = "收款明细不能为空")
    private List<ReceiptItemDTO> items;

    @Data
    public static class ReceiptItemDTO {
        /** 应收单ID */
        @NotNull(message = "应收单ID不能为空")
        private Long receivableId;

        /** 本次收款金额 */
        @NotNull(message = "收款金额不能为空")
        private BigDecimal thisReceiptAmount;

        /** 备注 */
        private String remark;
    }
}
