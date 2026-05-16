package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购入库详情VO
 */
@Data
public class PurReceiptDetailVO {

    private Long id;

    /** 入库单号 */
    private String receiptNo;

    /** 关联采购订单ID */
    private Long orderId;

    /** 采购订单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 入库仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 入库日期 */
    private LocalDate receiptDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 经办人ID */
    private Long operatorId;

    /** 经办人姓名 */
    private String operatorName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 入库明细 */
    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Long orderItemId;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private String unitName;
        private BigDecimal orderQty;
        private BigDecimal receiptQty;
        private BigDecimal price;
        private BigDecimal amount;
        private String remark;
    }
}
