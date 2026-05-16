package com.erp.base.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计量单位VO
 */
@Data
public class UnitVO {

    private Long id;

    private String unitName;

    private String unitSymbol;

    private Long groupId;

    private BigDecimal rate;

    private Integer status;

    private LocalDateTime createTime;
}
