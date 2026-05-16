package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购申请列表VO
 */
@Data
public class PurRequestVO {

    private Long id;

    /** 申请单号 */
    private String requestNo;

    /** 申请日期 */
    private LocalDate requestDate;

    /** 期望到货日期 */
    private LocalDate expectDate;

    /** 申请人ID */
    private Long applicantId;

    /** 申请人姓名 */
    private String applicantName;

    /** 申请部门ID */
    private Long deptId;

    /** 申请部门名称 */
    private String deptName;

    /** 申请总金额 */
    private BigDecimal totalAmount;

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
