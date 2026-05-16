package com.erp.base.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户实体
 */
@Data
@TableName("base_customer")
public class BaseCustomer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 客户编码 */
    private String customerCode;

    /** 客户名称 */
    private String customerName;

    /** 简称 */
    private String shortName;

    /** 类型(1个人 2企业) */
    private Integer customerType;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 地址 */
    private String address;

    /** 信用额度 */
    private BigDecimal creditLimit;

    /** 账期天数 */
    private Integer paymentDays;

    /** 税号 */
    private String taxNo;

    /** 发票抬头 */
    private String invoiceTitle;

    /** 所属销售员ID */
    private Long salesmanId;

    /** 等级(1潜在 2普通 3VIP) */
    private Integer level;

    /** 状态(0冻结 1正常) */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /** 创建人ID */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
