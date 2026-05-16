<template>
  <el-dialog v-model="visible" title="交班" width="500px">
    <el-descriptions :column="2" border v-if="shiftData">
      <el-descriptions-item label="班次号">{{ shiftData.shiftNo }}</el-descriptions-item>
      <el-descriptions-item label="门店">{{ shiftData.warehouseName }}</el-descriptions-item>
      <el-descriptions-item label="收银员">{{ shiftData.cashierName }}</el-descriptions-item>
      <el-descriptions-item label="开始时间">{{ shiftData.startTime }}</el-descriptions-item>
      <el-descriptions-item label="销售金额">¥{{ shiftData.saleAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="销售笔数">{{ shiftData.saleCount }}</el-descriptions-item>
      <el-descriptions-item label="退货金额">¥{{ shiftData.returnAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="退货笔数">{{ shiftData.returnCount }}</el-descriptions-item>
      <el-descriptions-item label="现金收款">¥{{ shiftData.cashAmount?.toFixed(2) }}</el-descriptions-item>
      <el-descriptions-item label="期初金额">¥{{ shiftData.openingAmount?.toFixed(2) }}</el-descriptions-item>
    </el-descriptions>
    
    <el-divider />
    
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="实际现金" prop="actualAmount">
        <el-input-number v-model="formData.actualAmount" :min="0" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="差异金额">
        <span :class="getDiffClass(difference)">
          {{ difference > 0 ? '+' : '' }}{{ difference.toFixed(2) }}
        </span>
        <span class="diff-hint" v-if="difference !== 0">
          ({{ difference > 0 ? '多' : '少' }}{{ Math.abs(difference).toFixed(2) }}元)
        </span>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入" />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">确认交班</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { endShift } from '@/api/pos/shift'
import type { ShiftVO, ShiftDTO } from '@/types/pos'

const emit = defineEmits(['success'])

const visible = ref(false)
const submitting = ref(false)
const formRef = ref()
const shiftData = ref<ShiftVO | null>(null)

const formData = reactive<ShiftDTO>({
  warehouseId: 0,
  actualAmount: 0,
  remark: ''
})

const rules = {
  actualAmount: [{ required: true, message: '请输入实际现金', trigger: 'blur' }]
}

const expectedCash = computed(() => {
  if (!shiftData.value) return 0
  return (shiftData.value.openingAmount || 0) + (shiftData.value.cashAmount || 0)
})

const difference = computed(() => {
  return (formData.actualAmount || 0) - expectedCash.value
})

const getDiffClass = (diff: number) => {
  if (diff > 0) return 'text-success'
  if (diff < 0) return 'text-danger'
  return ''
}

const open = (shift: ShiftVO) => {
  shiftData.value = shift
  formData.warehouseId = shift.warehouseId
  formData.actualAmount = expectedCash.value
  formData.remark = ''
  visible.value = true
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  submitting.value = true
  try {
    await endShift(shiftData.value!.id, formData)
    ElMessage.success('交班成功')
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>

<style scoped>
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
.diff-hint {
  margin-left: 8px;
  color: #909399;
  font-size: 12px;
}
</style>
