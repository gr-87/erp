package com.erp.sale.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售报价单实体
 */
@Data
@TableName("sale_quotation")
public class SaleQuotation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 报价单号 */
    private String quotationNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 报价日期 */
    private LocalDate quotationDate;

    /** 有效期至 */
    private LocalDate validDate;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 状态(0草稿 1已发送 2已确认 3已失效 4已转订单) */
    private Integer status;

    /** 销售员ID */
    private Long salesmanId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
