<template>
  <header class="app-header">
    <div class="header-left">
      <button class="toggle-btn" @click="appStore.toggleSidebar">
        <el-icon :size="20"><Fold /></el-icon>
      </button>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="currentMenu">{{ currentMenu }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <!-- 搜索框 -->
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <input type="text" placeholder="全系统搜索..." class="search-input" />
      </div>

      <!-- 通知 -->
      <button class="notify-btn">
        <el-icon :size="20"><Bell /></el-icon>
        <span class="notify-badge">3</span>
      </button>

      <!-- 用户信息 -->
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <div class="user-text">
            <span class="user-name">{{ displayName }}</span>
            <span class="user-dept">{{ displayDept }}</span>
          </div>
          <el-avatar :size="40" :src="displayAvatar" @error="handleAvatarError" />
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <div class="dropdown-header">
              <p class="dropdown-username">{{ displayUsername }}</p>
              <p class="dropdown-roles">{{ displayRoles }}</p>
            </div>
            <el-dropdown-item command="profile">
              <el-icon><UserFilled /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Key /></el-icon>
              修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>

  <!-- 个人中心弹窗 -->
  <UserProfileModal v-model="profileVisible" />
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import UserProfileModal from '@/components/UserProfileModal.vue'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const profileVisible = ref(false)

// 计算属性
const displayName = computed(() => userStore.userInfo?.nickname || 'Admin')
const displayDept = computed(() => userStore.userInfo?.deptName || '总部')
const displayAvatar = computed(() => userStore.userInfo?.avatar || defaultAvatar)
const displayUsername = computed(() => userStore.userInfo?.username || '')
const displayRoles = computed(() => userStore.userInfo?.roles?.join(', ') || '')

const currentMenu = computed(() => {
  return route.meta?.title as string || ''
})

// 处理头像加载错误
function handleAvatarError() {
  console.error('头像加载失败，使用默认头像')
  return true
}

// 处理下拉菜单命令
async function handleCommand(command: string) {
  switch (command) {
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.logout()
      } catch {
        // 用户取消
      }
      break
    case 'profile':
      profileVisible.value = true
      break
    case 'password':
      // TODO: 修改密码
      break
  }
}

// 页面加载时恢复用户信息
onMounted(() => {
  userStore.restoreUserInfo()
})
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.app-header {
  height: $header-height;
  background: $bg-white;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: $shadow-sm;
  position: sticky;
  top: 0;
  z-index: 30;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;

  .toggle-btn {
    padding: 8px;
    border: none;
    background: transparent;
    border-radius: $radius-sm;
    color: $text-muted;
    cursor: pointer;
    transition: $transition-base;

    &:hover {
      color: $text-secondary;
      background: #f3f4f6;
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.search-box {
  position: relative;
  width: 256px;

  .search-icon {
    position: absolute;
    left: 12px;
    top: 50%;
    transform: translateY(-50%);
    color: $text-muted;
  }

  .search-input {
    width: 100%;
    padding: 10px 16px 10px 40px;
    border: 1px solid $border-color;
    border-radius: $radius-full;
    background: $bg-light;
    font-size: 14px;
    outline: none;
    transition: $transition-base;

    &:focus {
      border-color: $primary-color;
      box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.2);
    }

    &::placeholder {
      color: $text-muted;
    }
  }
}

.notify-btn {
  position: relative;
  padding: 8px;
  border: none;
  background: transparent;
  color: $text-muted;
  cursor: pointer;
  transition: $transition-colors;

  &:hover {
    color: $primary-color;
  }

  .notify-badge {
    position: absolute;
    top: 0;
    right: 0;
    width: 16px;
    height: 16px;
    background: $danger-color;
    border-radius: 50%;
    font-size: 10px;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 2px solid white;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;

  .user-text {
    text-align: right;

    .user-name {
      display: block;
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
    }

    .user-dept {
      display: block;
      font-size: 12px;
      color: $text-muted;
    }
  }

  :deep(.el-avatar) {
    border: 2px solid white;
    box-shadow: $shadow-md;
    transition: $transition-base;
  }

  &:hover :deep(.el-avatar) {
    border-color: $primary-color;
  }
}

.dropdown-header {
  padding: 12px 16px;
  background: $bg-light;
  border-bottom: 1px solid $border-color;

  .dropdown-username {
    font-size: 14px;
    font-weight: 700;
    color: $text-primary;
  }

  .dropdown-roles {
    font-size: 12px;
    color: $text-muted;
    margin-top: 2px;
  }
}

:deep(.el-dropdown-menu__item) {
  padding: 10px 16px;
  
  .el-icon {
    margin-right: 8px;
    color: $primary-color;
  }
}
</style>
