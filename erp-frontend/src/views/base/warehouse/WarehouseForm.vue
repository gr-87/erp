<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="isEdit ? '编辑仓库' : '新增仓库'" 
    width="550px"
    align-center
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="仓库编码" prop="warehouseCode">
        <el-input v-model="formData.warehouseCode" placeholder="留空自动生成" />
      </el-form-item>
      <el-form-item label="仓库名称" prop="warehouseName">
        <el-input v-model="formData.warehouseName" placeholder="请输入" />
      </el-form-item>
      <el-form-item label="仓库类型" prop="warehouseType">
        <el-select v-model="formData.warehouseType" placeholder="请选择" style="width: 100%">
          <el-option label="主仓" :value="1" />
          <el-option label="分仓" :value="2" />
          <el-option label="退货仓" :value="3" />
          <el-option label="次品仓" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="地址" prop="address">
        <el-input v-model="formData.address" placeholder="请输入" />
      </el-form-item>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="负责人" prop="manager">
            <el-input v-model="formData.manager" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="formData.phone" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="formData.sort" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择" style="width: 100%">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { addWarehouse, updateWarehouse } from '@/api/base/warehouse'
import type { BaseWarehouse, WarehouseDTO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  warehouseData?: BaseWarehouse
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const isEdit = computed(() => !!props.warehouseData?.id)

const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = ref<WarehouseDTO>({
  warehouseCode: '',
  warehouseName: '',
  warehouseType: 1,
  address: '',
  manager: '',
  phone: '',
  sort: 0,
  status: 1,
  remark: ''
})

const rules: FormRules = {
  warehouseName: [{ required: true, message: '请输入仓库名称', trigger: 'blur' }]
}

// 监听弹窗打开，初始化表单数据
watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.warehouseData) {
      formData.value = {
        warehouseCode: props.warehouseData.warehouseCode,
        warehouseName: props.warehouseData.warehouseName,
        warehouseType: props.warehouseData.warehouseType || 1,
        address: props.warehouseData.address || '',
        manager: props.warehouseData.manager || '',
        phone: props.warehouseData.phone || '',
        sort: props.warehouseData.sort || 0,
        status: props.warehouseData.status ?? 1,
        remark: props.warehouseData.remark || ''
      }
    } else {
      resetForm()
    }
  }
})

function resetForm() {
  formData.value = {
    warehouseCode: '',
    warehouseName: '',
    warehouseType: 1,
    address: '',
    manager: '',
    phone: '',
    sort: 0,
    status: 1,
    remark: ''
  }
  formRef.value?.resetFields()
}

function handleClose() {
  emit('update:modelValue', false)
  resetForm()
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value) {
      await updateWarehouse(props.warehouseData!.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await addWarehouse(formData.value)
      ElMessage.success('新增成功')
    }
    
    emit('success')
    handleClose()
  } catch (error: any) {
    if (error !== false) {
      console.error('提交失败:', error)
    }
  } finally {
    submitting.value = false
  }
}
</script>
