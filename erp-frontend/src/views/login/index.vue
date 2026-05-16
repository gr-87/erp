<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <div class="login-brand">
      <div class="brand-bg"></div>
      <div class="brand-content">
        <div class="brand-icon">
          <el-icon :size="40"><Promotion /></el-icon>
        </div>
        <h1 class="brand-title">智能轻量化 ERP</h1>
        <p class="brand-desc">
          集成 AI 助手的下一代企业管理方案，助力中小企业实现数字化转型。
        </p>
        <div class="brand-tags">
          <span class="tag">零售</span>
          <span class="tag">采购</span>
          <span class="tag">财务</span>
          <span class="tag">AI 助手</span>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-wrapper">
      <div class="login-form-container">
        <!-- 移动端 Logo -->
        <div class="mobile-logo">
          <el-icon :size="32" color="#2563eb"><Promotion /></el-icon>
          <span>Smart ERP</span>
        </div>

        <div class="login-card">
          <div class="login-header">
            <h2>登录系统</h2>
            <p>请输入您的管理账号</p>
          </div>

          <el-form 
            ref="formRef" 
            :model="loginForm" 
            :rules="rules" 
            @submit.prevent="handleLogin"
          >
            <el-alert 
              v-if="errorMsg" 
              :title="errorMsg" 
              type="error" 
              show-icon 
              :closable="false"
              class="login-error"
            />

            <el-form-item prop="username">
              <label class="form-label">用户名</label>
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                size="large"
                :prefix-icon="User"
                @keyup.enter="focusPassword"
              />
            </el-form-item>

            <el-form-item prop="password">
              <div class="password-label-row">
                <label class="form-label">登录密码</label>
                <a href="#" class="forgot-link">忘记密码?</a>
              </div>
              <el-input
                ref="passwordRef"
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="loginForm.rememberMe">7天免登录</el-checkbox>
            </el-form-item>

            <el-button 
              type="primary" 
              size="large" 
              :loading="loading"
              native-type="submit"
              class="login-btn"
            >
              {{ loading ? '登录中...' : '立即登录' }}
            </el-button>
          </el-form>

          <div class="login-footer">
            <span>还没有账号?</span>
            <a href="#">立即联系销售人员</a>
          </div>
        </div>

        <div class="copyright">
          <p>© 2024 智能轻量化 ERP 系统 | V2.0.0</p>
          <p>技术支持: support@example.com</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, InputInstance } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { LoginDTO } from '@/types/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const passwordRef = ref<InputInstance>()
const loading = ref(false)
const errorMsg = ref('')

const loginForm = reactive<LoginDTO>({
  username: 'admin',
  password: '123456',
  rememberMe: false
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 50, message: '用户名长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// 聚焦密码输入框
function focusPassword() {
  passwordRef.value?.focus()
}

// 处理登录
async function handleLogin() {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  errorMsg.value = ''

  try {
    // 调用登录接口
    await userStore.login({
      username: loginForm.username,
      password: loginForm.password,
      rememberMe: loginForm.rememberMe
    })
    
    // 登录成功，跳转到目标页面或首页
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch (error: any) {
    console.error('Login failed:', error)
    // 错误消息已在 request.ts 中处理，这里设置表单错误提示
    errorMsg.value = error.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 页面加载时检查是否已登录
onMounted(() => {
  if (userStore.isLoggedIn) {
    router.push('/dashboard')
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.login-page {
  min-height: 100vh;
  display: flex;
  background: $bg-white;
}

.login-brand {
  display: none;
  width: 50%;
  background: $primary-color;
  position: relative;
  overflow: hidden;

  @media (min-width: 768px) {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .brand-bg {
    position: absolute;
    inset: 0;
    opacity: 0.1;

    &::before {
      content: '';
      position: absolute;
      top: -40px;
      left: -40px;
      width: 256px;
      height: 256px;
      background: white;
      border-radius: 50%;
    }

    &::after {
      content: '';
      position: absolute;
      bottom: 80px;
      right: 80px;
      width: 384px;
      height: 384px;
      background: white;
      border-radius: 50%;
    }
  }

  .brand-content {
    position: relative;
    z-index: 10;
    color: white;
    text-align: center;
    max-width: 480px;
    padding: 48px;
  }

  .brand-icon {
    width: 80px;
    height: 80px;
    background: rgba(255, 255, 255, 0.2);
    backdrop-filter: blur(12px);
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 32px;
  }

  .brand-title {
    font-size: 48px;
    font-weight: 800;
    margin-bottom: 24px;
    letter-spacing: -0.02em;
  }

  .brand-desc {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.8);
    line-height: 1.6;
    font-weight: 300;
  }

  .brand-tags {
    margin-top: 48px;
    display: flex;
    justify-content: center;
    gap: 16px;

    .tag {
      padding: 8px 24px;
      background: rgba(255, 255, 255, 0.1);
      backdrop-filter: blur(4px);
      border-radius: $radius-full;
      font-size: 14px;
    }
  }
}

.login-form-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 32px;
  background: $bg-light;
}

.login-form-container {
  width: 100%;
  max-width: 420px;
}

.mobile-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 32px;
  color: $primary-color;

  span {
    font-size: 24px;
    font-weight: 700;
  }

  @media (min-width: 768px) {
    display: none;
  }
}

.login-card {
  background: $bg-white;
  padding: 40px;
  border-radius: $radius-xl;
  box-shadow: $shadow-lg;
  border: 1px solid #f3f4f6;
}

.login-header {
  margin-bottom: 32px;

  h2 {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8px;
  }

  p {
    color: $text-muted;
  }
}

.login-error {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 8px;
}

.password-label-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  margin-bottom: 8px;

  .form-label {
    margin-bottom: 0;
  }

  .forgot-link {
    font-size: 14px;
    color: $primary-color;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}

:deep(.el-input) {
  .el-input__wrapper {
    padding: 4px 12px;
    border-radius: $radius-md;
    background: $bg-light;
    box-shadow: none;
    border: 1px solid $border-color;

    &:hover {
      box-shadow: none;
    }

    &.is-focus {
      box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.2);
      border-color: $primary-color;
    }
  }

  .el-input__inner {
    height: 44px;
  }
}

.login-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 700;
  border-radius: $radius-md;
  margin-top: 8px;
}

.login-footer {
  margin-top: 32px;
  padding-top: 32px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: $text-muted;

  a {
    color: $primary-color;
    text-decoration: none;
    font-weight: 500;

    &:hover {
      text-decoration: underline;
    }
  }
}

.copyright {
  margin-top: 32px;
  text-align: center;
  color: $text-muted;
  font-size: 14px;

  p {
    margin: 4px 0;
  }
}
</style>
