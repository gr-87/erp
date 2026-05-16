package com.erp.wms.controller;

import com.erp.common.result.R;
import com.erp.common.result.PageResult;
import com.erp.wms.domain.dto.InventoryDTO;
import com.erp.wms.domain.dto.InventoryQueryDTO;
import com.erp.wms.domain.vo.InventoryDetailVO;
import com.erp.wms.domain.vo.InventoryVO;
import com.erp.wms.service.IInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 盘点管理控制器
 */
@Tag(name = "盘点管理")
@RestController
@RequestMapping("/api/v1/wms/inventories")
public class InventoryController {

    private final IInventoryService inventoryService;

    public InventoryController(IInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @Operation(summary = "分页查询盘点单列表")
    @PreAuthorize("hasAuthority('wms:inventory:list')")
    @GetMapping
    public R<PageResult<InventoryVO>> list(InventoryQueryDTO query) {
        return R.ok(inventoryService.queryPage(query));
    }

    @Operation(summary = "获取盘点单详情")
    @PreAuthorize("hasAuthority('wms:inventory:list')")
    @GetMapping("/{id}")
    public R<InventoryDetailVO> getById(@PathVariable Long id) {
        return R.ok(inventoryService.getDetailById(id));
    }

    @Operation(summary = "新增盘点单")
    @PreAuthorize("hasAuthority('wms:inventory:add')")
    @PostMapping
    public R<Long> add(@Valid @RequestBody InventoryDTO dto) {
        return R.ok(inventoryService.addInventory(dto));
    }

    @Operation(summary = "编辑盘点单")
    @PreAuthorize("hasAuthority('wms:inventory:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody InventoryDTO dto) {
        dto.setId(id);
        inventoryService.updateInventory(dto);
        return R.ok();
    }

    @Operation(summary = "删除盘点单")
    @PreAuthorize("hasAuthority('wms:inventory:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return R.ok();
    }

    @Operation(summary = "提交审核")
    @PreAuthorize("hasAuthority('wms:inventory:edit')")
    @PutMapping("/{id}/submit")
    public R<Void> submitAudit(@PathVariable Long id) {
        inventoryService.submitAudit(id);
        return R.ok();
    }

    @Operation(summary = "审核盘点单")
    @PreAuthorize("hasAuthority('wms:inventory:audit')")
    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id,
                         @RequestParam Boolean passed,
                         @RequestParam(required = false) String remark) {
        inventoryService.auditInventory(id, passed, remark);
        return R.ok();
    }

    @Operation(summary = "取消盘点单")
    @PreAuthorize("hasAuthority('wms:inventory:edit')")
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        inventoryService.cancelInventory(id);
        return R.ok();
    }
}
