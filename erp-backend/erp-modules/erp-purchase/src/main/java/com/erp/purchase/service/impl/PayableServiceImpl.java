package com.erp.purchase.service.impl;

import com.erp.finance.domain.entity.FinPayable;
import com.erp.finance.mapper.FinPayableMapper;
import com.erp.purchase.service.IPayableService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 应付账款服务实现
 */
@Service
public class PayableServiceImpl implements IPayableService {

    private final FinPayableMapper payableMapper;

    public PayableServiceImpl(FinPayableMapper payableMapper) {
        this.payableMapper = payableMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPayable(Long supplierId, String supplierName, String billType, Long billId,
                              String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays) {
        FinPayable payable = new FinPayable();
        payable.setPayableNo(generatePayableNo());
        payable.setSupplierId(supplierId);
        payable.setSupplierName(supplierName);
        payable.setBillType(billType);
        payable.setBillId(billId);
        payable.setBillNo(billNo);
        payable.setBillDate(billDate);
        payable.setPayableAmount(amount);
        payable.setPaidAmount(BigDecimal.ZERO);
        payable.setUnpaidAmount(amount);
        payable.setStatus(0); // 未付
        
        // 计算到期日期
        if (paymentDays != null && paymentDays > 0) {
            payable.setDueDate(billDate.plusDays(paymentDays));
        }
        
        payableMapper.insert(payable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reducePayable(Long supplierId, String supplierName, String billType, Long billId,
                              String billNo, LocalDate billDate, BigDecimal amount) {
        // 退货生成负数应付（冲减）
        FinPayable payable = new FinPayable();
        payable.setPayableNo(generatePayableNo());
        payable.setSupplierId(supplierId);
        payable.setSupplierName(supplierName);
        payable.setBillType(billType);
        payable.setBillId(billId);
        payable.setBillNo(billNo);
        payable.setBillDate(billDate);
        payable.setPayableAmount(amount.negate()); // 负数金额
        payable.setPaidAmount(BigDecimal.ZERO);
        payable.setUnpaidAmount(amount.negate());
        payable.setStatus(2); // 已付（冲减单不需要付款）
        
        payableMapper.insert(payable);
    }

    /**
     * 生成应付单号
     */
    private String generatePayableNo() {
        String prefix = "YF" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 简单实现，实际应该查询数据库获取序号
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}
