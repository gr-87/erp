/**
 * 登录请求 DTO
 */
export interface LoginDTO {
  username: string
  password: string
  captchaId?: string
  captchaCode?: string
  rememberMe?: boolean
}

/**
 * 菜单 VO
 */
export interface MenuVO {
  id: number
  parentId: number
  name: string
  code: string
  type: number
  path: string
  component: string
  icon: string
  sort: number
  visible: boolean
  status: number
  children?: MenuVO[]
}

/**
 * 用户信息 VO
 */
export interface UserInfoVO {
  id: number
  username: string
  nickname: string
  avatar: string
  phone: string
  email: string
  deptId: number
  deptName: string
  roles: string[]
  permissions: string[]
  menus: MenuVO[]
}

/**
 * 登录响应 VO
 */
export interface LoginVO {
  token: string
  tokenType: string
  expiresIn: number
  refreshToken: string
  refreshExpiresIn: number
  firstLogin: boolean
  userInfo: UserInfoVO
}

/**
 * 刷新 Token 响应
 */
export interface RefreshTokenVO {
  token: string
  expiresIn: number
}
