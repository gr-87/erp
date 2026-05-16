<template>
  <el-dialog :model-value="visible" @update:model-value="$emit('update:visible', $event)" title="新增收款单" width="900px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="form.customerId" placeholder="请选择客户" filterable style="width: 100%" @change="handleCustomerChange">
              <el-option v-for="item in customerList" :key="item.id" :label="item.customerName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="收款日期" prop="receiptDate">
            <el-date-picker v-model="form.receiptDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="收款方式">
            <el-select v-model="form.receiptMethod" placeholder="请选择" style="width: 100%">
              <el-option label="银行转账" :value="1" />
              <el-option label="现金" :value="2" />
              <el-option label="支票" :value="3" />
              <el-option label="微信" :value="4" />
              <el-option label="支付宝" :value="5" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="收款账户">
            <el-input v-model="form.bankAccount" placeholder="请输入收款账户" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <el-divider content-position="left">选择待收账款</el-divider>
      <el-table :data="unreceivedList" border stripe max-height="300" v-loading="loadingUnreceived">
        <el-table-column prop="receivableNo" label="应收单号" width="160" />
        <el-table-column prop="billNo" label="来源单号" width="160" />
        <el-table-column prop="billDate" label="单据日期" width="110" />
        <el-table-column prop="receivableAmount" label="应收金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.receivableAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="unreceiveAmount" label="未收金额" width="120" align="right">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.unreceiveAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="本次收款" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.thisReceiptAmount" :min="0" :max="row.unreceiveAmount" :precision="2" size="small" controls-position="right" style="width: 120px" />
          </template>
        </el-table-column>
      </el-table>

      <el-row class="summary-row">
        <el-col :span="12"><span>已选 {{ selectedCount }} 笔</span></el-col>
        <el-col :span="12" style="text-align: right">
          <span>本次收款合计：</span>
          <span class="total-amount">¥{{ totalReceiptAmount.toFixed(2) }}</span>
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
import { getUnreceivedByCustomer, createReceipt } from '@/api/finance/receivable'
import { getCustomerList } from '@/api/base/customer'
import type { ReceiptDTO, Receivable } from '@/types/finance'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits(['update:visible', 'success'])

const formRef = ref<FormInstance>()
const submitting = ref(false)
const loadingUnreceived = ref(false)
const customerList = ref<any[]>([])
const unreceivedList = ref<(Receivable & { thisReceiptAmount: number })[]>([])

const form = reactive<ReceiptDTO>({
  customerId: undefined as any,
  receiptDate: new Date().toISOString().slice(0, 10),
  totalAmount: 0,
  receiptMethod: 1,
  bankAccount: '',
  remark: '',
  items: []
})

const rules: FormRules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  receiptDate: [{ required: true, message: '请选择收款日期', trigger: 'change' }]
}

const selectedCount = computed(() => unreceivedList.value.filter(item => item.thisReceiptAmount > 0).length)
const totalReceiptAmount = computed(() => unreceivedList.value.reduce((sum, item) => sum + (item.thisReceiptAmount || 0), 0))

watch(() => props.visible, (val) => { if (val) { loadCustomers(); resetForm() } })

const loadCustomers = async () => {
  try {
    const res = await getCustomerList({ pageNum: 1, pageSize: 1000 })
    customerList.value = res.list || []
  } catch (error) {
    console.error('获取客户列表失败', error)
  }
}

const handleCustomerChange = async (customerId: number) => {
  if (!customerId) { unreceivedList.value = []; return }
  loadingUnreceived.value = true
  try {
    const res = await getUnreceivedByCustomer(customerId)
    unreceivedList.value = (res.data || []).map((item: Receivable) => ({ ...item, thisReceiptAmount: 0 }))
  } finally { loadingUnreceived.value = false }
}

const resetForm = () => {
  form.customerId = undefined as any
  form.receiptDate = new Date().toISOString().slice(0, 10)
  form.receiptMethod = 1; form.bankAccount = ''; form.remark = ''
  unreceivedList.value = []
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  const items = unreceivedList.value.filter(item => item.thisReceiptAmount > 0).map(item => ({
    receivableId: item.id, thisReceiptAmount: item.thisReceiptAmount
  }))
  if (items.length === 0) { ElMessage.warning('请至少选择一笔待收账款'); return }
  submitting.value = true
  try {
    await createReceipt({ ...form, totalAmount: totalReceiptAmount.value, items })
    ElMessage.success('收款单创建成功')
    emit('update:visible', false); emit('success')
  } finally { submitting.value = false }
}
</script>

<style scoped lang="scss">
.text-danger { color: #f56c6c; }
.summary-row { margin-top: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px; }
.total-amount { font-size: 18px; font-weight: 600; color: #67c23a; }
</style>
