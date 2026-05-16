package com.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ReceiptDTO;
import com.erp.finance.domain.dto.ReceiptQueryDTO;
import com.erp.finance.domain.dto.ReceivableQueryDTO;
import com.erp.finance.domain.entity.FinReceivable;
import com.erp.finance.domain.entity.FinReceipt;
import com.erp.finance.domain.entity.FinReceiptItem;
import com.erp.finance.domain.vo.AgingAnalysisVO;
import com.erp.finance.domain.vo.ReceiptDetailVO;
import com.erp.finance.domain.vo.ReceiptVO;
import com.erp.finance.mapper.FinReceivableMapper;
import com.erp.finance.mapper.FinReceiptItemMapper;
import com.erp.finance.mapper.FinReceiptMapper;
import com.erp.finance.service.IReceivableService;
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
 * 应收账款服务实现（财务模块）
 */
@Service("financeReceivableService")
public class ReceivableServiceImpl implements IReceivableService {

    private final FinReceivableMapper receivableMapper;
    private final FinReceiptMapper receiptMapper;
    private final FinReceiptItemMapper receiptItemMapper;

    public ReceivableServiceImpl(FinReceivableMapper receivableMapper,
                                 FinReceiptMapper receiptMapper,
                                 FinReceiptItemMapper receiptItemMapper) {
        this.receivableMapper = receivableMapper;
        this.receiptMapper = receiptMapper;
        this.receiptItemMapper = receiptItemMapper;
    }

    @Override
    public PageResult<FinReceivable> queryPage(ReceivableQueryDTO query) {
        Page<FinReceivable> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCustomerId() != null, FinReceivable::getCustomerId, query.getCustomerId())
               .eq(query.getStatus() != null, FinReceivable::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, FinReceivable::getBillDate, query.getStartDate())
               .le(query.getEndDate() != null, FinReceivable::getBillDate, query.getEndDate());
        
        // 逾期筛选
        if (Boolean.TRUE.equals(query.getOverdue())) {
            wrapper.lt(FinReceivable::getDueDate, LocalDate.now())
                   .ne(FinReceivable::getStatus, 2); // 排除已收清
        }
        
        wrapper.orderByDesc(FinReceivable::getCreateTime);
        
        Page<FinReceivable> result = receivableMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<FinReceivable> getUnreceivedByCustomer(Long customerId) {
        LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinReceivable::getCustomerId, customerId)
               .ne(FinReceivable::getStatus, 2) // 排除已收清
               .gt(FinReceivable::getUnreceiveAmount, BigDecimal.ZERO)
               .orderByAsc(FinReceivable::getDueDate);
        return receivableMapper.selectList(wrapper);
    }

    @Override
    public List<FinReceivable> getByCustomerName(String customerName) {
        LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(FinReceivable::getCustomerName, customerName)
               .ne(FinReceivable::getStatus, 2)
               .orderByDesc(FinReceivable::getCreateTime);
        return receivableMapper.selectList(wrapper);
    }

    @Override
    public AgingAnalysisVO getAgingAnalysis() {
        AgingAnalysisVO vo = new AgingAnalysisVO();
        LocalDate today = LocalDate.now();
        
        // 查询所有未收清的应收账款
        LambdaQueryWrapper<FinReceivable> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(FinReceivable::getStatus, 2);
        List<FinReceivable> receivables = receivableMapper.selectList(wrapper);
        
        for (FinReceivable receivable : receivables) {
            BigDecimal unreceived = receivable.getUnreceiveAmount();
            LocalDate dueDate = receivable.getDueDate();
            
            if (dueDate == null || !dueDate.isBefore(today)) {
                // 未到期
                vo.setNotDue(vo.getNotDue().add(unreceived));
            } else {
                long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
                if (overdueDays <= 30) {
                    vo.setDays1To30(vo.getDays1To30().add(unreceived));
                } else if (overdueDays <= 60) {
                    vo.setDays31To60(vo.getDays31To60().add(unreceived));
                } else if (overdueDays <= 90) {
                    vo.setDays61To90(vo.getDays61To90().add(unreceived));
                } else {
                    vo.setDaysOver90(vo.getDaysOver90().add(unreceived));
                }
            }
        }
        
        vo.setTotal(vo.getNotDue().add(vo.getDays1To30()).add(vo.getDays31To60())
                .add(vo.getDays61To90()).add(vo.getDaysOver90()));
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReceipt(ReceiptDTO dto) {
        // 创建收款单
        FinReceipt receipt = new FinReceipt();
        receipt.setReceiptNo(generateReceiptNo());
        receipt.setCustomerId(dto.getCustomerId());
        receipt.setReceiptDate(dto.getReceiptDate());
        receipt.setTotalAmount(dto.getTotalAmount());
        receipt.setReceiptMethod(dto.getReceiptMethod() != null ? dto.getReceiptMethod() : 1);
        receipt.setBankAccount(dto.getBankAccount());
        receipt.setVoucherUrl(dto.getVoucherUrl());
        receipt.setStatus(0); // 待审核
        receipt.setOperatorId(SecurityUtils.getUserId());
        receipt.setOperatorName(SecurityUtils.getUsername());
        receipt.setRemark(dto.getRemark());
        
        // 获取客户名称
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            FinReceivable firstReceivable = receivableMapper.selectById(dto.getItems().get(0).getReceivableId());
            if (firstReceivable != null) {
                receipt.setCustomerName(firstReceivable.getCustomerName());
            }
        }
        
        receiptMapper.insert(receipt);
        
        // 创建收款明细
        for (ReceiptDTO.ReceiptItemDTO itemDTO : dto.getItems()) {
            FinReceivable receivable = receivableMapper.selectById(itemDTO.getReceivableId());
            if (receivable == null) {
                throw new BusinessException("应收单不存在");
            }
            if (itemDTO.getThisReceiptAmount().compareTo(receivable.getUnreceiveAmount()) > 0) {
                throw new BusinessException("收款金额不能超过未收金额");
            }
            
            FinReceiptItem item = new FinReceiptItem();
            item.setReceiptId(receipt.getId());
            item.setReceivableId(itemDTO.getReceivableId());
            item.setReceivableNo(receivable.getReceivableNo());
            item.setReceivableAmount(receivable.getReceivableAmount());
            item.setUnreceivedAmount(receivable.getUnreceiveAmount());
            item.setThisReceiptAmount(itemDTO.getThisReceiptAmount());
            item.setRemark(itemDTO.getRemark());
            
            receiptItemMapper.insert(item);
        }
        
        return receipt.getId();
    }

    @Override
    public PageResult<ReceiptVO> queryReceiptPage(ReceiptQueryDTO query) {
        Page<FinReceipt> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<FinReceipt> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getReceiptNo() != null, FinReceipt::getReceiptNo, query.getReceiptNo())
               .eq(query.getCustomerId() != null, FinReceipt::getCustomerId, query.getCustomerId())
               .eq(query.getStatus() != null, FinReceipt::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, FinReceipt::getReceiptDate, query.getStartDate())
               .le(query.getEndDate() != null, FinReceipt::getReceiptDate, query.getEndDate())
               .orderByDesc(FinReceipt::getCreateTime);
        
        Page<FinReceipt> result = receiptMapper.selectPage(page, wrapper);
        
        List<ReceiptVO> voList = result.getRecords().stream()
                .map(r -> BeanUtil.copyProperties(r, ReceiptVO.class))
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public ReceiptDetailVO getReceiptDetail(Long id) {
        FinReceipt receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw new BusinessException("收款单不存在");
        }
        
        ReceiptDetailVO vo = BeanUtil.copyProperties(receipt, ReceiptDetailVO.class);
        
        // 查询明细
        LambdaQueryWrapper<FinReceiptItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinReceiptItem::getReceiptId, id);
        List<FinReceiptItem> items = receiptItemMapper.selectList(wrapper);
        
        List<ReceiptDetailVO.ReceiptItemVO> itemVOs = items.stream()
                .map(item -> BeanUtil.copyProperties(item, ReceiptDetailVO.ReceiptItemVO.class))
                .collect(Collectors.toList());
        vo.setItems(itemVOs);
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReceipt(Long id, Boolean approved, String auditRemark) {
        FinReceipt receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw new BusinessException("收款单不存在");
        }
        if (receipt.getStatus() != 0) {
            throw new BusinessException("只能审核待审核的收款单");
        }
        
        receipt.setAuditUserId(SecurityUtils.getUserId());
        receipt.setAuditUserName(SecurityUtils.getUsername());
        receipt.setAuditTime(LocalDateTime.now());
        receipt.setAuditRemark(auditRemark);
        
        if (Boolean.TRUE.equals(approved)) {
            receipt.setStatus(1); // 已审核
            
            // 更新应收账款
            LambdaQueryWrapper<FinReceiptItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FinReceiptItem::getReceiptId, id);
            List<FinReceiptItem> items = receiptItemMapper.selectList(wrapper);
            
            for (FinReceiptItem item : items) {
                FinReceivable receivable = receivableMapper.selectById(item.getReceivableId());
                if (receivable != null) {
                    BigDecimal newReceivedAmount = receivable.getReceivedAmount().add(item.getThisReceiptAmount());
                    BigDecimal newUnreceiveAmount = receivable.getReceivableAmount().subtract(newReceivedAmount);
                    
                    receivable.setReceivedAmount(newReceivedAmount);
                    receivable.setUnreceiveAmount(newUnreceiveAmount);
                    
                    // 更新状态
                    if (newUnreceiveAmount.compareTo(BigDecimal.ZERO) <= 0) {
                        receivable.setStatus(2); // 已收清
                    } else {
                        receivable.setStatus(1); // 部分收
                    }
                    
                    receivableMapper.updateById(receivable);
                }
            }
        } else {
            receipt.setStatus(2); // 已驳回
        }
        
        receiptMapper.updateById(receipt);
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

    /**
     * 生成收款单号
     */
    private String generateReceiptNo() {
        String prefix = "SK" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}
