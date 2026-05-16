package com.erp.purchase.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 采购申请DTO
 */
@Data
public class PurRequestDTO {

    /** 申请日期 */
    @NotNull(message = "申请日期不能为空")
    private LocalDate requestDate;

    /** 期望到货日期 */
    private LocalDate expectDate;

    /** 申请备注 */
    private String remark;

    /** 申请明细 */
    @NotEmpty(message = "申请明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 申请数量 */
        @NotNull(message = "申请数量不能为空")
        private BigDecimal requestQty;

        /** 参考单价 */
        private BigDecimal referencePrice;

        /** 备注 */
        private String remark;
    }
}
