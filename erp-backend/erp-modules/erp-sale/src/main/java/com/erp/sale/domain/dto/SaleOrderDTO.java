package com.erp.sale.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售订单DTO
 */
@Data
public class SaleOrderDTO {

    /** 客户ID */
    @NotNull(message = "客户不能为空")
    private Long customerId;

    /** 订单日期 */
    @NotNull(message = "订单日期不能为空")
    private LocalDate orderDate;

    /** 预计发货日期 */
    private LocalDate expectDate;

    /** 收货地址 */
    private String deliveryAddress;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String contactPhone;

    /** 整单折扣率(%) */
    private BigDecimal discountRate;

    /** 结算方式(1现结 2账期) */
    private Integer settlementType;

    /** 销售员ID */
    private Long salesmanId;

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

        /** 折扣率(%) */
        private BigDecimal discountRate;

        /** 税率(%) */
        private BigDecimal taxRate;

        /** 备注 */
        private String remark;
    }
}
