package com.erp.purchase.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购订单DTO
 */
@Data
public class PurOrderDTO {

    /** 供应商ID */
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    /** 订单日期 */
    @NotNull(message = "订单日期不能为空")
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectDate;

    /** 收货仓库ID */
    private Long warehouseId;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 备注 */
    private String remark;

    /** 订单明细 */
    @NotEmpty(message = "订单明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 订购数量 */
        @NotNull(message = "订购数量不能为空")
        private BigDecimal orderQty;

        /** 单价 */
        @NotNull(message = "单价不能为空")
        private BigDecimal price;

        /** 税率(%) */
        private BigDecimal taxRate;

        /** 备注 */
        private String remark;
    }
}
