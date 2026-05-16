<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="roleId ? '编辑角色' : '新增角色'" 
    width="500px"
    :close-on-click-modal="false"
    @open="handleOpen"
    @closed="handleClosed">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px" v-loading="loading">
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
      </el-form-item>
      <el-form-item label="角色编码" prop="roleCode">
        <el-input v-model="formData.roleCode" placeholder="请输入角色编码" :disabled="!!roleId" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="999" />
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
import { getRoleById, addRole, updateRole } from '@/api/system/role'
import type { RoleDTO } from '@/types/system'

const props = defineProps<{
  modelValue: boolean
  roleId?: number
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)

const initialFormData = (): RoleDTO => ({
  roleName: '',
  roleCode: '',
  description: '',
  sort: 0,
  status: 1,
  permissionIds: []
})

const formData = reactive<RoleDTO>(initialFormData())

const rules: FormRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { max: 50, message: '角色名称长度不能超过50', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { max: 50, message: '角色编码长度不能超过50', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: '角色编码必须以字母开头，只能包含字母、数字和下划线', trigger: 'blur' }
  ]
}

// 打开弹窗时加载数据
async function handleOpen() {
  if (props.roleId) {
    loading.value = true
    try {
      const data = await getRoleById(props.roleId)
      Object.assign(formData, {
        roleName: data.roleName,
        roleCode: data.roleCode,
        description: data.description,
        sort: data.sort,
        status: data.status,
        permissionIds: data.permissionIds || []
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
    if (props.roleId) {
      await updateRole(props.roleId, formData)
      ElMessage.success('修改成功')
    } else {
      await addRole(formData)
      ElMessage.success('新增成功')
    }
    emit('update:modelValue', false)
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>
