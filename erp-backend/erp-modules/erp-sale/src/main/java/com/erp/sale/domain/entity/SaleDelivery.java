package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售发货单实体
 */
@Data
@TableName("sale_delivery")
public class SaleDelivery {

    @TableId(type = IdType.AUTO)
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

    /** 状态(0草稿 1已确认) */
    private Integer status;

    /** 发货人ID */
    private Long operatorId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
