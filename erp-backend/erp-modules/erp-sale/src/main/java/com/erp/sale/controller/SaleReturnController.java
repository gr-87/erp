package com.erp.sale.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.sale.domain.dto.SaleReturnDTO;
import com.erp.sale.domain.dto.SaleReturnQueryDTO;
import com.erp.sale.domain.vo.SaleReturnDetailVO;
import com.erp.sale.service.ISaleReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 销售退货控制器
 */
@Tag(name = "销售退货")
@RestController
@RequestMapping("/api/v1/sale/returns")
public class SaleReturnController {

    private final ISaleReturnService returnService;

    public SaleReturnController(ISaleReturnService returnService) {
        this.returnService = returnService;
    }

    @Operation(summary = "分页查询退货单列表")
    @PreAuthorize("hasAuthority('sale:return:list')")
    @GetMapping
    public R<PageResult<?>> list(SaleReturnQueryDTO query) {
        return R.ok(returnService.queryPage(query));
    }

    @Operation(summary = "获取退货单详情")
    @PreAuthorize("hasAuthority('sale:return:list')")
    @GetMapping("/{id}")
    public R<SaleReturnDetailVO> getById(@PathVariable Long id) {
        return R.ok(returnService.getDetailById(id));
    }

    @Operation(summary = "新增退货单")
    @PreAuthorize("hasAuthority('sale:return:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody SaleReturnDTO dto) {
        returnService.addReturn(dto);
        return R.ok();
    }

    @Operation(summary = "确认退货")
    @PreAuthorize("hasAuthority('sale:return:confirm')")
    @PutMapping("/{id}/confirm")
    public R<?> confirm(@PathVariable Long id) {
        returnService.confirmReturn(id);
        return R.ok();
    }

    @Operation(summary = "删除退货单")
    @PreAuthorize("hasAuthority('sale:return:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        returnService.deleteReturn(id);
        return R.ok();
    }
}
