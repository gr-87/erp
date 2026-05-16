<template>
  <el-dialog 
    :title="permissionId ? '编辑菜单' : '新增菜单'" 
    v-model="visible" 
    width="600px"
    align-center
    :close-on-click-modal="false"
    @closed="handleClosed">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="上级菜单" prop="parentId">
        <el-tree-select
          v-model="formData.parentId"
          :data="treeOptions"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          placeholder="请选择上级菜单"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="菜单类型" prop="type">
        <el-radio-group v-model="formData.type">
          <el-radio :value="1">目录</el-radio>
          <el-radio :value="2">菜单</el-radio>
          <el-radio :value="3">按钮</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="菜单名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入菜单名称" />
      </el-form-item>
      <el-form-item label="权限编码" prop="code">
        <el-input v-model="formData.code" placeholder="如：sys:user:add" />
      </el-form-item>
      <el-form-item v-if="formData.type !== 3" label="路由路径" prop="path">
        <el-input v-model="formData.path" placeholder="如：/system/user" />
      </el-form-item>
      <el-form-item v-if="formData.type === 2" label="组件路径" prop="component">
        <el-input v-model="formData.component" placeholder="如：system/user/index" />
      </el-form-item>
      <el-form-item v-if="formData.type !== 3" label="图标" prop="icon">
        <el-input v-model="formData.icon" placeholder="如：User" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="999" />
      </el-form-item>
      <el-form-item v-if="formData.type !== 3" label="是否可见" prop="visible">
        <el-radio-group v-model="formData.visible">
          <el-radio :value="1">是</el-radio>
          <el-radio :value="0">否</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { addPermission, updatePermission } from '@/api/system/permission'
import type { PermissionVO, PermissionDTO } from '@/types/system'

const props = defineProps<{
  permissionId?: number
  parentId?: number
  permissionTree: PermissionVO[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'success'): void
}>()

const visible = defineModel<boolean>({ default: false })

const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = reactive<PermissionDTO>({
  parentId: 0,
  name: '',
  code: '',
  type: 1,
  path: '',
  component: '',
  icon: '',
  sort: 0,
  visible: 1,
  status: 1
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

// 树形选项（添加顶级选项）
const treeOptions = computed(() => {
  return [
    { id: 0, name: '顶级菜单', children: props.permissionTree }
  ]
})

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    formData.parentId = props.parentId || 0
    if (props.permissionId) {
      // 编辑模式，从树中查找数据
      const permission = findPermission(props.permissionTree, props.permissionId)
      if (permission) {
        Object.assign(formData, {
          parentId: permission.parentId,
          name: permission.name,
          code: permission.code || '',
          type: permission.type,
          path: permission.path || '',
          component: permission.component || '',
          icon: permission.icon || '',
          sort: permission.sort,
          visible: permission.visible,
          status: permission.status
        })
      }
    }
  }
})

// 递归查找权限
function findPermission(tree: PermissionVO[], id: number): PermissionVO | null {
  for (const item of tree) {
    if (item.id === id) return item
    if (item.children) {
      const found = findPermission(item.children, id)
      if (found) return found
    }
  }
  return null
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (props.permissionId) {
      await updatePermission(props.permissionId, formData)
      ElMessage.success('修改成功')
    } else {
      await addPermission(formData)
      ElMessage.success('新增成功')
    }
    
    visible.value = false
    emit('success')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

// 弹窗关闭
function handleClosed() {
  formRef.value?.resetFields()
  Object.assign(formData, {
    parentId: 0,
    name: '',
    code: '',
    type: 1,
    path: '',
    component: '',
    icon: '',
    sort: 0,
    visible: 1,
    status: 1
  })
}
</script>
