<template>
  <el-dialog
    v-model="visible"
    title="个人中心"
    width="680px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="profile-container" v-loading="loading">
      <!-- 头像区域 -->
      <div class="avatar-section">
        <div class="avatar-wrapper">
          <el-avatar :size="100" :src="formData.avatar || defaultAvatar" />
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <div class="avatar-overlay">
              <el-icon><Camera /></el-icon>
              <span>更换头像</span>
            </div>
          </el-upload>
        </div>
        <div class="user-meta">
          <h3>{{ profile?.nickname || profile?.username }}</h3>
          <div class="role-tags">
            <el-tag 
              v-for="role in profile?.roles" 
              :key="role" 
              size="small" 
              type="primary"
            >
              {{ role }}
            </el-tag>
            <el-tag size="small" type="success">
              <el-icon><CircleCheck /></el-icon>
              账号正常
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 表单区域 -->
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="rules" 
        label-width="100px"
        class="profile-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名">
              <el-input v-model="profile.username" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="formData.nickname" placeholder="请输入昵称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属部门">
              <el-input v-model="profile.deptName" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="创建时间">
              <el-input v-model="profile.createTime" disabled />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">
        保存修改
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage, type FormInstance, type UploadProps } from 'element-plus'
import { Camera, CircleCheck } from '@element-plus/icons-vue'
import { getUserProfile, updateUserProfile, updateUserAvatar } from '@/api/system/user'
import { useUserStore } from '@/stores/user'
import type { UserProfileVO, UserProfileDTO } from '@/types/system'

const props = defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const saving = ref(false)
const profile = ref<UserProfileVO>({} as UserProfileVO)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const formData = reactive<UserProfileDTO>({
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const uploadUrl = '/api/v1/file/upload/avatar'

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const rules = {
  nickname: [
    { max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

// 监听弹窗打开，加载数据
watch(() => props.modelValue, async (val) => {
  if (val) {
    await loadProfile()
  }
})

async function loadProfile() {
  loading.value = true
  try {
    const res = await getUserProfile()
    profile.value = res
    formData.nickname = res.nickname || ''
    formData.phone = res.phone || ''
    formData.email = res.email || ''
    formData.avatar = res.avatar || ''
  } catch (error) {
    console.error('加载个人资料失败', error)
    ElMessage.error('加载个人资料失败')
  } finally {
    loading.value = false
  }
}

// 头像上传前校验
const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(rawFile.type)
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('头像只能是 JPG/PNG/GIF 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 头像上传成功
const handleAvatarSuccess: UploadProps['onSuccess'] = async (response) => {
  if (response.code === 200) {
    const avatarUrl = response.data.url
    formData.avatar = avatarUrl
    
    // 立即更新头像到后端
    try {
      await updateUserAvatar(avatarUrl)
      ElMessage.success('头像更新成功')
      
      // 更新全局用户信息
      if (userStore.userInfo) {
        userStore.setUserInfo({
          ...userStore.userInfo,
          avatar: avatarUrl
        })
      }
    } catch (error) {
      ElMessage.error('头像更新失败')
    }
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

// 保存修改
async function handleSave() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      await updateUserProfile(formData)
      ElMessage.success('保存成功')
      
      // 更新全局用户信息
      if (userStore.userInfo) {
        userStore.setUserInfo({
          ...userStore.userInfo,
          nickname: formData.nickname || userStore.userInfo.nickname,
          phone: formData.phone || userStore.userInfo.phone,
          email: formData.email || userStore.userInfo.email,
          avatar: formData.avatar || userStore.userInfo.avatar
        })
      }
      
      handleClose()
    } catch (error) {
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

function handleClose() {
  visible.value = false
}
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;

  .avatar-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100px;
    height: 100px;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #fff;
    opacity: 0;
    transition: opacity 0.3s;

    .el-icon {
      font-size: 24px;
      margin-bottom: 4px;
    }

    span {
      font-size: 12px;
    }
  }

  &:hover .avatar-overlay {
    opacity: 1;
  }
}

.avatar-uploader {
  position: absolute;
  top: 0;
  left: 0;
  width: 100px;
  height: 100px;

  :deep(.el-upload) {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    overflow: hidden;
  }
}

.user-meta {
  h3 {
    margin: 0 0 12px;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
  }

  .role-tags {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;

    .el-tag {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.profile-form {
  :deep(.el-input.is-disabled .el-input__wrapper) {
    background-color: #f5f7fa;
  }
}
</style>
