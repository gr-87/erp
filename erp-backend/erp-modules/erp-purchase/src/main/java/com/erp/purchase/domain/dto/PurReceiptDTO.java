package com.erp.purchase.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购入库DTO
 */
@Data
public class PurReceiptDTO {

    /** 关联采购订单ID */
    @NotNull(message = "采购订单不能为空")
    private Long orderId;

    /** 入库仓库ID */
    @NotNull(message = "入库仓库不能为空")
    private Long warehouseId;

    /** 入库日期 */
    @NotNull(message = "入库日期不能为空")
    private LocalDate receiptDate;

    /** 备注 */
    private String remark;

    /** 入库明细 */
    @NotEmpty(message = "入库明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 订单明细ID */
        private Long orderItemId;

        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 入库数量 */
        @NotNull(message = "入库数量不能为空")
        private BigDecimal receiptQty;

        /** 单价 */
        private BigDecimal price;

        /** 备注 */
        private String remark;
    }
}
