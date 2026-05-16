package com.erp.base.controller;

import com.erp.base.domain.dto.WarehouseDTO;
import com.erp.base.domain.entity.BaseWarehouse;
import com.erp.base.service.IWarehouseService;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仓库控制器
 */
@Tag(name = "仓库管理")
@RestController
@RequestMapping("/api/v1/base/warehouses")
public class WarehouseController {

    private final IWarehouseService warehouseService;

    public WarehouseController(IWarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @Operation(summary = "获取仓库列表")
    @GetMapping
    public R<List<BaseWarehouse>> list(
            @RequestParam(required = false) String warehouseName,
            @RequestParam(required = false) Integer warehouseType,
            @RequestParam(required = false) Integer status) {
        return R.ok(warehouseService.list(warehouseName, warehouseType, status));
    }

    @Operation(summary = "获取所有仓库(下拉选择用)")
    @GetMapping("/all")
    public R<List<BaseWarehouse>> listAll() {
        return R.ok(warehouseService.listAllEnabled());
    }

    @Operation(summary = "获取仓库详情")
    @GetMapping("/{id}")
    public R<BaseWarehouse> getById(@PathVariable Long id) {
        return R.ok(warehouseService.getById(id));
    }

    @Operation(summary = "新增仓库")
    @PreAuthorize("hasAuthority('base:warehouse:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody WarehouseDTO dto) {
        warehouseService.addWarehouse(dto);
        return R.ok();
    }

    @Operation(summary = "修改仓库")
    @PreAuthorize("hasAuthority('base:warehouse:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody WarehouseDTO dto) {
        warehouseService.updateWarehouse(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除仓库")
    @PreAuthorize("hasAuthority('base:warehouse:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return R.ok();
    }
}
