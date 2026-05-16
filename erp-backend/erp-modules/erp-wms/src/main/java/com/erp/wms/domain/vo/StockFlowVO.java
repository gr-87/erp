package com.erp.wms.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水VO
 */
@Data
public class StockFlowVO {

    private Long id;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 商品ID */
    private Long goodsId;

    /** 商品编码 */
    private String goodsCode;

    /** 商品名称 */
    private String goodsName;

    /** 流水类型 */
    private Integer flowType;

    /** 流水类型名称 */
    private String flowTypeName;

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
    private LocalDateTime createTime;
}
