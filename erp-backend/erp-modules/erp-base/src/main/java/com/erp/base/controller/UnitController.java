package com.erp.base.controller;

import com.erp.base.domain.dto.UnitDTO;
import com.erp.base.domain.vo.UnitVO;
import com.erp.base.service.IUnitService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 计量单位控制器
 */
@Tag(name = "计量单位管理")
@RestController
@RequestMapping("/api/v1/base/units")
public class UnitController {

    private final IUnitService unitService;

    public UnitController(IUnitService unitService) {
        this.unitService = unitService;
    }

    @Operation(summary = "获取所有单位列表")
    @GetMapping
    public R<List<UnitVO>> listAll() {
        return R.ok(unitService.listAll());
    }

    @Operation(summary = "新增单位")
    @PreAuthorize("hasAuthority('base:unit:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody UnitDTO dto) {
        unitService.addUnit(dto);
        return R.ok();
    }

    @Operation(summary = "修改单位")
    @PreAuthorize("hasAuthority('base:unit:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody UnitDTO dto) {
        unitService.updateUnit(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除单位")
    @PreAuthorize("hasAuthority('base:unit:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        unitService.deleteUnit(id);
        return R.ok();
    }
}
