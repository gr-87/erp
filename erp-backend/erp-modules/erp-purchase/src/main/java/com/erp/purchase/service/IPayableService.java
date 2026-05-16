package com.erp.purchase.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应付账款服务接口
 */
public interface IPayableService {

    /**
     * 生成应付账款（采购入库）
     */
    void createPayable(Long supplierId, String supplierName, String billType, Long billId,
                       String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays);

    /**
     * 冲减应付账款（采购退货）
     */
    void reducePayable(Long supplierId, String supplierName, String billType, Long billId,
                       String billNo, LocalDate billDate, BigDecimal amount);
}
