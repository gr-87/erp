package com.erp.base.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品详情VO
 */
@Data
public class GoodsDetailVO {

    private Long id;

    private Long categoryId;

    private String categoryName;

    private String goodsCode;

    private String goodsName;

    private String shortName;

    private String spec;

    private Long unitId;

    private String unitName;

    private BigDecimal costPrice;

    private BigDecimal salePrice;

    private BigDecimal minPrice;

    private String imageUrl;

    private List<String> images;

    private Integer safeStock;

    private Integer maxStock;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 条码列表 */
    private List<BarcodeVO> barcodes;

    @Data
    public static class BarcodeVO {
        private Long id;
        private String barcode;
        private Integer isDefault;
    }
}
