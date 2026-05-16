package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售发货详情VO
 */
@Data
public class SaleDeliveryDetailVO {

    private Long id;

    /** 发货单号 */
    private String deliveryNo;

    /** 关联销售订单ID */
    private Long orderId;

    /** 销售订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 发货仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 发货日期 */
    private LocalDate deliveryDate;

    /** 收货地址 */
    private String deliveryAddress;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String contactPhone;

    /** 物流公司 */
    private String logisticsCompany;

    /** 物流单号 */
    private String logisticsNo;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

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
        private Long orderItemId;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private String unitName;
        private BigDecimal orderQty;
        private BigDecimal deliveryQty;
        private BigDecimal price;
        private BigDecimal amount;
        private String remark;
    }
}
