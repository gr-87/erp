<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="isEdit ? '编辑客户' : '新增客户'" 
    width="700px"
    align-center
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="客户编码" prop="customerCode">
            <el-input v-model="formData.customerCode" placeholder="留空自动生成" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户名称" prop="customerName">
            <el-input v-model="formData.customerName" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="简称" prop="shortName">
            <el-input v-model="formData.shortName" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户类型" prop="customerType">
            <el-select v-model="formData.customerType" placeholder="请选择" style="width: 100%">
              <el-option label="个人" :value="1" />
              <el-option label="企业" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系人" prop="contact">
            <el-input v-model="formData.contact" placeholder="请输入" />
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
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="formData.email" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="税号" prop="taxNo">
            <el-input v-model="formData.taxNo" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="地址" prop="address">
        <el-input v-model="formData.address" placeholder="请输入" />
      </el-form-item>
      <el-form-item label="发票抬头" prop="invoiceTitle">
        <el-input v-model="formData.invoiceTitle" placeholder="请输入" />
      </el-form-item>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="信用额度" prop="creditLimit">
            <el-input-number v-model="formData.creditLimit" :min="0" :precision="2" 
                             placeholder="请输入" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账期(天)" prop="paymentDays">
            <el-input-number v-model="formData.paymentDays" :min="0" :max="365" 
                             placeholder="请输入" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="等级" prop="level">
            <el-select v-model="formData.level" placeholder="请选择" style="width: 100%">
              <el-option label="潜在" :value="1" />
              <el-option label="普通" :value="2" />
              <el-option label="VIP" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择" style="width: 100%">
              <el-option label="正常" :value="1" />
              <el-option label="冻结" :value="0" />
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
import { addCustomer, updateCustomer } from '@/api/base/customer'
import type { BaseCustomer, CustomerDTO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  customerData?: BaseCustomer
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const isEdit = computed(() => !!props.customerData?.id)

const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = ref<CustomerDTO>({
  customerCode: '',
  customerName: '',
  shortName: '',
  customerType: 1,
  contact: '',
  phone: '',
  email: '',
  address: '',
  creditLimit: 0,
  paymentDays: 0,
  taxNo: '',
  invoiceTitle: '',
  level: 1,
  status: 1,
  remark: ''
})

const rules: FormRules = {
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }]
}

// 监听弹窗打开，初始化表单数据
watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.customerData) {
      formData.value = {
        customerCode: props.customerData.customerCode,
        customerName: props.customerData.customerName,
        shortName: props.customerData.shortName || '',
        customerType: props.customerData.customerType || 1,
        contact: props.customerData.contact || '',
        phone: props.customerData.phone || '',
        email: props.customerData.email || '',
        address: props.customerData.address || '',
        creditLimit: props.customerData.creditLimit || 0,
        paymentDays: props.customerData.paymentDays || 0,
        taxNo: props.customerData.taxNo || '',
        invoiceTitle: props.customerData.invoiceTitle || '',
        level: props.customerData.level || 1,
        status: props.customerData.status ?? 1,
        remark: props.customerData.remark || ''
      }
    } else {
      resetForm()
    }
  }
})

function resetForm() {
  formData.value = {
    customerCode: '',
    customerName: '',
    shortName: '',
    customerType: 1,
    contact: '',
    phone: '',
    email: '',
    address: '',
    creditLimit: 0,
    paymentDays: 0,
    taxNo: '',
    invoiceTitle: '',
    level: 1,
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
      await updateCustomer(props.customerData!.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await addCustomer(formData.value)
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
