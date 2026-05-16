package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购订单详情VO
 */
@Data
public class PurOrderDetailVO {

    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 关联申请单ID */
    private Long requestId;

    /** 关联申请单号 */
    private String requestNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectDate;

    /** 收货仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 制单人ID */
    private Long operatorId;

    /** 制单人姓名 */
    private String operatorName;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 订单明细 */
    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private Long unitId;
        private String unitName;
        private BigDecimal orderQty;
        private BigDecimal receivedQty;
        /** 剩余可入库数量 */
        private BigDecimal remainQty;
        private BigDecimal price;
        private BigDecimal amount;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private String remark;
    }
}
