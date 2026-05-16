<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="unitData ? '编辑单位' : '新增单位'" 
    width="450px"
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px">
      <el-form-item label="单位名称" prop="unitName">
        <el-input v-model="formData.unitName" placeholder="请输入单位名称" maxlength="20" />
      </el-form-item>
      <el-form-item label="单位符号" prop="unitSymbol">
        <el-input v-model="formData.unitSymbol" placeholder="请输入单位符号" maxlength="10" />
      </el-form-item>
      <el-form-item label="换算比例" prop="rate">
        <el-input-number 
          v-model="formData.rate" 
          :min="0.0001" 
          :precision="4" 
          :step="0.1"
          style="width: 100%" />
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
import { ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { addUnit, updateUnit } from '@/api/base/unit'
import type { UnitDTO, UnitVO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  unitData?: UnitVO
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
const formData = ref<UnitDTO>({
  unitName: '',
  unitSymbol: '',
  rate: 1,
  status: 1
})

// 表单校验规则
const rules: FormRules = {
  unitName: [
    { required: true, message: '请输入单位名称', trigger: 'blur' }
  ]
}

// 监听弹窗打开
watch(() => props.modelValue, (val) => {
  if (val) {
    formRef.value?.resetFields()
    if (props.unitData) {
      // 编辑模式
      formData.value = {
        unitName: props.unitData.unitName,
        unitSymbol: props.unitData.unitSymbol,
        rate: props.unitData.rate,
        status: props.unitData.status
      }
    } else {
      // 新增模式
      formData.value = {
        unitName: '',
        unitSymbol: '',
        rate: 1,
        status: 1
      }
    }
  }
})

// 关闭弹窗
function handleClose() {
  formRef.value?.resetFields()
}

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (props.unitData) {
      await updateUnit(props.unitData.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await addUnit(formData.value)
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
