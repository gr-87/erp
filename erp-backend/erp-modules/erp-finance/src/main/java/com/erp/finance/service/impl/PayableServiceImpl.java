package com.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.PayableQueryDTO;
import com.erp.finance.domain.dto.PaymentDTO;
import com.erp.finance.domain.dto.PaymentQueryDTO;
import com.erp.finance.domain.entity.FinPayable;
import com.erp.finance.domain.entity.FinPayment;
import com.erp.finance.domain.entity.FinPaymentItem;
import com.erp.finance.domain.vo.AgingAnalysisVO;
import com.erp.finance.domain.vo.PaymentDetailVO;
import com.erp.finance.domain.vo.PaymentVO;
import com.erp.finance.mapper.FinPayableMapper;
import com.erp.finance.mapper.FinPaymentItemMapper;
import com.erp.finance.mapper.FinPaymentMapper;
import com.erp.finance.service.IPayableService;
import com.erp.framework.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应付账款服务实现（财务模块）
 */
@Service("financePayableService")
public class PayableServiceImpl implements IPayableService {

    private final FinPayableMapper payableMapper;
    private final FinPaymentMapper paymentMapper;
    private final FinPaymentItemMapper paymentItemMapper;

    public PayableServiceImpl(FinPayableMapper payableMapper,
                              FinPaymentMapper paymentMapper,
                              FinPaymentItemMapper paymentItemMapper) {
        this.payableMapper = payableMapper;
        this.paymentMapper = paymentMapper;
        this.paymentItemMapper = paymentItemMapper;
    }

    @Override
    public PageResult<FinPayable> queryPage(PayableQueryDTO query) {
        Page<FinPayable> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<FinPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getSupplierId() != null, FinPayable::getSupplierId, query.getSupplierId())
               .eq(query.getStatus() != null, FinPayable::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, FinPayable::getBillDate, query.getStartDate())
               .le(query.getEndDate() != null, FinPayable::getBillDate, query.getEndDate());
        
        // 逾期筛选
        if (Boolean.TRUE.equals(query.getOverdue())) {
            wrapper.lt(FinPayable::getDueDate, LocalDate.now())
                   .ne(FinPayable::getStatus, 2); // 排除已付清
        }
        
        wrapper.orderByDesc(FinPayable::getCreateTime);
        
        Page<FinPayable> result = payableMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<FinPayable> getUnpaidBySupplier(Long supplierId) {
        LambdaQueryWrapper<FinPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinPayable::getSupplierId, supplierId)
               .ne(FinPayable::getStatus, 2) // 排除已付清
               .gt(FinPayable::getUnpaidAmount, BigDecimal.ZERO)
               .orderByAsc(FinPayable::getDueDate);
        return payableMapper.selectList(wrapper);
    }

    @Override
    public List<FinPayable> getBySupplierName(String supplierName) {
        LambdaQueryWrapper<FinPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(FinPayable::getSupplierName, supplierName)
               .ne(FinPayable::getStatus, 2)
               .orderByDesc(FinPayable::getCreateTime);
        return payableMapper.selectList(wrapper);
    }

    @Override
    public AgingAnalysisVO getAgingAnalysis() {
        AgingAnalysisVO vo = new AgingAnalysisVO();
        LocalDate today = LocalDate.now();
        
        // 查询所有未付清的应付账款
        LambdaQueryWrapper<FinPayable> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(FinPayable::getStatus, 2);
        List<FinPayable> payables = payableMapper.selectList(wrapper);
        
        for (FinPayable payable : payables) {
            BigDecimal unpaid = payable.getUnpaidAmount();
            LocalDate dueDate = payable.getDueDate();
            
            if (dueDate == null || !dueDate.isBefore(today)) {
                // 未到期
                vo.setNotDue(vo.getNotDue().add(unpaid));
            } else {
                long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
                if (overdueDays <= 30) {
                    vo.setDays1To30(vo.getDays1To30().add(unpaid));
                } else if (overdueDays <= 60) {
                    vo.setDays31To60(vo.getDays31To60().add(unpaid));
                } else if (overdueDays <= 90) {
                    vo.setDays61To90(vo.getDays61To90().add(unpaid));
                } else {
                    vo.setDaysOver90(vo.getDaysOver90().add(unpaid));
                }
            }
        }
        
        vo.setTotal(vo.getNotDue().add(vo.getDays1To30()).add(vo.getDays31To60())
                .add(vo.getDays61To90()).add(vo.getDaysOver90()));
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPayment(PaymentDTO dto) {
        // 创建付款单
        FinPayment payment = new FinPayment();
        payment.setPaymentNo(generatePaymentNo());
        payment.setSupplierId(dto.getSupplierId());
        payment.setPaymentDate(dto.getPaymentDate());
        payment.setTotalAmount(dto.getTotalAmount());
        payment.setPaymentMethod(dto.getPaymentMethod() != null ? dto.getPaymentMethod() : 1);
        payment.setBankAccount(dto.getBankAccount());
        payment.setVoucherUrl(dto.getVoucherUrl());
        payment.setStatus(0); // 待审核
        payment.setOperatorId(SecurityUtils.getUserId());
        payment.setOperatorName(SecurityUtils.getUsername());
        payment.setRemark(dto.getRemark());
        
        // 获取供应商名称
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            FinPayable firstPayable = payableMapper.selectById(dto.getItems().get(0).getPayableId());
            if (firstPayable != null) {
                payment.setSupplierName(firstPayable.getSupplierName());
            }
        }
        
        paymentMapper.insert(payment);
        
        // 创建付款明细
        for (PaymentDTO.PaymentItemDTO itemDTO : dto.getItems()) {
            FinPayable payable = payableMapper.selectById(itemDTO.getPayableId());
            if (payable == null) {
                throw new BusinessException("应付单不存在");
            }
            if (itemDTO.getThisPayAmount().compareTo(payable.getUnpaidAmount()) > 0) {
                throw new BusinessException("付款金额不能超过未付金额");
            }
            
            FinPaymentItem item = new FinPaymentItem();
            item.setPaymentId(payment.getId());
            item.setPayableId(itemDTO.getPayableId());
            item.setPayableNo(payable.getPayableNo());
            item.setPayableAmount(payable.getPayableAmount());
            item.setUnpaidAmount(payable.getUnpaidAmount());
            item.setThisPayAmount(itemDTO.getThisPayAmount());
            item.setRemark(itemDTO.getRemark());
            
            paymentItemMapper.insert(item);
        }
        
        return payment.getId();
    }

    @Override
    public PageResult<PaymentVO> queryPaymentPage(PaymentQueryDTO query) {
        Page<FinPayment> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<FinPayment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getPaymentNo() != null, FinPayment::getPaymentNo, query.getPaymentNo())
               .eq(query.getSupplierId() != null, FinPayment::getSupplierId, query.getSupplierId())
               .eq(query.getStatus() != null, FinPayment::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, FinPayment::getPaymentDate, query.getStartDate())
               .le(query.getEndDate() != null, FinPayment::getPaymentDate, query.getEndDate())
               .orderByDesc(FinPayment::getCreateTime);
        
        Page<FinPayment> result = paymentMapper.selectPage(page, wrapper);
        
        List<PaymentVO> voList = result.getRecords().stream()
                .map(p -> BeanUtil.copyProperties(p, PaymentVO.class))
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PaymentDetailVO getPaymentDetail(Long id) {
        FinPayment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }
        
        PaymentDetailVO vo = BeanUtil.copyProperties(payment, PaymentDetailVO.class);
        
        // 查询明细
        LambdaQueryWrapper<FinPaymentItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinPaymentItem::getPaymentId, id);
        List<FinPaymentItem> items = paymentItemMapper.selectList(wrapper);
        
        List<PaymentDetailVO.PaymentItemVO> itemVOs = items.stream()
                .map(item -> BeanUtil.copyProperties(item, PaymentDetailVO.PaymentItemVO.class))
                .collect(Collectors.toList());
        vo.setItems(itemVOs);
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPayment(Long id, Boolean approved, String auditRemark) {
        FinPayment payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw new BusinessException("付款单不存在");
        }
        if (payment.getStatus() != 0) {
            throw new BusinessException("只能审核待审核的付款单");
        }
        
        payment.setAuditUserId(SecurityUtils.getUserId());
        payment.setAuditUserName(SecurityUtils.getUsername());
        payment.setAuditTime(LocalDateTime.now());
        payment.setAuditRemark(auditRemark);
        
        if (Boolean.TRUE.equals(approved)) {
            payment.setStatus(1); // 已审核
            
            // 更新应付账款
            LambdaQueryWrapper<FinPaymentItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FinPaymentItem::getPaymentId, id);
            List<FinPaymentItem> items = paymentItemMapper.selectList(wrapper);
            
            for (FinPaymentItem item : items) {
                FinPayable payable = payableMapper.selectById(item.getPayableId());
                if (payable != null) {
                    BigDecimal newPaidAmount = payable.getPaidAmount().add(item.getThisPayAmount());
                    BigDecimal newUnpaidAmount = payable.getPayableAmount().subtract(newPaidAmount);
                    
                    payable.setPaidAmount(newPaidAmount);
                    payable.setUnpaidAmount(newUnpaidAmount);
                    
                    // 更新状态
                    if (newUnpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
                        payable.setStatus(2); // 已付清
                    } else {
                        payable.setStatus(1); // 部分付
                    }
                    
                    payableMapper.updateById(payable);
                }
            }
        } else {
            payment.setStatus(2); // 已驳回
        }
        
        paymentMapper.updateById(payment);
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
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }

    /**
     * 生成付款单号
     */
    private String generatePaymentNo() {
        String prefix = "FK" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}
