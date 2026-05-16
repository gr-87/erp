<template>
  <el-dialog v-model="visible" title="审核盘点单" width="400px">
    <el-form ref="formRef" :model="formData" label-width="80px">
      <el-form-item label="审核结果" prop="passed">
        <el-radio-group v-model="formData.passed">
          <el-radio :label="true">通过</el-radio>
          <el-radio :label="false">驳回</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="审核备注">
        <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入审核备注" />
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
import { auditInventory } from '@/api/wms/inventory'

const emit = defineEmits(['success'])

const visible = ref(false)
const submitting = ref(false)
const currentId = ref<number>(0)

const formData = reactive({
  passed: true,
  remark: ''
})

const open = (id: number) => {
  currentId.value = id
  formData.passed = true
  formData.remark = ''
  visible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await auditInventory(currentId.value, formData.passed, formData.remark)
    ElMessage.success('审核成功')
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>
