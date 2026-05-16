package com.erp.wms.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 调拨单DTO
 */
@Data
public class TransferDTO {

    /** 调拨单ID(编辑时使用) */
    private Long id;

    /** 调出仓库ID */
    @NotNull(message = "调出仓库不能为空")
    private Long fromWarehouseId;

    /** 调入仓库ID */
    @NotNull(message = "调入仓库不能为空")
    private Long toWarehouseId;

    /** 调拨日期 */
    @NotNull(message = "调拨日期不能为空")
    private LocalDate transferDate;

    /** 调拨原因 */
    private String transferReason;

    /** 备注 */
    private String remark;

    /** 调拨明细 */
    @NotEmpty(message = "调拨明细不能为空")
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品不能为空")
        private Long goodsId;

        /** 调拨数量 */
        @NotNull(message = "调拨数量不能为空")
        private BigDecimal transferQty;

        /** 备注 */
        private String remark;
    }
}
