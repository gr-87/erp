package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 分类DTO
 */
@Data
public class CategoryDTO {

    /** 父分类ID */
    private Long parentId;

    /** 分类名称 */
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    /** 分类编码 */
    private String categoryCode;

    /** 排序 */
    private Integer sort;

    /** 状态 */
    private Integer status;
}
