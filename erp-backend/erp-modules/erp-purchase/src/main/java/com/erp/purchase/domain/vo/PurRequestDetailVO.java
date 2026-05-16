package com.erp.purchase.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购申请详情VO
 */
@Data
public class PurRequestDetailVO {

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

    /** 审核人ID */
    private Long auditUserId;

    /** 审核人姓名 */
    private String auditUserName;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 审核备注 */
    private String auditRemark;

    /** 申请备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 申请明细 */
    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private Long unitId;
        private String unitName;
        private BigDecimal requestQty;
        private BigDecimal referencePrice;
        private BigDecimal amount;
        private String remark;
    }
}
