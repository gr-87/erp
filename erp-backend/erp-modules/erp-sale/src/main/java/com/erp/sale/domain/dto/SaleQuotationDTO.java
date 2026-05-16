package com.erp.sale.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售报价DTO
 */
@Data
public class SaleQuotationDTO {

    /** 客户ID */
    @NotNull(message = "客户不能为空")
    private Long customerId;

    /** 报价日期 */
    @NotNull(message = "报价日期不能为空")
    private LocalDate quotationDate;

    /** 有效期至 */
    private LocalDate validDate;

    /** 销售员ID */
    private Long salesmanId;

    /** 备注 */
    private String remark;

    /** 报价明细 */
    @NotEmpty(message = "报价明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;

        /** 数量 */
        @NotNull(message = "数量不能为空")
        private BigDecimal qty;

        /** 报价单价 */
        @NotNull(message = "单价不能为空")
        private BigDecimal price;

        /** 备注 */
        private String remark;
    }
}
