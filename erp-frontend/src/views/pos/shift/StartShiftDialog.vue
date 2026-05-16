<template>
  <el-dialog v-model="visible" title="开班" width="400px">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
      <el-form-item label="门店" prop="warehouseId">
        <el-select v-model="formData.warehouseId" placeholder="请选择" style="width: 100%">
          <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="期初金额" prop="openingAmount">
        <el-input-number v-model="formData.openingAmount" :min="0" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { startShift } from '@/api/pos/shift'
import { getWarehouseList } from '@/api/base/warehouse'
import type { ShiftDTO } from '@/types/pos'

const emit = defineEmits(['success'])

const visible = ref(false)
const submitting = ref(false)
const formRef = ref()
const warehouseList = ref<any[]>([])

const formData = reactive<ShiftDTO>({
  warehouseId: undefined as any,
  openingAmount: 0,
  remark: ''
})

const rules = {
  warehouseId: [{ required: true, message: '请选择门店', trigger: 'change' }],
  openingAmount: [{ required: true, message: '请输入期初金额', trigger: 'blur' }]
}

const loadWarehouseList = async () => {
  const res = await getWarehouseList()
  warehouseList.value = res || []
}

const open = () => {
  formData.warehouseId = undefined as any
  formData.openingAmount = 0
  formData.remark = ''
  loadWarehouseList()
  visible.value = true
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  submitting.value = true
  try {
    await startShift(formData)
    ElMessage.success('开班成功')
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
