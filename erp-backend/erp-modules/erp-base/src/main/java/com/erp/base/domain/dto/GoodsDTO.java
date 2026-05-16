package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品DTO
 */
@Data
public class GoodsDTO {

    /** 分类ID */
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    @NotBlank(message = "商品名称不能为空")
    private String goodsName;

    /** 简称 */
    private String shortName;

    /** 规格型号 */
    private String spec;

    /** 计量单位ID */
    @NotNull(message = "计量单位不能为空")
    private Long unitId;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 销售价 */
    private BigDecimal salePrice;

    /** 最低售价 */
    private BigDecimal minPrice;

    /** 主图URL */
    private String imageUrl;

    /** 图片列表 */
    private List<String> images;

    /** 安全库存 */
    private Integer safeStock;

    /** 最大库存 */
    private Integer maxStock;

    /** 状态(0停用 1上架 2下架) */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 条码列表 */
    private List<String> barcodes;
}
