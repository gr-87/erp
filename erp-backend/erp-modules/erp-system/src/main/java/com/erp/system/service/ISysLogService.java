package com.erp.system.service;

import com.erp.common.result.PageResult;
import com.erp.system.domain.entity.SysLoginLog;
import com.erp.system.domain.entity.SysOperationLog;

/**
 * 日志服务接口
 */
public interface ISysLogService {

    /**
     * 分页查询操作日志
     */
    PageResult<SysOperationLog> queryOperationLogs(Integer pageNum, Integer pageSize,
                                                    String username, String module,
                                                    String startTime, String endTime);

    /**
     * 分页查询登录日志
     */
    PageResult<SysLoginLog> queryLoginLogs(Integer pageNum, Integer pageSize,
                                            String username, Integer status,
                                            String startTime, String endTime);

    /**
     * 保存操作日志
     */
    void saveOperationLog(SysOperationLog log);

    /**
     * 保存登录日志
     */
    void saveLoginLog(SysLoginLog log);
}
