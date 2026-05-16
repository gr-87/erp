package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 客户DTO
 */
@Data
public class CustomerDTO {

    /** 客户编码 */
    private String customerCode;

    /** 客户名称 */
    @NotBlank(message = "客户名称不能为空")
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
}
