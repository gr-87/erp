package com.erp.system.controller;

import com.erp.common.result.PageResult;
import com.erp.common.result.R;
import com.erp.system.domain.entity.SysLoginLog;
import com.erp.system.domain.entity.SysOperationLog;
import com.erp.system.service.ISysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 日志管理控制器
 */
@Tag(name = "日志管理")
@RestController
@RequestMapping("/api/v1/system/logs")
public class SysLogController {

    private final ISysLogService logService;

    public SysLogController(ISysLogService logService) {
        this.logService = logService;
    }

    @Operation(summary = "分页查询操作日志")
    @PreAuthorize("hasAuthority('sys:log:list')")
    @GetMapping("/operation")
    public R<PageResult<SysOperationLog>> listOperationLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return R.ok(logService.queryOperationLogs(pageNum, pageSize, username, module, startTime, endTime));
    }

    @Operation(summary = "分页查询登录日志")
    @PreAuthorize("hasAuthority('sys:log:list')")
    @GetMapping("/login")
    public R<PageResult<SysLoginLog>> listLoginLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return R.ok(logService.queryLoginLogs(pageNum, pageSize, username, status, startTime, endTime));
    }
}
