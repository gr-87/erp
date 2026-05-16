package com.erp.base.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类树VO
 */
@Data
public class CategoryTreeVO {

    private Long id;

    private Long parentId;

    private String categoryName;

    private String categoryCode;

    private Integer level;

    private Integer sort;

    private Integer status;

    private LocalDateTime createTime;

    private List<CategoryTreeVO> children;
}
