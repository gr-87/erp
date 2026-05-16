<template>
  <el-dialog :model-value="visible" @update:model-value="$emit('update:visible', $event)" :title="mode === 'add' ? '新增费用单' : '费用单详情'" width="600px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" :disabled="mode === 'view'">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="费用类型" prop="expenseTypeId">
            <el-select v-model="form.expenseTypeId" placeholder="请选择" style="width: 100%">
              <el-option v-for="item in expenseTypeList" :key="item.id" :label="item.typeName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="费用日期" prop="expenseDate">
            <el-date-picker v-model="form.expenseDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="费用金额" prop="amount">
            <el-input-number v-model="form.amount" :min="0" :precision="2" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="支付方式">
            <el-select v-model="form.paymentMethod" placeholder="请选择" style="width: 100%">
              <el-option label="银行转账" :value="1" />
              <el-option label="现金" :value="2" />
              <el-option label="支票" :value="3" />
              <el-option label="微信" :value="4" />
              <el-option label="支付宝" :value="5" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="费用说明" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入费用说明" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <template v-if="mode === 'view' && detail">
        <el-divider />
        <el-descriptions :column="2" border>
          <el-descriptions-item label="费用单号">{{ detail.expenseNo }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ detail.applicantName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detail.status)">{{ getStatusText(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="审核人" v-if="detail.auditUserName">{{ detail.auditUserName }}</el-descriptions-item>
          <el-descriptions-item label="审核时间" v-if="detail.auditTime">{{ detail.auditTime }}</el-descriptions-item>
          <el-descriptions-item label="审核备注" v-if="detail.auditRemark" :span="2">{{ detail.auditRemark }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-form>

    <template #footer v-if="mode === 'add'">
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getExpenseTypes, getExpenseDetail, createExpense } from '@/api/finance/expense'
import type { ExpenseDTO, Expense, ExpenseType } from '@/types/finance'

const props = defineProps<{ visible: boolean; expenseId?: number; mode: 'add' | 'view' }>()
const emit = defineEmits(['update:visible', 'success'])

const formRef = ref<FormInstance>()
const submitting = ref(false)
const expenseTypeList = ref<ExpenseType[]>([])
const detail = ref<Expense>()

const form = reactive<ExpenseDTO>({
  expenseTypeId: undefined as any,
  expenseDate: new Date().toISOString().slice(0, 10),
  amount: 0,
  paymentMethod: 1,
  description: '',
  remark: ''
})

const rules: FormRules = {
  expenseTypeId: [{ required: true, message: '请选择费用类型', trigger: 'change' }],
  expenseDate: [{ required: true, message: '请选择费用日期', trigger: 'change' }],
  amount: [{ required: true, message: '请输入费用金额', trigger: 'blur' }],
  description: [{ required: true, message: '请输入费用说明', trigger: 'blur' }]
}

watch(() => props.visible, async (val) => {
  if (val) {
    loadExpenseTypes()
    if (props.mode === 'view' && props.expenseId) {
      await loadDetail()
    } else {
      resetForm()
    }
  }
})

const loadExpenseTypes = async () => {
  try { const res = await getExpenseTypes(); expenseTypeList.value = res.data || [] } catch (e) { console.error(e) }
}

const loadDetail = async () => {
  try {
    const res = await getExpenseDetail(props.expenseId!)
    detail.value = res.data
    Object.assign(form, {
      expenseTypeId: res.data.expenseTypeId,
      expenseDate: res.data.expenseDate,
      amount: res.data.amount,
      paymentMethod: res.data.paymentMethod,
      description: res.data.description,
      remark: res.data.remark
    })
  } catch (e) { console.error(e) }
}

const resetForm = () => {
  form.expenseTypeId = undefined as any
  form.expenseDate = new Date().toISOString().slice(0, 10)
  form.amount = 0; form.paymentMethod = 1; form.description = ''; form.remark = ''
  detail.value = undefined
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    await createExpense(form)
    ElMessage.success('费用单创建成功')
    emit('update:visible', false); emit('success')
  } finally { submitting.value = false }
}

const getStatusType = (status: number) => ({ 0: 'warning', 1: 'primary', 2: 'danger', 3: 'success' }[status] || 'info')
const getStatusText = (status: number) => ({ 0: '待审核', 1: '已审核', 2: '已驳回', 3: '已支付' }[status] || '未知')
</script>
