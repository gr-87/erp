package com.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.result.PageResult;
import com.erp.system.domain.entity.SysLoginLog;
import com.erp.system.domain.entity.SysOperationLog;
import com.erp.system.mapper.SysLoginLogMapper;
import com.erp.system.mapper.SysOperationLogMapper;
import com.erp.system.service.ISysLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日志服务实现
 */
@Service
public class SysLogServiceImpl implements ISysLogService {

    private final SysOperationLogMapper operationLogMapper;
    private final SysLoginLogMapper loginLogMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SysLogServiceImpl(SysOperationLogMapper operationLogMapper, SysLoginLogMapper loginLogMapper) {
        this.operationLogMapper = operationLogMapper;
        this.loginLogMapper = loginLogMapper;
    }

    @Override
    public PageResult<SysOperationLog> queryOperationLogs(Integer pageNum, Integer pageSize,
                                                           String username, String module,
                                                           String startTime, String endTime) {
        Page<SysOperationLog> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysOperationLog::getUsername, username)
               .like(StringUtils.hasText(module), SysOperationLog::getModule, module)
               .ge(StringUtils.hasText(startTime), SysOperationLog::getOperationTime, 
                   StringUtils.hasText(startTime) ? LocalDateTime.parse(startTime, FORMATTER) : null)
               .le(StringUtils.hasText(endTime), SysOperationLog::getOperationTime,
                   StringUtils.hasText(endTime) ? LocalDateTime.parse(endTime, FORMATTER) : null)
               .orderByDesc(SysOperationLog::getOperationTime);
        
        Page<SysOperationLog> result = operationLogMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public PageResult<SysLoginLog> queryLoginLogs(Integer pageNum, Integer pageSize,
                                                   String username, Integer status,
                                                   String startTime, String endTime) {
        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysLoginLog::getUsername, username)
               .eq(status != null, SysLoginLog::getStatus, status)
               .ge(StringUtils.hasText(startTime), SysLoginLog::getLoginTime,
                   StringUtils.hasText(startTime) ? LocalDateTime.parse(startTime, FORMATTER) : null)
               .le(StringUtils.hasText(endTime), SysLoginLog::getLoginTime,
                   StringUtils.hasText(endTime) ? LocalDateTime.parse(endTime, FORMATTER) : null)
               .orderByDesc(SysLoginLog::getLoginTime);
        
        Page<SysLoginLog> result = loginLogMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    @Async
    public void saveOperationLog(SysOperationLog log) {
        operationLogMapper.insert(log);
    }

    @Override
    @Async
    public void saveLoginLog(SysLoginLog log) {
        loginLogMapper.insert(log);
    }
}
