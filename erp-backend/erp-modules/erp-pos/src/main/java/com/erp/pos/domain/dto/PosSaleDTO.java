package com.erp.pos.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 零售单DTO
 */
@Data
public class PosSaleDTO {

    /** 门店/仓库ID */
    @NotNull(message = "门店不能为空")
    private Long warehouseId;

    /** 会员ID */
    private Long memberId;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 实收金额 */
    private BigDecimal receivedAmount;

    /** 备注 */
    private String remark;

    /** 商品明细 */
    @NotEmpty(message = "商品明细不能为空")
    private List<ItemDTO> items;

    /** 支付明细 */
    private List<PaymentDTO> payments;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品不能为空")
        private Long goodsId;

        /** 数量 */
        @NotNull(message = "数量不能为空")
        private BigDecimal qty;

        /** 单价 */
        @NotNull(message = "单价不能为空")
        private BigDecimal price;

        /** 折扣率(%) */
        private BigDecimal discountRate;
    }

    @Data
    public static class PaymentDTO {
        /** 支付方式(1现金 2微信 3支付宝 4银行卡 5会员储值) */
        @NotNull(message = "支付方式不能为空")
        private Integer paymentMethod;

        /** 支付金额 */
        @NotNull(message = "支付金额不能为空")
        private BigDecimal amount;

        /** 支付流水号 */
        private String paymentNo;
    }
}
