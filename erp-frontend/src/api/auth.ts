import { request } from '@/utils/request'
import type { LoginDTO, LoginVO, UserInfoVO, RefreshTokenVO } from '@/types/auth'

/**
 * 用户登录
 */
export function login(data: LoginDTO): Promise<LoginVO> {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

/**
 * 刷新 Token
 */
export function refreshToken(refreshToken: string): Promise<RefreshTokenVO> {
  return request({
    url: '/auth/refresh',
    method: 'post',
    data: { refreshToken }
  })
}

/**
 * 用户登出
 */
export function logout(): Promise<void> {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

/**
 * 获取当前用户信息
 */
export function getUserInfo(): Promise<UserInfoVO> {
  return request({
    url: '/auth/userinfo',
    method: 'get'
  })
}

/**
 * 获取验证码
 */
export function getCaptcha(): Promise<{ captchaId: string; captchaImage: string }> {
  return request({
    url: '/auth/captcha',
    method: 'get'
  })
}
