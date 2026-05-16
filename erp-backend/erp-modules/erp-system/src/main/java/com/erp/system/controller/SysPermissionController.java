package com.erp.system.controller;

import com.erp.common.result.R;
import com.erp.framework.annotation.OperationLog;
import com.erp.system.domain.dto.PermissionDTO;
import com.erp.system.domain.vo.PermissionTreeVO;
import com.erp.system.service.ISysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@Tag(name = "权限管理")
@RestController
@RequestMapping("/api/v1/system/permissions")
public class SysPermissionController {

    private final ISysPermissionService permissionService;

    public SysPermissionController(ISysPermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @Operation(summary = "获取权限树")
    @PreAuthorize("hasAuthority('sys:permission:list')")
    @GetMapping("/tree")
    public R<List<PermissionTreeVO>> getTree() {
        return R.ok(permissionService.getPermissionTree());
    }

    @Operation(summary = "新增权限")
    @PreAuthorize("hasAuthority('sys:permission:add')")
    @OperationLog(module = "权限管理", operation = "新增权限")
    @PostMapping
    public R<Long> add(@Valid @RequestBody PermissionDTO dto) {
        return R.ok(permissionService.addPermission(dto));
    }

    @Operation(summary = "修改权限")
    @PreAuthorize("hasAuthority('sys:permission:edit')")
    @OperationLog(module = "权限管理", operation = "修改权限")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody PermissionDTO dto) {
        permissionService.updatePermission(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除权限")
    @PreAuthorize("hasAuthority('sys:permission:delete')")
    @OperationLog(module = "权限管理", operation = "删除权限")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return R.ok();
    }
}
