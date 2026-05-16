package com.erp.finance.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 费用类型实体
 */
@Data
@TableName("fin_expense_type")
public class FinExpenseType {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类型编码 */
    private String typeCode;

    /** 类型名称 */
    private String typeName;

    /** 父类型ID */
    private Long parentId;

    /** 排序 */
    private Integer sort;

    /** 状态(0禁用 1启用) */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
