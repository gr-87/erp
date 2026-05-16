package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售退货详情VO
 */
@Data
public class SaleReturnDetailVO {

    private Long id;

    /** 退货单号 */
    private String returnNo;

    /** 关联发货单ID */
    private Long deliveryId;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 退货入库仓库ID */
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

    /** 质检结果 */
    private Integer qualityStatus;

    /** 质检结果名称 */
    private String qualityStatusName;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 明细列表 */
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
