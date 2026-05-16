package com.erp.pos.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 零售单实体
 */
@Data
@TableName("pos_sale")
public class PosSale {

    @TableId(type = IdType.AUTO)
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

    /** 收银员ID */
    private Long cashierId;

    /** 收银员姓名 */
    private String cashierName;

    /** 班次ID */
    private Long shiftId;

    /** 状态(0挂单 1已完成 2已退货) */
    private Integer status;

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
