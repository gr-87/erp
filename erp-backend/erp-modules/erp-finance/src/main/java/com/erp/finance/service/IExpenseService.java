package com.erp.finance.service;

import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ExpenseDTO;
import com.erp.finance.domain.dto.ExpenseQueryDTO;
import com.erp.finance.domain.entity.FinExpense;
import com.erp.finance.domain.entity.FinExpenseType;
import com.erp.finance.domain.vo.ExpenseVO;

import java.util.List;

/**
 * 费用服务接口
 */
public interface IExpenseService {

    /**
     * 分页查询费用单
     */
    PageResult<ExpenseVO> queryPage(ExpenseQueryDTO query);

    /**
     * 获取费用单详情
     */
    FinExpense getById(Long id);

    /**
     * 新增费用单
     */
    Long addExpense(ExpenseDTO dto);

    /**
     * 修改费用单
     */
    void updateExpense(Long id, ExpenseDTO dto);

    /**
     * 删除费用单
     */
    void deleteExpense(Long id);

    /**
     * 审核费用单
     */
    void auditExpense(Long id, Boolean approved, String auditRemark);

    /**
     * 支付费用单
     */
    void payExpense(Long id);

    /**
     * 获取所有费用类型
     */
    List<FinExpenseType> getAllExpenseTypes();
}
