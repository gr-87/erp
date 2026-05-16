package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售订单实体
 */
@Data
@TableName("sale_order")
public class SaleOrder {

    @TableId(type = IdType.AUTO)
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

    /** 结算方式(1现结 2账期) */
    private Integer settlementType;

    /** 状态(0草稿 1待审核 2已审核 3部分发货 4已发货 5已完成 6已关闭) */
    private Integer status;

    /** 付款状态(0未付 1部分付 2已付清) */
    private Integer paymentStatus;

    /** 销售员ID */
    private Long salesmanId;

    /** 制单人ID */
    private Long operatorId;

    /** 审核人ID */
    private Long auditUserId;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
