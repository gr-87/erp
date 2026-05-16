package com.erp.base.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计量单位实体
 */
@Data
@TableName("base_unit")
public class BaseUnit {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 单位名称 */
    private String unitName;

    /** 单位符号 */
    private String unitSymbol;

    /** 单位组ID */
    private Long groupId;

    /** 换算比例 */
    private BigDecimal rate;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
