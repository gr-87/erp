package com.erp.purchase.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购退货DTO
 */
@Data
public class PurReturnDTO {

    /** 关联入库单ID */
    private Long receiptId;

    /** 供应商ID */
    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    /** 退货仓库ID */
    @NotNull(message = "退货仓库不能为空")
    private Long warehouseId;

    /** 退货日期 */
    @NotNull(message = "退货日期不能为空")
    private LocalDate returnDate;

    /** 退货原因 */
    private String returnReason;

    /** 备注 */
    private String remark;

    /** 退货明细 */
    @NotEmpty(message = "退货明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 退货数量 */
        @NotNull(message = "退货数量不能为空")
        private BigDecimal returnQty;

        /** 单价 */
        private BigDecimal price;

        /** 退货原因 */
        private String returnReason;
    }
}
