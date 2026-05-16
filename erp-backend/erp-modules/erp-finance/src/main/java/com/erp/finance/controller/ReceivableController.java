package com.erp.finance.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.finance.domain.dto.ReceiptDTO;
import com.erp.finance.domain.dto.ReceiptQueryDTO;
import com.erp.finance.domain.dto.ReceivableQueryDTO;
import com.erp.finance.domain.entity.FinReceivable;
import com.erp.finance.service.IReceivableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 应收账款控制器
 */
@Tag(name = "应收账款")
@RestController
@RequestMapping("/api/v1/finance/receivables")
public class ReceivableController {

    private final IReceivableService receivableService;

    public ReceivableController(@Qualifier("financeReceivableService") IReceivableService receivableService) {
        this.receivableService = receivableService;
    }

    @Operation(summary = "分页查询应收账款列表")
    @PreAuthorize("hasAuthority('fin:receivable:list')")
    @GetMapping
    public R<PageResult<FinReceivable>> list(ReceivableQueryDTO query) {
        return R.ok(receivableService.queryPage(query));
    }

    @Operation(summary = "获取客户待收账款")
    @GetMapping("/customer/{customerId}")
    public R<?> getByCustomer(@PathVariable Long customerId) {
        return R.ok(receivableService.getUnreceivedByCustomer(customerId));
    }

    @Operation(summary = "应收账龄分析")
    @PreAuthorize("hasAuthority('fin:receivable:list')")
    @GetMapping("/aging")
    public R<?> getAgingAnalysis() {
        return R.ok(receivableService.getAgingAnalysis());
    }

    @Operation(summary = "分页查询收款单列表")
    @PreAuthorize("hasAuthority('fin:receipt:list')")
    @GetMapping("/receipts")
    public R<?> listReceipts(ReceiptQueryDTO query) {
        return R.ok(receivableService.queryReceiptPage(query));
    }

    @Operation(summary = "获取收款单详情")
    @PreAuthorize("hasAuthority('fin:receipt:list')")
    @GetMapping("/receipts/{id}")
    public R<?> getReceiptDetail(@PathVariable Long id) {
        return R.ok(receivableService.getReceiptDetail(id));
    }

    @Operation(summary = "创建收款单")
    @PreAuthorize("hasAuthority('fin:receipt:add')")
    @PostMapping("/receipt")
    public R<?> createReceipt(@Valid @RequestBody ReceiptDTO dto) {
        Long id = receivableService.createReceipt(dto);
        return R.ok(id);
    }

    @Operation(summary = "审核收款单")
    @PreAuthorize("hasAuthority('fin:receipt:audit')")
    @PutMapping("/receipt/{id}/audit")
    public R<?> auditReceipt(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String auditRemark = (String) params.get("auditRemark");
        receivableService.auditReceipt(id, approved, auditRemark);
        return R.ok();
    }
}
