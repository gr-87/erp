package com.erp.system.controller;

import com.erp.common.result.R;
import com.erp.framework.annotation.OperationLog;
import com.erp.system.domain.dto.DeptDTO;
import com.erp.system.domain.vo.DeptTreeVO;
import com.erp.system.domain.vo.DeptVO;
import com.erp.system.service.ISysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 */
@Tag(name = "部门管理")
@RestController
@RequestMapping("/api/v1/system/depts")
public class SysDeptController {

    private final ISysDeptService deptService;

    public SysDeptController(ISysDeptService deptService) {
        this.deptService = deptService;
    }

    @Operation(summary = "获取部门列表")
    @GetMapping
    public R<List<DeptVO>> list() {
        return R.ok(deptService.listAll());
    }

    @Operation(summary = "获取部门树")
    @GetMapping("/tree")
    public R<List<DeptTreeVO>> getTree() {
        return R.ok(deptService.getDeptTree());
    }

    @Operation(summary = "新增部门")
    @PreAuthorize("hasAuthority('sys:dept:add')")
    @OperationLog(module = "部门管理", operation = "新增部门")
    @PostMapping
    public R<Long> add(@Valid @RequestBody DeptDTO dto) {
        return R.ok(deptService.addDept(dto));
    }

    @Operation(summary = "修改部门")
    @PreAuthorize("hasAuthority('sys:dept:edit')")
    @OperationLog(module = "部门管理", operation = "修改部门")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody DeptDTO dto) {
        deptService.updateDept(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除部门")
    @PreAuthorize("hasAuthority('sys:dept:delete')")
    @OperationLog(module = "部门管理", operation = "删除部门")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        deptService.deleteDept(id);
        return R.ok();
    }
}
