package com.erp.finance.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.PayableQueryDTO;
import com.erp.finance.domain.dto.PaymentDTO;
import com.erp.finance.domain.dto.PaymentQueryDTO;
import com.erp.finance.domain.entity.FinPayable;
import com.erp.finance.service.IPayableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 应付账款控制器
 */
@Tag(name = "应付账款")
@RestController
@RequestMapping("/api/v1/finance/payables")
public class PayableController {

    private final IPayableService payableService;

    public PayableController(@Qualifier("financePayableService") IPayableService payableService) {
        this.payableService = payableService;
    }

    @Operation(summary = "分页查询应付账款列表")
    @PreAuthorize("hasAuthority('fin:payable:list')")
    @GetMapping
    public R<PageResult<FinPayable>> list(PayableQueryDTO query) {
        return R.ok(payableService.queryPage(query));
    }

    @Operation(summary = "获取供应商待付账款")
    @GetMapping("/supplier/{supplierId}")
    public R<?> getBySupplier(@PathVariable Long supplierId) {
        return R.ok(payableService.getUnpaidBySupplier(supplierId));
    }

    @Operation(summary = "应付账龄分析")
    @PreAuthorize("hasAuthority('fin:payable:list')")
    @GetMapping("/aging")
    public R<?> getAgingAnalysis() {
        return R.ok(payableService.getAgingAnalysis());
    }

    @Operation(summary = "分页查询付款单列表")
    @PreAuthorize("hasAuthority('fin:payment:list')")
    @GetMapping("/payments")
    public R<?> listPayments(PaymentQueryDTO query) {
        return R.ok(payableService.queryPaymentPage(query));
    }

    @Operation(summary = "获取付款单详情")
    @PreAuthorize("hasAuthority('fin:payment:list')")
    @GetMapping("/payments/{id}")
    public R<?> getPaymentDetail(@PathVariable Long id) {
        return R.ok(payableService.getPaymentDetail(id));
    }

    @Operation(summary = "创建付款单")
    @PreAuthorize("hasAuthority('fin:payment:add')")
    @PostMapping("/payment")
    public R<?> createPayment(@Valid @RequestBody PaymentDTO dto) {
        Long id = payableService.createPayment(dto);
        return R.ok(id);
    }

    @Operation(summary = "审核付款单")
    @PreAuthorize("hasAuthority('fin:payment:audit')")
    @PutMapping("/payment/{id}/audit")
    public R<?> auditPayment(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        payableService.auditPayment(id, approved, auditRemark);
        return R.ok();
    }
}
