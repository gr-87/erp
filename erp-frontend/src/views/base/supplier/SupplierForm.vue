<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="isEdit ? '编辑供应商' : '新增供应商'" 
    width="700px"
    align-center
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="供应商编码" prop="supplierCode">
            <el-input v-model="formData.supplierCode" placeholder="留空自动生成" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="供应商名称" prop="supplierName">
            <el-input v-model="formData.supplierName" placeholder="请输入" />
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
          <el-form-item label="联系人" prop="contact">
            <el-input v-model="formData.contact" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="formData.phone" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="formData.email" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="地址" prop="address">
        <el-input v-model="formData.address" placeholder="请输入" />
      </el-form-item>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="开户银行" prop="bankName">
            <el-input v-model="formData.bankName" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="银行账号" prop="bankAccount">
            <el-input v-model="formData.bankAccount" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="税号" prop="taxNo">
            <el-input v-model="formData.taxNo" placeholder="请输入" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="合作日期" prop="cooperationDate">
            <el-date-picker v-model="formData.cooperationDate" type="date" 
                            placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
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
              <el-option label="普通" :value="1" />
              <el-option label="优质" :value="2" />
              <el-option label="战略" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择" style="width: 100%">
              <el-option label="正常" :value="1" />
              <el-option label="冻结" :value="0" />
              <el-option label="黑名单" :value="2" />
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
import { addSupplier, updateSupplier } from '@/api/base/supplier'
import type { BaseSupplier, SupplierDTO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  supplierData?: BaseSupplier
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const isEdit = computed(() => !!props.supplierData?.id)

const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = ref<SupplierDTO>({
  supplierCode: '',
  supplierName: '',
  shortName: '',
  contact: '',
  phone: '',
  email: '',
  address: '',
  bankName: '',
  bankAccount: '',
  taxNo: '',
  cooperationDate: '',
  creditLimit: 0,
  paymentDays: 0,
  level: 1,
  status: 1,
  remark: ''
})

const rules: FormRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }]
}

// 监听弹窗打开，初始化表单数据
watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.supplierData) {
      formData.value = {
        supplierCode: props.supplierData.supplierCode,
        supplierName: props.supplierData.supplierName,
        shortName: props.supplierData.shortName || '',
        contact: props.supplierData.contact || '',
        phone: props.supplierData.phone || '',
        email: props.supplierData.email || '',
        address: props.supplierData.address || '',
        bankName: props.supplierData.bankName || '',
        bankAccount: props.supplierData.bankAccount || '',
        taxNo: props.supplierData.taxNo || '',
        cooperationDate: props.supplierData.cooperationDate || '',
        creditLimit: props.supplierData.creditLimit || 0,
        paymentDays: props.supplierData.paymentDays || 0,
        level: props.supplierData.level || 1,
        status: props.supplierData.status ?? 1,
        remark: props.supplierData.remark || ''
      }
    } else {
      resetForm()
    }
  }
})

function resetForm() {
  formData.value = {
    supplierCode: '',
    supplierName: '',
    shortName: '',
    contact: '',
    phone: '',
    email: '',
    address: '',
    bankName: '',
    bankAccount: '',
    taxNo: '',
    cooperationDate: '',
    creditLimit: 0,
    paymentDays: 0,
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
      await updateSupplier(props.supplierData!.id, formData.value)
      ElMessage.success('修改成功')
    } else {
      await addSupplier(formData.value)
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
