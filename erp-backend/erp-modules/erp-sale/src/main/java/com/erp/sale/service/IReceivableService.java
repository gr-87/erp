package com.erp.sale.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应收账款服务接口
 */
public interface IReceivableService {

    /**
     * 创建应收账款
     */
    void createReceivable(Long customerId, String customerName, String billType, Long billId,
                          String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays);

    /**
     * 冲减应收账款（退货）
     */
    void reduceReceivable(Long customerId, String customerName, String billType, Long billId,
                          String billNo, LocalDate billDate, BigDecimal amount);

    /**
     * 获取客户未收款总额
     */
    BigDecimal getCustomerUnreceiveAmount(Long customerId);
}
