import type { App, Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/user'

/**
 * 权限指令
 * 用法: v-permission="'sys:user:add'" 或 v-permission="['sys:user:add', 'sys:user:edit']"
 */
const permissionDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const userStore = useUserStore()
    
    if (!value) return
    
    const permissions = userStore.permissions
    
    // 超级管理员拥有所有权限
    if (permissions.includes('*:*:*')) {
      return
    }
    
    // 检查权限
    let hasPermission = false
    
    if (Array.isArray(value)) {
      // 数组形式：满足其中一个即可
      hasPermission = value.some(p => permissions.includes(p))
    } else {
      // 字符串形式
      hasPermission = permissions.includes(value)
    }
    
    // 没有权限则移除元素
    if (!hasPermission) {
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * 角色指令
 * 用法: v-role="'admin'" 或 v-role="['admin', 'manager']"
 */
const roleDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const userStore = useUserStore()
    
    if (!value) return
    
    const roles = userStore.roles
    
    // 检查角色
    let hasRole = false
    
    if (Array.isArray(value)) {
      hasRole = value.some(r => roles.includes(r))
    } else {
      hasRole = roles.includes(value)
    }
    
    // 没有角色则移除元素
    if (!hasRole) {
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * 注册权限指令
 */
export function setupPermissionDirective(app: App) {
  app.directive('permission', permissionDirective)
  app.directive('role', roleDirective)
}

export default permissionDirective
