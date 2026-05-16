package com.erp.sale.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售报价详情VO
 */
@Data
public class SaleQuotationDetailVO {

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

    /** 状态 */
    private Integer status;

    /** 状态名称 */
    private String statusName;

    /** 销售员ID */
    private Long salesmanId;

    /** 销售员姓名 */
    private String salesmanName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 明细列表 */
    private List<ItemVO> items;

    @Data
    public static class ItemVO {
        private Long id;
        private Long goodsId;
        private String goodsCode;
        private String goodsName;
        private String spec;
        private String unitName;
        private BigDecimal qty;
        private BigDecimal price;
        private BigDecimal amount;
        private String remark;
    }
}
