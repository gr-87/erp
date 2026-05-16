import { get } from '@/utils/request'
import type { PageResult } from '@/types'
import type { OperationLogVO, OperationLogQueryDTO, LoginLogVO, LoginLogQueryDTO } from '@/types/system'

/**
 * 分页查询操作日志
 */
export function getOperationLogs(params: OperationLogQueryDTO) {
  return get<PageResult<OperationLogVO>>('/system/logs/operation', params)
}

/**
 * 分页查询登录日志
 */
export function getLoginLogs(params: LoginLogQueryDTO) {
  return get<PageResult<LoginLogVO>>('/system/logs/login', params)
}
