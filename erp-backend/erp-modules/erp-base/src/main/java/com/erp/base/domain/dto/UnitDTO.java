package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 计量单位DTO
 */
@Data
public class UnitDTO {

    /** 单位名称 */
    @NotBlank(message = "单位名称不能为空")
    private String unitName;

    /** 单位符号 */
    private String unitSymbol;

    /** 单位组ID */
    private Long groupId;

    /** 换算比例 */
    private BigDecimal rate;

    /** 状态 */
    private Integer status;
}
