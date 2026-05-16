package com.erp.base.domain.dto;

import lombok.Data;

/**
 * 商品查询DTO
 */
@Data
public class GoodsQueryDTO {

    /** 分类ID */
    private Long categoryId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 状态 */
    private Integer status;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;
}
