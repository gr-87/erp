<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="userId ? '编辑用户' : '新增用户'" 
    width="500px"
    :close-on-click-modal="false"
    @open="handleOpen"
    @closed="handleClosed">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px" v-loading="loading">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="!!userId" />
      </el-form-item>
      <el-form-item label="密码" prop="password" v-if="!userId">
        <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="formData.nickname" placeholder="请输入昵称" />
      </el-form-item>
      <el-form-item label="部门" prop="deptId">
        <el-select v-model="formData.deptId" placeholder="请选择部门" style="width: 100%" clearable>
          <el-option 
            v-for="dept in deptList" 
            :key="dept.id" 
            :label="dept.deptName" 
            :value="dept.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="formData.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="角色" prop="roleIds">
        <el-select v-model="formData.roleIds" multiple placeholder="请选择角色" style="width: 100%">
          <el-option 
            v-for="role in roleList" 
            :key="role.id" 
            :label="role.roleName" 
            :value="role.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { getUserById, addUser, updateUser } from '@/api/system/user'
import type { UserDTO, RoleVO, DeptVO } from '@/types/system'

const props = defineProps<{
  modelValue: boolean
  userId?: number
  roleList: RoleVO[]
  deptList: DeptVO[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)

const initialFormData = (): UserDTO => ({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  deptId: undefined,
  roleIds: [],
  status: 1
})

const formData = reactive<UserDTO>(initialFormData())

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 50, message: '用户名长度必须在2-50之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度必须在6-100之间', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 打开弹窗时加载数据
async function handleOpen() {
  if (props.userId) {
    loading.value = true
    try {
      const data = await getUserById(props.userId)
      Object.assign(formData, {
        username: data.username,
        nickname: data.nickname,
        phone: data.phone,
        email: data.email,
        deptId: data.deptId,
        roleIds: data.roleIds || [],
        status: data.status
      })
    } finally {
      loading.value = false
    }
  }
}

// 关闭弹窗时重置表单
function handleClosed() {
  Object.assign(formData, initialFormData())
  formRef.value?.resetFields()
}

// 提交表单
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (props.userId) {
      // 编辑时不传密码
      const { password, ...data } = formData
      await updateUser(props.userId, data)
      ElMessage.success('修改成功')
    } else {
      await addUser(formData)
      ElMessage.success('新增成功')
    }
    emit('update:modelValue', false)
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>
