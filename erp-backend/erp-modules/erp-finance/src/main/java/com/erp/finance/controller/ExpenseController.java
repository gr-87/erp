package com.erp.finance.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ExpenseDTO;
import com.erp.finance.domain.dto.ExpenseQueryDTO;
import com.erp.finance.domain.vo.ExpenseVO;
import com.erp.finance.service.IExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 费用管理控制器
 */
@Tag(name = "费用管理")
@RestController
@RequestMapping("/api/v1/finance/expenses")
public class ExpenseController {

    private final IExpenseService expenseService;

    public ExpenseController(IExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @Operation(summary = "分页查询费用单列表")
    @PreAuthorize("hasAuthority('fin:expense:list')")
    @GetMapping
    public R<PageResult<ExpenseVO>> list(ExpenseQueryDTO query) {
        return R.ok(expenseService.queryPage(query));
    }

    @Operation(summary = "获取费用单详情")
    @PreAuthorize("hasAuthority('fin:expense:list')")
    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(expenseService.getById(id));
    }

    @Operation(summary = "新增费用单")
    @PreAuthorize("hasAuthority('fin:expense:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody ExpenseDTO dto) {
        Long id = expenseService.addExpense(dto);
        return R.ok(id);
    }

    @Operation(summary = "修改费用单")
    @PreAuthorize("hasAuthority('fin:expense:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody ExpenseDTO dto) {
        expenseService.updateExpense(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除费用单")
    @PreAuthorize("hasAuthority('fin:expense:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return R.ok();
    }

    @Operation(summary = "审核费用单")
    @PreAuthorize("hasAuthority('fin:expense:audit')")
    @PutMapping("/{id}/audit")
    public R<?> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        expenseService.auditExpense(id, approved, auditRemark);
        return R.ok();
    }

    @Operation(summary = "支付费用单")
    @PreAuthorize("hasAuthority('fin:expense:pay')")
    @PutMapping("/{id}/pay")
    public R<?> pay(@PathVariable Long id) {
        expenseService.payExpense(id);
        return R.ok();
    }

    @Operation(summary = "获取所有费用类型")
    @GetMapping("/types")
    public R<?> getExpenseTypes() {
        return R.ok(expenseService.getAllExpenseTypes());
    }
}
