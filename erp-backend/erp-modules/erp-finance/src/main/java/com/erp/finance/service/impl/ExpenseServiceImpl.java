package com.erp.finance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ExpenseDTO;
import com.erp.finance.domain.dto.ExpenseQueryDTO;
import com.erp.finance.domain.entity.FinExpense;
import com.erp.finance.domain.entity.FinExpenseType;
import com.erp.finance.domain.vo.ExpenseVO;
import com.erp.finance.mapper.FinExpenseMapper;
import com.erp.finance.mapper.FinExpenseTypeMapper;
import com.erp.finance.service.IExpenseService;
import com.erp.framework.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 费用服务实现
 */
@Service
public class ExpenseServiceImpl implements IExpenseService {

    private final FinExpenseMapper expenseMapper;
    private final FinExpenseTypeMapper expenseTypeMapper;

    public ExpenseServiceImpl(FinExpenseMapper expenseMapper,
                              FinExpenseTypeMapper expenseTypeMapper) {
        this.expenseMapper = expenseMapper;
        this.expenseTypeMapper = expenseTypeMapper;
    }

    @Override
    public PageResult<ExpenseVO> queryPage(ExpenseQueryDTO query) {
        Page<FinExpense> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<FinExpense> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getExpenseNo() != null, FinExpense::getExpenseNo, query.getExpenseNo())
               .eq(query.getExpenseTypeId() != null, FinExpense::getExpenseTypeId, query.getExpenseTypeId())
               .eq(query.getDeptId() != null, FinExpense::getDeptId, query.getDeptId())
               .eq(query.getStatus() != null, FinExpense::getStatus, query.getStatus())
               .ge(query.getStartDate() != null, FinExpense::getExpenseDate, query.getStartDate())
               .le(query.getEndDate() != null, FinExpense::getExpenseDate, query.getEndDate())
               .orderByDesc(FinExpense::getCreateTime);
        
        Page<FinExpense> result = expenseMapper.selectPage(page, wrapper);
        
        List<ExpenseVO> voList = result.getRecords().stream()
                .map(e -> BeanUtil.copyProperties(e, ExpenseVO.class))
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public FinExpense getById(Long id) {
        return expenseMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addExpense(ExpenseDTO dto) {
        FinExpense expense = new FinExpense();
        BeanUtil.copyProperties(dto, expense);
        
        expense.setExpenseNo(generateExpenseNo());
        expense.setStatus(0); // 待审核
        expense.setApplicantId(SecurityUtils.getUserId());
        expense.setApplicantName(SecurityUtils.getUsername());
        
        // 获取费用类型名称
        FinExpenseType expenseType = expenseTypeMapper.selectById(dto.getExpenseTypeId());
        if (expenseType != null) {
            expense.setExpenseTypeName(expenseType.getTypeName());
        }
        
        expenseMapper.insert(expense);
        return expense.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpense(Long id, ExpenseDTO dto) {
        FinExpense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException("费用单不存在");
        }
        if (expense.getStatus() != 0) {
            throw new BusinessException("只能修改待审核的费用单");
        }
        
        BeanUtil.copyProperties(dto, expense);
        
        // 获取费用类型名称
        FinExpenseType expenseType = expenseTypeMapper.selectById(dto.getExpenseTypeId());
        if (expenseType != null) {
            expense.setExpenseTypeName(expenseType.getTypeName());
        }
        
        expenseMapper.updateById(expense);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        FinExpense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException("费用单不存在");
        }
        if (expense.getStatus() != 0 && expense.getStatus() != 2) {
            throw new BusinessException("只能删除待审核或已驳回的费用单");
        }
        
        expenseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditExpense(Long id, Boolean approved, String auditRemark) {
        FinExpense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException("费用单不存在");
        }
        if (expense.getStatus() != 0) {
            throw new BusinessException("只能审核待审核的费用单");
        }
        
        expense.setAuditUserId(SecurityUtils.getUserId());
        expense.setAuditUserName(SecurityUtils.getUsername());
        expense.setAuditTime(LocalDateTime.now());
        expense.setAuditRemark(auditRemark);
        
        if (Boolean.TRUE.equals(approved)) {
            expense.setStatus(1); // 已审核
        } else {
            expense.setStatus(2); // 已驳回
        }
        
        expenseMapper.updateById(expense);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payExpense(Long id) {
        FinExpense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException("费用单不存在");
        }
        if (expense.getStatus() != 1) {
            throw new BusinessException("只能支付已审核的费用单");
        }
        
        expense.setStatus(3); // 已支付
        expense.setPayTime(LocalDateTime.now());
        
        expenseMapper.updateById(expense);
    }

    @Override
    public List<FinExpenseType> getAllExpenseTypes() {
        LambdaQueryWrapper<FinExpenseType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinExpenseType::getStatus, 1)
               .orderByAsc(FinExpenseType::getSort);
        return expenseTypeMapper.selectList(wrapper);
    }

    /**
     * 生成费用单号
     */
    private String generateExpenseNo() {
        String prefix = "FY" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return prefix + String.format("%04d", System.currentTimeMillis() % 10000);
    }
}
