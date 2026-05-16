<template>
  <el-dialog :model-value="visible" @update:model-value="$emit('update:visible', $event)" title="新增付款单" width="900px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="供应商" prop="supplierId">
            <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable style="width: 100%" @change="handleSupplierChange">
              <el-option v-for="item in supplierList" :key="item.id" :label="item.supplierName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="付款日期" prop="paymentDate">
            <el-date-picker v-model="form.paymentDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="付款方式">
            <el-select v-model="form.paymentMethod" placeholder="请选择" style="width: 100%">
              <el-option label="银行转账" :value="1" />
              <el-option label="现金" :value="2" />
              <el-option label="支票" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="付款账户">
            <el-input v-model="form.bankAccount" placeholder="请输入付款账户" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <!-- 待付账款列表 -->
      <el-divider content-position="left">选择待付账款</el-divider>
      <el-table :data="unpaidList" border stripe max-height="300" v-loading="loadingUnpaid">
        <el-table-column type="selection" width="50" :selectable="() => true" />
        <el-table-column prop="payableNo" label="应付单号" width="160" />
        <el-table-column prop="billNo" label="来源单号" width="160" />
        <el-table-column prop="billDate" label="单据日期" width="110" />
        <el-table-column prop="payableAmount" label="应付金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.payableAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="unpaidAmount" label="未付金额" width="120" align="right">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.unpaidAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="本次付款" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.thisPayAmount" :min="0" :max="row.unpaidAmount" :precision="2" size="small" controls-position="right" style="width: 120px" />
          </template>
        </el-table-column>
      </el-table>

      <el-row class="summary-row">
        <el-col :span="12">
          <span>已选 {{ selectedCount }} 笔</span>
        </el-col>
        <el-col :span="12" style="text-align: right">
          <span>本次付款合计：</span>
          <span class="total-amount">¥{{ totalPayAmount.toFixed(2) }}</span>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getUnpaidBySupplier, createPayment } from '@/api/finance/payable'
import { getSupplierList } from '@/api/base/supplier'
import type { PaymentDTO, Payable } from '@/types/finance'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits(['update:visible', 'success'])

const formRef = ref<FormInstance>()
const submitting = ref(false)
const loadingUnpaid = ref(false)
const supplierList = ref<any[]>([])
const unpaidList = ref<(Payable & { thisPayAmount: number })[]>([])

const form = reactive<PaymentDTO>({
  supplierId: undefined as any,
  paymentDate: new Date().toISOString().slice(0, 10),
  totalAmount: 0,
  paymentMethod: 1,
  bankAccount: '',
  remark: '',
  items: []
})

const rules: FormRules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  paymentDate: [{ required: true, message: '请选择付款日期', trigger: 'change' }]
}

const selectedCount = computed(() => unpaidList.value.filter(item => item.thisPayAmount > 0).length)
const totalPayAmount = computed(() => unpaidList.value.reduce((sum, item) => sum + (item.thisPayAmount || 0), 0))

watch(() => props.visible, (val) => {
  if (val) {
    loadSuppliers()
    resetForm()
  }
})

const loadSuppliers = async () => {
  try {
    const res = await getSupplierList({ pageNum: 1, pageSize: 1000 })
    supplierList.value = res.list || []
  } catch (e) { console.error(e) }
}

const handleSupplierChange = async (supplierId: number) => {
  if (!supplierId) {
    unpaidList.value = []
    return
  }
  loadingUnpaid.value = true
  try {
    const res = await getUnpaidBySupplier(supplierId)
    unpaidList.value = (res.data || []).map((item: Payable) => ({ ...item, thisPayAmount: 0 }))
  } finally {
    loadingUnpaid.value = false
  }
}

const resetForm = () => {
  form.supplierId = undefined as any
  form.paymentDate = new Date().toISOString().slice(0, 10)
  form.paymentMethod = 1
  form.bankAccount = ''
  form.remark = ''
  unpaidList.value = []
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  const items = unpaidList.value.filter(item => item.thisPayAmount > 0).map(item => ({
    payableId: item.id,
    thisPayAmount: item.thisPayAmount
  }))
  if (items.length === 0) {
    ElMessage.warning('请至少选择一笔待付账款')
    return
  }
  submitting.value = true
  try {
    await createPayment({ ...form, totalAmount: totalPayAmount.value, items })
    ElMessage.success('付款单创建成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.text-danger { color: #f56c6c; }
.summary-row { margin-top: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px; }
.total-amount { font-size: 18px; font-weight: 600; color: #409eff; }
</style>
