package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单详情VO
 */
@Data
public class SaleOrderDetailVO {

    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 关联报价单ID */
    private Long quotationId;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计发货日期 */
    private LocalDate expectDate;

    /** 收货地址 */
    private String deliveryAddress;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String contactPhone;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 整单折扣率(%) */
    private BigDecimal discountRate;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 已收金额 */
    private BigDecimal receivedAmount;

    /** 结算方式 */
    private Integer settlementType;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 付款状态 */
    private Integer paymentStatus;

    /** 销售员ID */
    private Long salesmanId;

    /** 销售员姓名 */
    private String salesmanName;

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
        private BigDecimal orderQty;
        private BigDecimal deliveredQty;
        private BigDecimal remainQty;
        private BigDecimal price;
        private BigDecimal discountRate;
        private BigDecimal amount;
        private BigDecimal taxRate;
        private String remark;
    }
}
