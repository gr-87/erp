<template>
  <el-dialog 
    v-model="visible" 
    width="500px"
    :close-on-click-modal="false"
    @closed="handleClosed">
    <template #header>
      <div class="dialog-header">
        <span class="dialog-title">{{ deptId ? '编辑部门' : '新增部门' }}</span>
      </div>
    </template>
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="上级部门" prop="parentId">
        <el-tree-select
          v-model="formData.parentId"
          :data="treeOptions"
          :props="{ label: 'deptName', value: 'id', children: 'children' }"
          placeholder="请选择上级部门"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="部门名称" prop="deptName">
        <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
      </el-form-item>
      <el-form-item label="部门编码" prop="deptCode">
        <el-input v-model="formData.deptCode" placeholder="请输入部门编码" />
      </el-form-item>
      <el-form-item label="负责人" prop="leader">
        <el-input v-model="formData.leader" placeholder="请输入负责人" />
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入联系电话" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" :max="999" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { addDept, updateDept } from '@/api/system/dept'
import type { DeptVO, DeptDTO } from '@/types/system'

const props = defineProps<{
  deptId?: number
  parentId?: number
  deptTree: DeptVO[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'success'): void
}>()

const visible = defineModel<boolean>({ default: false })

const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = reactive<DeptDTO>({
  parentId: 0,
  deptName: '',
  deptCode: '',
  leader: '',
  phone: '',
  sort: 0,
  status: 1
})

const rules: FormRules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

// 树形选项
const treeOptions = computed(() => {
  return [
    { id: 0, deptName: '顶级部门', children: props.deptTree }
  ]
})

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    formData.parentId = props.parentId || 0
    if (props.deptId) {
      const dept = findDept(props.deptTree, props.deptId)
      if (dept) {
        Object.assign(formData, {
          parentId: dept.parentId,
          deptName: dept.deptName,
          deptCode: dept.deptCode || '',
          leader: dept.leader || '',
          phone: dept.phone || '',
          sort: dept.sort,
          status: dept.status
        })
      }
    }
  }
})

// 递归查找部门
function findDept(tree: DeptVO[], id: number): DeptVO | null {
  for (const item of tree) {
    if (item.id === id) return item
    if (item.children) {
      const found = findDept(item.children, id)
      if (found) return found
    }
  }
  return null
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (props.deptId) {
      await updateDept(props.deptId, formData)
      ElMessage.success('修改成功')
    } else {
      await addDept(formData)
      ElMessage.success('新增成功')
    }
    
    visible.value = false
    emit('success')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

// 弹窗关闭
function handleClosed() {
  formRef.value?.resetFields()
  Object.assign(formData, {
    parentId: 0,
    deptName: '',
    deptCode: '',
    leader: '',
    phone: '',
    sort: 0,
    status: 1
  })
}
</script>

<style scoped>
:deep(.el-dialog__header) {
  background: #fff !important;
  background-color: #fff !important;
  padding: 20px 20px 10px;
  margin: 0;
  border-bottom: 1px solid #e4e7ed;
}

:deep(.el-dialog__headerbtn) {
  top: 20px;
}

.dialog-header {
  display: flex;
  align-items: center;
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  position: relative;
  padding-left: 12px;
}

.dialog-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border-radius: 2px;
}
</style>
