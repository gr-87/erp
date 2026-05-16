package com.erp.pos.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.pos.domain.dto.PosSaleDTO;
import com.erp.pos.domain.dto.PosSaleQueryDTO;
import com.erp.pos.domain.vo.PosSaleDetailVO;
import com.erp.pos.domain.vo.PosSaleVO;
import com.erp.pos.service.IPosSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收银台控制器
 */
@Tag(name = "收银台")
@RestController
@RequestMapping("/api/v1/pos")
public class PosController {

    private final IPosSaleService posSaleService;

    public PosController(IPosSaleService posSaleService) {
        this.posSaleService = posSaleService;
    }

    @Operation(summary = "分页查询零售单列表")
    @PreAuthorize("hasAuthority('pos:sale:list')")
    @GetMapping("/sales")
    public R<PageResult<PosSaleVO>> list(PosSaleQueryDTO query) {
        return R.ok(posSaleService.queryPage(query));
    }

    @Operation(summary = "获取零售单详情")
    @PreAuthorize("hasAuthority('pos:sale:list')")
    @GetMapping("/sales/{id}")
    public R<PosSaleDetailVO> getById(@PathVariable Long id) {
        return R.ok(posSaleService.getDetailById(id));
    }

    @Operation(summary = "创建零售单(结算)")
    @PreAuthorize("hasAuthority('pos:sale:add')")
    @PostMapping("/sales")
    public R<Long> createSale(@Valid @RequestBody PosSaleDTO dto) {
        return R.ok(posSaleService.createSale(dto));
    }

    @Operation(summary = "挂单")
    @PreAuthorize("hasAuthority('pos:sale:add')")
    @PostMapping("/sales/hold")
    public R<Long> holdSale(@Valid @RequestBody PosSaleDTO dto) {
        return R.ok(posSaleService.holdSale(dto));
    }

    @Operation(summary = "获取挂单列表")
    @PreAuthorize("hasAnyAuthority('pos:sale:add','pos:sale:list')")
    @GetMapping("/sales/held")
    public R<List<PosSaleVO>> getHeldSales() {
        return R.ok(posSaleService.getHeldSales());
    }

    @Operation(summary = "取消挂单")
    @PreAuthorize("hasAnyAuthority('pos:sale:add','pos:sale:edit')")
    @DeleteMapping("/sales/held/{id}")
    public R<Void> cancelHeldSale(@PathVariable Long id) {
        posSaleService.cancelHeldSale(id);
        return R.ok();
    }

    @Operation(summary = "取单(继续结算)")
    @PreAuthorize("hasAuthority('pos:sale:add')")
    @PostMapping("/sales/held/{id}/resume")
    public R<Long> resumeSale(@PathVariable Long id, @Valid @RequestBody PosSaleDTO dto) {
        return R.ok(posSaleService.resumeSale(id, dto));
    }
}
