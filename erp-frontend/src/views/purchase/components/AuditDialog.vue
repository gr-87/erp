<template>
  <el-dialog v-model="visible" :title="title" width="500px" :close-on-click-modal="false">
    <el-form :model="formData" label-width="80px">
      <el-form-item label="审核结果">
        <el-radio-group v-model="formData.approved">
          <el-radio :value="true">通过</el-radio>
          <el-radio :value="false">驳回</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="审核意见">
        <el-input v-model="formData.remark" type="textarea" :rows="4" 
                  placeholder="请输入审核意见" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

interface Props {
  modelValue: boolean
  title?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: '审核'
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)

const formData = ref({
  approved: true,
  remark: ''
})

// 监听弹窗打开，重置表单
watch(visible, (val) => {
  if (val) {
    formData.value = {
      approved: true,
      remark: ''
    }
  }
})

function handleClose() {
  visible.value = false
}

function handleConfirm() {
  emit('confirm', formData.value.approved, formData.value.remark)
}
</script>
