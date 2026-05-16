package com.erp.base.controller;

import com.erp.base.domain.dto.SupplierDTO;
import com.erp.base.domain.dto.SupplierQueryDTO;
import com.erp.base.domain.entity.BaseSupplier;
import com.erp.base.service.ISupplierService;
import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 供应商控制器
 */
@Tag(name = "供应商管理")
@RestController
@RequestMapping("/api/v1/base/suppliers")
public class SupplierController {

    private final ISupplierService supplierService;

    public SupplierController(ISupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @Operation(summary = "分页查询供应商列表")
    @PreAuthorize("hasAuthority('base:supplier:list')")
    @GetMapping
    public R<PageResult<BaseSupplier>> list(SupplierQueryDTO query) {
        return R.ok(supplierService.queryPage(query));
    }

    @Operation(summary = "获取所有供应商(下拉选择用)")
    @GetMapping("/all")
    public R<List<BaseSupplier>> listAll() {
        return R.ok(supplierService.listAllEnabled());
    }

    @Operation(summary = "获取供应商详情")
    @PreAuthorize("hasAuthority('base:supplier:list')")
    @GetMapping("/{id}")
    public R<BaseSupplier> getById(@PathVariable Long id) {
        return R.ok(supplierService.getById(id));
    }

    @Operation(summary = "新增供应商")
    @PreAuthorize("hasAuthority('base:supplier:add')")
    @PostMapping
    public R<?> add(@Valid @RequestBody SupplierDTO dto) {
        supplierService.addSupplier(dto);
        return R.ok();
    }

    @Operation(summary = "修改供应商")
    @PreAuthorize("hasAuthority('base:supplier:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody SupplierDTO dto) {
        supplierService.updateSupplier(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除供应商")
    @PreAuthorize("hasAuthority('base:supplier:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return R.ok();
    }

    @Operation(summary = "修改供应商状态")
    @PreAuthorize("hasAuthority('base:supplier:edit')")
    @PutMapping("/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        supplierService.updateStatus(id, params.get("status"));
        return R.ok();
    }
}
