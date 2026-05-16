package com.erp.pos.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 零售单VO
 */
@Data
public class PosSaleVO {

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
}
