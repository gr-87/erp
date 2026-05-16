package com.erp.pos.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.pos.domain.dto.ShiftDTO;
import com.erp.pos.domain.dto.ShiftQueryDTO;
import com.erp.pos.domain.vo.ShiftVO;
import com.erp.pos.service.IShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 交班管理控制器
 */
@Tag(name = "交班管理")
@RestController
@RequestMapping("/api/v1/pos/shifts")
public class ShiftController {

    private final IShiftService shiftService;

    public ShiftController(IShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @Operation(summary = "分页查询交班记录")
    @PreAuthorize("hasAuthority('pos:shift:list')")
    @GetMapping
    public R<PageResult<ShiftVO>> list(ShiftQueryDTO query) {
        return R.ok(shiftService.queryPage(query));
    }

    @Operation(summary = "获取交班详情")
    @PreAuthorize("hasAuthority('pos:shift:list')")
    @GetMapping("/{id}")
    public R<ShiftVO> getById(@PathVariable Long id) {
        return R.ok(shiftService.getById(id));
    }

    @Operation(summary = "开班")
    @PreAuthorize("hasAuthority('pos:shift:start')")
    @PostMapping("/start")
    public R<Long> startShift(@Valid @RequestBody ShiftDTO dto) {
        return R.ok(shiftService.startShift(dto));
    }

    @Operation(summary = "交班")
    @PreAuthorize("hasAuthority('pos:shift:end')")
    @PutMapping("/{id}/end")
    public R<Void> endShift(@PathVariable Long id, @Valid @RequestBody ShiftDTO dto) {
        shiftService.endShift(id, dto);
        return R.ok();
    }

    @Operation(summary = "获取当前班次")
    @GetMapping("/current")
    public R<ShiftVO> getCurrentShift(@RequestParam Long warehouseId) {
        return R.ok(shiftService.getCurrentShift(warehouseId));
    }
}
