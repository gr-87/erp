<template>
  <el-dialog v-model="visible" title="转采购订单" width="500px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="供应商" prop="supplierId">
        <el-select v-model="formData.supplierId" placeholder="请选择供应商" filterable style="width: 100%">
          <el-option v-for="item in supplierList" :key="item.id" 
                     :label="item.supplierName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="收货仓库" prop="warehouseId">
        <el-select v-model="formData.warehouseId" placeholder="请选择仓库" clearable style="width: 100%">
          <el-option v-for="item in warehouseList" :key="item.id" 
                     :label="item.warehouseName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单日期" prop="orderDate">
        <el-date-picker v-model="formData.orderDate" type="date" placeholder="选择日期"
                        value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="预计到货">
        <el-date-picker v-model="formData.expectDate" type="date" placeholder="选择日期"
                        value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { convertToOrder } from '@/api/purchase/request'
import { getAllSuppliers } from '@/api/base/supplier'
import { getAllWarehouses } from '@/api/base/warehouse'
import type { BaseSupplier, BaseWarehouse } from '@/types/base'

interface Props {
  modelValue: boolean
  requestId?: number
}

const props = defineProps<Props>()
const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
const formData = ref({
  supplierId: undefined as number | undefined,
  warehouseId: undefined as number | undefined,
  orderDate: '',
  expectDate: ''
})

// 下拉数据
const supplierList = ref<BaseSupplier[]>([])
const warehouseList = ref<BaseWarehouse[]>([])

// 表单校验规则
const rules: FormRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  orderDate: [{ required: true, message: '请选择订单日期', trigger: 'change' }]
}

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    await loadBaseData()
    resetForm()
  }
})

// 加载基础数据
async function loadBaseData() {
  try {
    const [suppliers, warehouses] = await Promise.all([
      getAllSuppliers(),
      getAllWarehouses()
    ])
    supplierList.value = suppliers
    warehouseList.value = warehouses
  } catch (error) {
    console.error('加载基础数据失败:', error)
  }
}

// 重置表单
function resetForm() {
  formData.value = {
    supplierId: undefined,
    warehouseId: undefined,
    orderDate: new Date().toISOString().split('T')[0],
    expectDate: ''
  }
}

// 提交
async function handleSubmit() {
  if (!formRef.value || !props.requestId) return
  
  await formRef.value.validate()
  
  submitting.value = true
  try {
    await convertToOrder(
      props.requestId, 
      formData.value.supplierId!, 
      formData.value.warehouseId!, 
      formData.value.expectDate
    )
    ElMessage.success('转订单成功')
    emit('success')
    visible.value = false
  } finally {
    submitting.value = false
  }
}
</script>
