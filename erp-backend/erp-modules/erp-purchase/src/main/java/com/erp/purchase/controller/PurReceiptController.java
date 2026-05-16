package com.erp.purchase.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.purchase.domain.dto.PurReceiptDTO;
import com.erp.purchase.domain.dto.PurReceiptQueryDTO;
import com.erp.purchase.domain.vo.PurReceiptDetailVO;
import com.erp.purchase.domain.vo.PurReceiptVO;
import com.erp.purchase.service.IPurReceiptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 采购入库控制器
 */
@Tag(name = "采购入库")
@RestController
@RequestMapping("/api/v1/purchase/receipts")
public class PurReceiptController {

    private final IPurReceiptService receiptService;

    public PurReceiptController(IPurReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @Operation(summary = "分页查询采购入库列表")
    @PreAuthorize("hasAuthority('pur:receipt:list')")
    @GetMapping
    public R<PageResult<PurReceiptVO>> list(PurReceiptQueryDTO query) {
        return R.ok(receiptService.queryPage(query));
    }

    @Operation(summary = "获取采购入库详情")
    @PreAuthorize("hasAuthority('pur:receipt:list')")
    @GetMapping("/{id}")
    public R<PurReceiptDetailVO> getById(@PathVariable Long id) {
        return R.ok(receiptService.getDetailById(id));
    }

    @Operation(summary = "新增采购入库单")
    @PreAuthorize("hasAuthority('pur:receipt:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody PurReceiptDTO dto) {
        return R.ok(receiptService.addReceipt(dto));
    }

    @Operation(summary = "确认采购入库")
    @PreAuthorize("hasAuthority('pur:receipt:confirm')")
    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        receiptService.confirmReceipt(id);
        return R.ok();
    }

    @Operation(summary = "删除采购入库单")
    @PreAuthorize("hasAuthority('pur:receipt:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        receiptService.deleteReceipt(id);
        return R.ok();
    }
}
