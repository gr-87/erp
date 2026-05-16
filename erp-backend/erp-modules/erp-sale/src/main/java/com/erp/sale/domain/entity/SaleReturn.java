package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售退货单实体
 */
@Data
@TableName("sale_return")
public class SaleReturn {

    @TableId(type = IdType.AUTO)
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

    /** 退货日期 */
    private LocalDate returnDate;

    /** 总数量 */
    private BigDecimal totalQty;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 退货原因 */
    private String returnReason;

    /** 质检结果(1合格 2不合格) */
    private Integer qualityStatus;

    /** 状态(0草稿 1已确认) */
    private Integer status;

    /** 经办人ID */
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
