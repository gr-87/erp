package com.erp.pos.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 交班DTO
 */
@Data
public class ShiftDTO {

    /** 门店/仓库ID */
    @NotNull(message = "门店不能为空")
    private Long warehouseId;

    /** 期初金额(开班时使用) */
    private BigDecimal openingAmount;

    /** 实际现金(交班时使用) */
    private BigDecimal actualAmount;

    /** 备注 */
    private String remark;
}
