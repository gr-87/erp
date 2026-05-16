<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="categoryId ? '编辑分类' : '新增分类'" 
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px"
      v-loading="loading">
      <el-form-item label="上级分类">
        <el-tree-select
          v-model="formData.parentId"
          :data="treeData"
          :props="{ label: 'categoryName', value: 'id', children: 'children' }"
          placeholder="请选择上级分类"
          check-strictly
          clearable
          style="width: 100%"
          :disabled="!!categoryId" />
      </el-form-item>
      <el-form-item label="分类名称" prop="categoryName">
        <el-input v-model="formData.categoryName" placeholder="请输入分类名称" maxlength="50" />
      </el-form-item>
      <el-form-item label="分类编码" prop="categoryCode">
        <el-input v-model="formData.categoryCode" placeholder="请输入分类编码" maxlength="50" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="999" style="width: 100%" />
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
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { addCategory, updateCategory } from '@/api/base/category'
import type { CategoryDTO, CategoryTreeVO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  categoryId?: number
  parentId?: number
  categoryTree: CategoryTreeVO[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)

// 表单数据
const formData = ref<CategoryDTO>({
  parentId: 0,
  categoryName: '',
  categoryCode: '',
  sort: 0,
  status: 1
})

// 表单校验规则
const rules: FormRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

// 树形数据（添加顶级选项）
const treeData = computed(() => {
  return [
    { id: 0, categoryName: '顶级分类', children: props.categoryTree }
  ]
})

// 监听弹窗打开
watch(() => props.modelValue, async (val) => {
  if (val) {
    formRef.value?.resetFields()
    if (props.categoryId) {
      // 编辑模式：从树中查找数据
      loading.value = true
      try {
        const category = findCategoryById(props.categoryTree, props.categoryId)
        if (category) {
          formData.value = {
            parentId: category.parentId,
            categoryName: category.categoryName,
            categoryCode: category.categoryCode,
            sort: category.sort,
            status: category.status
          }
        }
      } finally {
        loading.value = false
      }
    } else {
      // 新增模式
      formData.value = {
        parentId: props.parentId || 0,
        categoryName: '',
        categoryCode: '',
        sort: 0,
        status: 1
      }
    }
  }
})

// 递归查找分类
function findCategoryById(tree: CategoryTreeVO[], id: number): CategoryTreeVO | null {
  for (const item of tree) {
    if (item.id === id) {
      return item
    }
    if (item.children?.length) {
      const found = findCategoryById(item.children, id)
      if (found) return found
    }
  }
  return null
}

// 关闭弹窗
function handleClose() {
  formRef.value?.resetFields()
}

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (props.categoryId) {
      await updateCategory(props.categoryId, formData.value)
      ElMessage.success('修改成功')
    } else {
      await addCategory(formData.value)
      ElMessage.success('新增成功')
    }
    
    emit('update:modelValue', false)
    emit('success')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>
