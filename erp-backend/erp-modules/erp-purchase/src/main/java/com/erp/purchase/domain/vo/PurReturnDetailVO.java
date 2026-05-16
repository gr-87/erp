package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购退货详情VO
 */
@Data
public class PurReturnDetailVO {

    private Long id;

    /** 退货单号 */
    private String returnNo;

    /** 关联入库单ID */
    private Long receiptId;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 退货仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 退货日期 */
    private LocalDate returnDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 退货原因 */
    private String returnReason;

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

    /** 退货明细 */
    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private String unitName;
        private BigDecimal returnQty;
        private BigDecimal price;
        private BigDecimal amount;
        private String returnReason;
    }
}
