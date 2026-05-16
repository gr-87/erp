<template>
  <aside class="sidebar" :class="{ collapsed: appStore.sidebarCollapsed }">
    <!-- Logo -->
    <div class="sidebar-logo">
      <div class="logo-icon">
        <el-icon :size="24"><Promotion /></el-icon>
      </div>
      <span v-show="!appStore.sidebarCollapsed" class="logo-text">智能 ERP</span>
    </div>

    <!-- 菜单 -->
    <nav class="sidebar-menu">
      <template v-for="item in menuList" :key="item.id">
        <!-- 有子菜单且子菜单不为空 -->
        <div v-if="item.children && item.children.length > 0" class="menu-group">
          <div 
            class="menu-item parent"
            :class="{ active: isParentActive(item) }"
            @click="toggleExpand(item.id)"
          >
            <div class="menu-item-content">
              <el-icon :size="18"><component :is="item.icon" /></el-icon>
              <span v-show="!appStore.sidebarCollapsed" class="menu-text">{{ item.name }}</span>
            </div>
            <el-icon 
              v-show="!appStore.sidebarCollapsed" 
              class="expand-icon"
              :class="{ expanded: expandedIds.includes(item.id) }"
            >
              <ArrowRight />
            </el-icon>
          </div>
          
          <transition name="submenu">
            <div 
              v-show="expandedIds.includes(item.id) && !appStore.sidebarCollapsed" 
              class="submenu"
            >
              <template v-for="child in item.children" :key="child.id">
                <router-link
                  v-if="child.path"
                  :to="child.path"
                  class="submenu-item"
                  :class="{ active: isRouteActive(child.path) }"
                >
                  <el-icon :size="14"><component :is="child.icon" /></el-icon>
                  <span>{{ child.name }}</span>
                </router-link>
              </template>
            </div>
          </transition>
        </div>

        <!-- 无子菜单的顶级菜单 -->
        <router-link
          v-else-if="item.path"
          :to="item.path"
          class="menu-item"
          :class="{ active: isRouteActive(item.path) }"
        >
          <div class="menu-item-content">
            <el-icon :size="18"><component :is="item.icon" /></el-icon>
            <span v-show="!appStore.sidebarCollapsed" class="menu-text">{{ item.name }}</span>
          </div>
        </router-link>
      </template>
    </nav>

    <!-- 折叠按钮 -->
    <div class="sidebar-footer">
      <button class="collapse-btn" @click="appStore.toggleSidebar">
        <el-icon :size="16">
          <DArrowLeft v-if="!appStore.sidebarCollapsed" />
          <DArrowRight v-else />
        </el-icon>
      </button>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import router from '@/router'
import type { MenuVO } from '@/types/auth'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()
const expandedIds = ref<number[]>([])

function normalizePath(path: string, parentPath = ''): string {
  const value = (path || '').trim()
  if (!value) return ''
  if (value.startsWith('http://') || value.startsWith('https://')) return value
  if (value.startsWith('/')) return value.replace(/\/{2,}/g, '/')
  if (!parentPath) return `/${value}`.replace(/\/{2,}/g, '/')
  return `${parentPath.replace(/\/+$/, '')}/${value.replace(/^\/+/, '')}`.replace(/\/{2,}/g, '/')
}

function toTree(rawMenus: MenuVO[]): MenuVO[] {
  const validMenus = rawMenus.filter(item => item.type !== 3 && item.visible !== false)
  const menuMap = new Map<number, MenuVO>()
  const roots: MenuVO[] = []

  validMenus.forEach(item => {
    menuMap.set(item.id, { ...item, children: [] })
  })

  menuMap.forEach(item => {
    const parent = item.parentId ? menuMap.get(item.parentId) : undefined
    if (parent) {
      parent.children = parent.children || []
      parent.children.push(item)
    } else {
      roots.push(item)
    }
  })

  const sortRecursively = (list: MenuVO[]) => {
    list.sort((a, b) => (a.sort || 0) - (b.sort || 0))
    list.forEach(item => {
      if (item.children && item.children.length > 0) {
        sortRecursively(item.children)
      }
    })
  }

  sortRecursively(roots)
  return roots
}

function normalizeTreePath(list: MenuVO[], parentPath = ''): MenuVO[] {
  return list.map(item => {
    const normalizedPath = normalizePath(item.path, parentPath)
    const normalizedChildren = item.children && item.children.length > 0
      ? normalizeTreePath(item.children, normalizedPath || parentPath)
      : undefined
    return {
      ...item,
      path: normalizedPath,
      children: normalizedChildren
    }
  })
}

function collectByNestedChildren(list: MenuVO[]): MenuVO[] {
  return list
    .filter(item => item.type !== 3 && item.visible !== false)
    .map(item => {
      const nestedChildren = item.children && item.children.length > 0
        ? collectByNestedChildren(item.children)
        : undefined
      return {
        ...item,
        children: nestedChildren
      }
    })
}

function createVirtualMenuId(path: string): number {
  let hash = 0
  for (let i = 0; i < path.length; i++) {
    hash = (hash << 5) - hash + path.charCodeAt(i)
    hash |= 0
  }
  return -Math.abs(hash || 1)
}

function getRouteChildrenMenus(parent: MenuVO): MenuVO[] {
  if (!parent.path) return []
  const parentRoute = router.getRoutes().find(routeRecord => routeRecord.path === parent.path)
  if (!parentRoute?.children || parentRoute.children.length === 0) return []

  return parentRoute.children
    .filter(routeRecord => {
      if (!routeRecord.path) return false
      const title = routeRecord.meta?.title
      return !!title
    })
    .map(routeRecord => {
      const childPath = normalizePath(routeRecord.path, parent.path)
      return {
        id: createVirtualMenuId(childPath),
        parentId: parent.id,
        name: String(routeRecord.meta?.title || routeRecord.name || childPath),
        code: '',
        type: 2,
        path: childPath,
        component: '',
        icon: String(routeRecord.meta?.icon || parent.icon || 'Menu'),
        sort: 0,
        visible: true,
        status: 1,
        children: undefined
      }
    })
}

function fillChildrenByRoutes(list: MenuVO[]): MenuVO[] {
  return list.map(item => {
    const nestedChildren = item.children && item.children.length > 0 ? fillChildrenByRoutes(item.children) : []
    if (nestedChildren.length > 0) {
      return { ...item, children: nestedChildren }
    }
    const fallbackChildren = getRouteChildrenMenus(item)
    if (fallbackChildren.length > 0) {
      return { ...item, children: fallbackChildren }
    }
    return { ...item, children: undefined }
  })
}

function ensureWorkbenchMenu(list: MenuVO[]): MenuVO[] {
  const hasWorkbench = list.some(item => item.path === '/dashboard')
  if (hasWorkbench) return list

  const dashboardRoute = router.getRoutes().find(routeRecord => routeRecord.path === '/dashboard')
  if (!dashboardRoute) return list

  const dashboardMenu: MenuVO = {
    id: createVirtualMenuId('/dashboard'),
    parentId: 0,
    name: String(dashboardRoute.meta?.title || '工作台'),
    code: 'dashboard',
    type: 2,
    path: '/dashboard',
    component: '',
    icon: String(dashboardRoute.meta?.icon || 'HomeFilled'),
    sort: -1,
    visible: true,
    status: 1,
    children: undefined
  }

  return [dashboardMenu, ...list]
}

const menuList = computed(() => {
  const menus = userStore.menus || []
  if (!menus.length) return []

  const hasNestedChildren = menus.some(item => Array.isArray(item.children) && item.children.length > 0)
  const baseTree = hasNestedChildren ? collectByNestedChildren(menus) : toTree(menus)
  const enhancedTree = fillChildrenByRoutes(baseTree)
  const treeWithWorkbench = ensureWorkbenchMenu(enhancedTree)

  return normalizeTreePath(treeWithWorkbench).filter(item => !!item.path || (item.children && item.children.length > 0))
})

function toggleExpand(id: number) {
  const index = expandedIds.value.indexOf(id)
  if (index > -1) {
    expandedIds.value.splice(index, 1)
  } else {
    expandedIds.value.push(id)
  }
}

function isRouteActive(path: string): boolean {
  return route.path === path || route.path.startsWith(`${path}/`)
}

function isParentActive(item: MenuVO): boolean {
  if (item.path && isRouteActive(item.path)) return true
  if (!item.children || item.children.length === 0) return false
  return item.children.some(child => isParentActive(child))
}

function getParentChainByPath(list: MenuVO[], currentPath: string, parents: number[] = []): number[] {
  for (const item of list) {
    const nextParents = [...parents, item.id]
    if (item.path && (currentPath === item.path || currentPath.startsWith(`${item.path}/`))) {
      return nextParents
    }
    if (item.children && item.children.length > 0) {
      const found = getParentChainByPath(item.children, currentPath, nextParents)
      if (found.length > 0) return found
    }
  }
  return []
}

function getExpandableIdSet(list: MenuVO[], ids = new Set<number>()): Set<number> {
  list.forEach(item => {
    if (item.children && item.children.length > 0) {
      ids.add(item.id)
      getExpandableIdSet(item.children, ids)
    }
  })
  return ids
}

watch(
  () => route.path,
  currentPath => {
    const activeChain = getParentChainByPath(menuList.value, currentPath)
    const expandableIds = getExpandableIdSet(menuList.value)
    const parentIds = activeChain.filter(id => expandableIds.has(id))
    expandedIds.value = [...new Set(parentIds)]
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.sidebar {
  width: $sidebar-width;
  background: $bg-white;
  border-right: 1px solid $border-color;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);

  &.collapsed {
    width: $sidebar-collapsed-width;
  }
}

.sidebar-logo {
  height: $header-height;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid #f3f4f6;
  gap: 8px;

  .logo-icon {
    width: 40px;
    height: 40px;
    background: $primary-color;
    border-radius: $radius-md;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    flex-shrink: 0;
  }

  .logo-text {
    font-size: 18px;
    font-weight: 700;
    background: linear-gradient(to right, $primary-color, #4f46e5);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    white-space: nowrap;
  }
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  margin: 4px 8px;
  border-radius: $radius-md;
  color: $text-secondary;
  text-decoration: none;
  cursor: pointer;
  transition: $transition-colors;

  &:hover {
    background: #f3f4f6;
  }

  &.active {
    color: $primary-color;
    background: $primary-light;
    font-weight: 500;
  }

  &.parent.active {
    color: $primary-color;
    background: transparent;
  }

  .menu-item-content {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .menu-text {
    font-size: 14px;
  }

  .expand-icon {
    transition: transform 0.2s;
    font-size: 12px;

    &.expanded {
      transform: rotate(90deg);
    }
  }
}

.submenu {
  background: #f9fafb;
  border-left: 3px solid $primary-color;
  margin-left: 16px;
  overflow: hidden;

  .submenu-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 24px;
    font-size: 13px;
    color: $text-muted;
    text-decoration: none;
    transition: $transition-colors;

    &:hover {
      color: $primary-color;
    }

    &.active {
      color: $primary-color;
      font-weight: 600;
      background: rgba(37, 99, 235, 0.1);
    }
  }
}

.submenu-enter-active,
.submenu-leave-active {
  transition: all 0.2s ease;
}

.submenu-enter-from,
.submenu-leave-to {
  opacity: 0;
  max-height: 0;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid #f3f4f6;
  background: #f9fafb;

  .collapse-btn {
    width: 100%;
    padding: 8px;
    border: none;
    background: transparent;
    border-radius: $radius-md;
    color: $text-muted;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: $transition-base;

    &:hover {
      background: white;
      box-shadow: $shadow-sm;
    }
  }
}
</style>
