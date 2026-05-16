package com.erp.finance.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 费用单DTO
 */
@Data
public class ExpenseDTO {

    /** 费用类型ID */
    @NotNull(message = "费用类型不能为空")
    private Long expenseTypeId;

    /** 部门ID */
    private Long deptId;

    /** 费用日期 */
    @NotNull(message = "费用日期不能为空")
    private LocalDate expenseDate;

    /** 费用金额 */
    @NotNull(message = "费用金额不能为空")
    private BigDecimal amount;

    /** 支付方式(1银行转账 2现金 3支票) */
    private Integer paymentMethod;

    /** 费用说明 */
    private String description;

    /** 凭证URL */
    private String voucherUrl;

    /** 备注 */
    private String remark;
}
