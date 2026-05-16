package com.erp.base.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 */
@Data
@TableName("base_goods")
public class BaseGoods {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 简称 */
    private String shortName;

    /** 规格型号 */
    private String spec;

    /** 计量单位ID */
    private Long unitId;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 销售价 */
    private BigDecimal salePrice;

    /** 最低售价 */
    private BigDecimal minPrice;

    /** 主图URL */
    private String imageUrl;

    /** 图片列表(JSON) */
    private String images;

    /** 安全库存 */
    private Integer safeStock;

    /** 最大库存 */
    private Integer maxStock;

    /** 状态(0停用 1上架 2下架) */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /** 创建人ID */
    private Long createBy;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
