package com.erp.finance.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 账龄分析VO
 */
@Data
public class AgingAnalysisVO {

    /** 未到期金额 */
    private BigDecimal notDue;

    /** 1-30天金额 */
    private BigDecimal days1To30;

    /** 31-60天金额 */
    private BigDecimal days31To60;

    /** 61-90天金额 */
    private BigDecimal days61To90;

    /** 90天以上金额 */
    private BigDecimal daysOver90;

    /** 总金额 */
    private BigDecimal total;

    public AgingAnalysisVO() {
        this.notDue = BigDecimal.ZERO;
        this.days1To30 = BigDecimal.ZERO;
        this.days31To60 = BigDecimal.ZERO;
        this.days61To90 = BigDecimal.ZERO;
        this.daysOver90 = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }
}
