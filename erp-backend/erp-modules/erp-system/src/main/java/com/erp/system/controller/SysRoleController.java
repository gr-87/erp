package com.erp.system.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.system.domain.dto.RoleDTO;
import com.erp.system.domain.entity.SysRole;
import com.erp.system.service.ISysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/v1/system/roles")
public class SysRoleController {

    private final ISysRoleService roleService;

    public SysRoleController(ISysRoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(summary = "分页查询角色列表")
    @PreAuthorize("hasAuthority('sys:role:list')")
    @GetMapping
    public R<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        return R.ok(roleService.queryPage(pageNum, pageSize, roleName, status));
    }

    @Operation(summary = "获取所有角色(下拉选择用)")
    @GetMapping("/all")
    public R<List<SysRole>> listAll() {
        return R.ok(roleService.listAllEnabled());
    }

    @Operation(summary = "获取角色详情")
    @PreAuthorize("hasAuthority('sys:role:list')")
    @GetMapping("/{id}")
    public R<SysRole> getById(@PathVariable Long id) {
        return R.ok(roleService.getById(id));
    }

    @Operation(summary = "新增角色")
    @PreAuthorize("hasAuthority('sys:role:add')")
    @PostMapping
    public R<Map<String, Long>> add(@Valid @RequestBody RoleDTO roleDTO) {
        Long id = roleService.addRole(roleDTO);
        return R.ok(Map.of("id", id));
    }

    @Operation(summary = "修改角色")
    @PreAuthorize("hasAuthority('sys:role:edit')")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody RoleDTO roleDTO) {
        roleService.updateRole(id, roleDTO);
        return R.ok();
    }

    @Operation(summary = "删除角色")
    @PreAuthorize("hasAuthority('sys:role:delete')")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return R.ok();
    }
}
