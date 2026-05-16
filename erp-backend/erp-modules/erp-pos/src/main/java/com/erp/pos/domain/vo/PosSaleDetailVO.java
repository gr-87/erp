package com.erp.pos.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 零售单详情VO
 */
@Data
public class PosSaleDetailVO {

    private Long id;

    /** 零售单号 */
    private String saleNo;

    /** 门店/仓库ID */
    private Long warehouseId;

    /** 门店/仓库名称 */
    private String warehouseName;

    /** 销售日期 */
    private LocalDate saleDate;

    /** 销售时间 */
    private LocalDateTime saleTime;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 实收金额 */
    private BigDecimal receivedAmount;

    /** 找零金额 */
    private BigDecimal changeAmount;

    /** 会员ID */
    private Long memberId;

    /** 会员名称 */
    private String memberName;

    /** 收银员姓名 */
    private String cashierName;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 商品明细 */
    private List<ItemVO> items;

    /** 支付明细 */
    private List<PaymentVO> payments;

    @Data
    public static class ItemVO {
        private Long id;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private String unitName;
        private BigDecimal qty;
        private BigDecimal price;
        private BigDecimal discountRate;
        private BigDecimal amount;
    }

    @Data
    public static class PaymentVO {
        private Long id;
        private Integer paymentMethod;
        private String paymentMethodName;
        private BigDecimal amount;
        private String paymentNo;
        private LocalDateTime paymentTime;
    }
}
