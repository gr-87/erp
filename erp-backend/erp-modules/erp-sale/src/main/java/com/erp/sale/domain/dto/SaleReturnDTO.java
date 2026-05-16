package com.erp.sale.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售退货DTO
 */
@Data
public class SaleReturnDTO {

    /** 关联发货单ID */
    private Long deliveryId;

    /** 客户ID */
    @NotNull(message = "客户不能为空")
    private Long customerId;

    /** 退货入库仓库ID */
    @NotNull(message = "退货仓库不能为空")
    private Long warehouseId;

    /** 退货日期 */
    @NotNull(message = "退货日期不能为空")
    private LocalDate returnDate;

    /** 退货原因 */
    private String returnReason;

    /** 质检结果(1合格 2不合格) */
    private Integer qualityStatus;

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
