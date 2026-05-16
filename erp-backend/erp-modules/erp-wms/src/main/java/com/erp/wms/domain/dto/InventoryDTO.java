package com.erp.wms.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 盘点单DTO
 */
@Data
public class InventoryDTO {

    /** 盘点单ID(编辑时使用) */
    private Long id;

    /** 盘点仓库ID */
    @NotNull(message = "仓库不能为空")
    private Long warehouseId;

    /** 盘点类型(1全盘 2抽盘) */
    private Integer inventoryType = 1;

    /** 盘点日期 */
    @NotNull(message = "盘点日期不能为空")
    private LocalDate inventoryDate;

    /** 备注 */
    private String remark;

    /** 盘点明细 */
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        /** 商品ID */
        @NotNull(message = "商品不能为空")
        private Long goodsId;

        /** 实盘数量 */
        private BigDecimal actualQty;

        /** 备注 */
        private String remark;
    }
}
