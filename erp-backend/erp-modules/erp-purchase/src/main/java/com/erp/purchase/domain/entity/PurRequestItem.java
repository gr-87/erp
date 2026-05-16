package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购申请明细实体
 */
@Data
@TableName("pur_request_item")
public class PurRequestItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 申请单ID */
    private Long requestId;

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 规格型号 */
    private String spec;

    /** 单位ID */
    private Long unitId;

    /** 单位名称 */
    private String unitName;

    /** 申请数量 */
    private BigDecimal requestQty;

    /** 参考单价 */
    private BigDecimal referencePrice;

    /** 金额 */
    private BigDecimal amount;

    /** 备注 */
    private String remark;
}
