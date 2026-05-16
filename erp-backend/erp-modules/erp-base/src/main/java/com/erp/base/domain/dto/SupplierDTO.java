package com.erp.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 供应商DTO
 */
@Data
public class SupplierDTO {

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    /** 简称 */
    private String shortName;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 地址 */
    private String address;

    /** 开户银行 */
    private String bankName;

    /** 银行账号 */
    private String bankAccount;

    /** 税号 */
    private String taxNo;

    /** 营业执照URL */
    private String licenseUrl;

    /** 信用额度 */
    private BigDecimal creditLimit;

    /** 账期天数 */
    private Integer paymentDays;

    /** 合作开始日期 */
    private LocalDate cooperationDate;

    /** 等级(1普通 2优质 3战略) */
    private Integer level;

    /** 状态(0冻结 1正常 2黑名单) */
    private Integer status;

    /** 备注 */
    private String remark;
}
