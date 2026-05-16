import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi, refreshToken as refreshTokenApi } from '@/api/auth'
import type { LoginDTO, UserInfoVO } from '@/types/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const refreshToken = ref<string>(localStorage.getItem('refreshToken') || '')
  const userInfo = ref<UserInfoVO | null>(null)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const permissions = computed(() => userInfo.value?.permissions || [])
  const roles = computed(() => userInfo.value?.roles || [])
  const menus = computed(() => userInfo.value?.menus || [])

  /**
   * 设置 Token
   */
  function setToken(accessToken: string, refresh?: string) {
    token.value = accessToken
    localStorage.setItem('token', accessToken)
    if (refresh) {
      refreshToken.value = refresh
      localStorage.setItem('refreshToken', refresh)
    }
  }

  /**
   * 设置用户信息
   */
  function setUserInfo(info: UserInfoVO) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  /**
   * 从本地存储恢复用户信息
   */
  function restoreUserInfo(): UserInfoVO | null {
    if (userInfo.value) return userInfo.value
    
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      try {
        userInfo.value = JSON.parse(stored)
        return userInfo.value
      } catch {
        return null
      }
    }
    return null
  }

  /**
   * 用户登录
   */
  async function login(loginData: LoginDTO) {
    const res = await loginApi(loginData)
    
    // 保存 Token
    setToken(res.token, res.refreshToken)
    
    // 保存用户信息
    if (res.userInfo) {
      setUserInfo(res.userInfo)
    }
    
    return res
  }

  /**
   * 获取用户信息
   */
  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    setUserInfo(res)
    return res
  }

  /**
   * 刷新 Token
   */
  async function doRefreshToken() {
    if (!refreshToken.value) {
      throw new Error('No refresh token')
    }
    
    const res = await refreshTokenApi(refreshToken.value)
    setToken(res.token)
    return res
  }

  /**
   * 用户登出
   */
  async function logout() {
    try {
      // 调用后端登出接口
      if (token.value) {
        await logoutApi()
      }
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      // 清除本地状态
      resetState()
      // 跳转到登录页
      router.push('/login')
    }
  }

  /**
   * 重置状态
   */
  function resetState() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
  }

  /**
   * 检查权限
   */
  function hasPermission(permission: string): boolean {
    if (!userInfo.value) return false
    
    // 超级管理员拥有所有权限
    if (userInfo.value.permissions.includes('*:*:*')) {
      return true
    }
    
    return userInfo.value.permissions.includes(permission)
  }

  /**
   * 检查角色
   */
  function hasRole(role: string): boolean {
    if (!userInfo.value) return false
    return userInfo.value.roles.includes(role)
  }

  return {
    // 状态
    token,
    refreshToken,
    userInfo,
    
    // 计算属性
    isLoggedIn,
    permissions,
    roles,
    menus,
    
    // 方法
    setToken,
    setUserInfo,
    restoreUserInfo,
    login,
    fetchUserInfo,
    doRefreshToken,
    logout,
    resetState,
    hasPermission,
    hasRole
  }
})
