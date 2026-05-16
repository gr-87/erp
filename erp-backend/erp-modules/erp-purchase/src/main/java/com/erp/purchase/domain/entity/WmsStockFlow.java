package com.erp.purchase.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水实体
 */
@Data
@TableName("wms_stock_flow")
public class WmsStockFlow {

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

    /** 流水类型(1采购入库 2采购退货 3销售出库 4销售退货 5调拨入 6调拨出 7盘盈 8盘亏) */
    private Integer flowType;

    /** 流水数量(正入负出) */
    private BigDecimal flowQty;

    /** 变动前数量 */
    private BigDecimal beforeQty;

    /** 变动后数量 */
    private BigDecimal afterQty;

    /** 单据类型 */
    private String billType;

    /** 单据ID */
    private Long billId;

    /** 单据号 */
    private String billNo;

    /** 操作人ID */
    private Long operatorId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
