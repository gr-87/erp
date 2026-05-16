package com.erp.sale.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售发货DTO
 */
@Data
public class SaleDeliveryDTO {

    /** 关联销售订单ID */
    @NotNull(message = "销售订单不能为空")
    private Long orderId;

    /** 发货仓库ID */
    @NotNull(message = "发货仓库不能为空")
    private Long warehouseId;

    /** 发货日期 */
    @NotNull(message = "发货日期不能为空")
    private LocalDate deliveryDate;

    /** 收货地址 */
    private String deliveryAddress;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String contactPhone;

    /** 物流公司 */
    private String logisticsCompany;

    /** 物流单号 */
    private String logisticsNo;

    /** 备注 */
    private String remark;

    /** 发货明细 */
    @NotEmpty(message = "发货明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 订单明细ID */
        private Long orderItemId;

        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 发货数量 */
        @NotNull(message = "发货数量不能为空")
        private BigDecimal deliveryQty;

        /** 单价 */
        private BigDecimal price;

        /** 备注 */
        private String remark;
    }
}
