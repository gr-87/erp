package com.erp.sale.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleQuotationDTO;
import com.erp.sale.domain.dto.SaleQuotationQueryDTO;
import com.erp.sale.domain.vo.SaleQuotationDetailVO;
import com.erp.sale.service.ISaleQuotationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 销售报价控制器
 */
@Tag(name = "销售报价")
@RestController
@RequestMapping("/api/v1/sale/quotations")
public class SaleQuotationController {

    private final ISaleQuotationService quotationService;

    public SaleQuotationController(ISaleQuotationService quotationService) {
        this.quotationService = quotationService;
    }

    @Operation(summary = "分页查询销售报价列表")
    @PreAuthorize("hasAuthority('sale:quotation:list')")
    @GetMapping
    public R<PageResult<?>> list(SaleQuotationQueryDTO query) {
        return R.ok(quotationService.queryPage(query));
    }

    @Operation(summary = "获取销售报价详情")
    @PreAuthorize("hasAuthority('sale:quotation:list')")
    @GetMapping("/{id}")
    public R<SaleQuotationDetailVO> getById(@PathVariable Long id) {
        return R.ok(quotationService.getDetailById(id));
    }

    @Operation(summary = "新增销售报价")
    @PreAuthorize("hasAuthority('sale:quotation:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody SaleQuotationDTO dto) {
        quotationService.addQuotation(dto);
        return R.ok();
    }

    @Operation(summary = "修改销售报价")
    @PreAuthorize("hasAuthority('sale:quotation:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody SaleQuotationDTO dto) {
        quotationService.updateQuotation(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除销售报价")
    @PreAuthorize("hasAuthority('sale:quotation:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        quotationService.deleteQuotation(id);
        return R.ok();
    }

    @Operation(summary = "发送销售报价")
    @PreAuthorize("hasAuthority('sale:quotation:edit')")
    @PutMapping("/{id}/send")
    public R<?> send(@PathVariable Long id) {
        quotationService.sendQuotation(id);
        return R.ok();
    }

    @Operation(summary = "确认销售报价")
    @PreAuthorize("hasAuthority('sale:quotation:edit')")
    @PutMapping("/{id}/confirm")
    public R<?> confirm(@PathVariable Long id) {
        quotationService.confirmQuotation(id);
        return R.ok();
    }

    @Operation(summary = "报价转订单")
    @PreAuthorize("hasAuthority('sale:order:add')")
    @PostMapping("/{id}/to-order")
    public R<Long> toOrder(@PathVariable Long id) {
        return R.ok(quotationService.toOrder(id));
    }
}
