package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存实体
 */
@Data
@TableName("wms_stock")
public class WmsStock {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 仓库ID */
    private Long warehouseId;

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 库存数量 */
    private BigDecimal stockQty;

    /** 锁定数量 */
    private BigDecimal lockQty;

    /** 可用数量 */
    private BigDecimal availableQty;

    /** 成本单价 */
    private BigDecimal costPrice;

    /** 成本金额 */
    private BigDecimal costAmount;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
