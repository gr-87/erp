package com.erp.pos.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交班记录实体
 */
@Data
@TableName("pos_shift")
public class PosShift {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 班次号 */
    private String shiftNo;

    /** 门店/仓库ID */
    private Long warehouseId;

    /** 门店/仓库名称 */
    private String warehouseName;

    /** 收银员ID */
    private Long cashierId;

    /** 收银员姓名 */
    private String cashierName;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 期初金额 */
    private BigDecimal openingAmount;

    /** 销售金额 */
    private BigDecimal saleAmount;

    /** 退货金额 */
    private BigDecimal returnAmount;

    /** 现金收款 */
    private BigDecimal cashAmount;

    /** 实际现金 */
    private BigDecimal actualAmount;

    /** 差异金额 */
    private BigDecimal difference;

    /** 销售笔数 */
    private Integer saleCount;

    /** 退货笔数 */
    private Integer returnCount;

    /** 状态(0进行中 1已交班) */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
