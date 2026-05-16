package com.erp.pos.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 零售支付记录实体
 */
@Data
@TableName("pos_sale_payment")
public class PosSalePayment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 零售单ID */
    private Long saleId;

    /** 支付方式(1现金 2微信 3支付宝 4银行卡 5会员储值) */
    private Integer paymentMethod;

    /** 支付金额 */
    private BigDecimal amount;

    /** 支付流水号 */
    private String paymentNo;

    /** 支付时间 */
    private LocalDateTime paymentTime;
}
