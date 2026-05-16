package com.erp.sale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.finance.domain.entity.FinReceivable;
import com.erp.finance.mapper.FinReceivableMapper;
import com.erp.sale.service.IReceivableService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 应收账款服务实现
 */
@Service
public class ReceivableServiceImpl implements IReceivableService {

    private final FinReceivableMapper receivableMapper;

    public ReceivableServiceImpl(FinReceivableMapper receivableMapper) {
        this.receivableMapper = receivableMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReceivable(Long customerId, String customerName, String billType, Long billId,
                                 String billNo, LocalDate billDate, BigDecimal amount, Integer paymentDays) {
        FinReceivable receivable = new FinReceivable();
        receivable.setReceivableNo(generateReceivableNo());
        receivable.setCustomerId(customerId);
        receivable.setCustomerName(customerName);
        receivable.setBillType(billType);
        receivable.setBillId(billId);
        receivable.setBillNo(billNo);
        receivable.setBillDate(billDate);
        receivable.setReceivableAmount(amount);
        receivable.setReceivedAmount(BigDecimal.ZERO);
        receivable.setUnreceiveAmount(amount);
        receivable.setStatus(0); // 未收
        
        // 计算到期日期
        if (paymentDays != null && paymentDays > 0) {
            receivable.setDueDate(billDate.plusDays(paymentDays));
        }
        
        receivableMapper.insert(receivable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reduceReceivable(Long customerId, String customerName, String billType, Long billId,
                                 String billNo, LocalDate billDate, BigDecimal amount) {
        // 退货生成负数应收（冲减）
        FinReceivable receivable = new FinReceivable();
        receivable.setReceivableNo(generateReceivableNo());
        receivable.setCustomerId(customerId);
        receivable.setCustomerName(customerName);
        receivable.setBillType(billType);
        receivable.setBillId(billId);
        receivable.setBillNo(billNo);
        receivable.setBillDate(billDate);
        receivable.setReceivableAmount(amount.negate()); // 负数金额
        receivable.setReceivedAmount(BigDecimal.ZERO);
        receivable.setUnreceiveAmount(amount.negate());
        receivable.setStatus(2); // 已收（冲减单不需要收款）
        
        receivableMapper.insert(receivable);
    }

    @Override
    public BigDecimal getCustomerUnreceiveAmount(Long customerId) {
        LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinReceivable::getCustomerId, customerId)
               .ne(FinReceivable::getStatus, 2); // 排除已收清的
        
        List<FinReceivable> list = receivableMapper.selectList(wrapper);
        return list.stream()
                .map(FinReceivable::getUnreceiveAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 生成应收单号
     */
    private String generateReceivableNo() {
        String prefix = "YS" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}
