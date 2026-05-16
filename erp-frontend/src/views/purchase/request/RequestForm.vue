<template>
  <el-drawer 
    v-model="visible" 
    :title="title" 
    size="900px"
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px"
      :disabled="isView">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="申请日期" prop="requestDate">
            <el-date-picker v-model="formData.requestDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="期望到货">
            <el-date-picker v-model="formData.expectDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <!-- 商品明细 -->
      <el-divider content-position="left">商品明细</el-divider>
      
      <div class="items-toolbar" v-if="!isView">
        <el-button type="primary" @click="handleAddItem">
          <el-icon><Plus /></el-icon> 添加商品
        </el-button>
      </div>

      <el-table :data="formData.items" border style="margin-top: 10px">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="goodsName" label="商品" min-width="200">
          <template #default="{ row, $index }">
            <template v-if="isView">
              <div>{{ row.goodsCode }} - {{ row.goodsName }}</div>
              <div class="text-muted">{{ row.spec }}</div>
            </template>
            <el-select v-else v-model="row.goodsId" placeholder="选择商品" filterable 
                       @change="(val: number) => handleGoodsChange(val, $index)" style="width: 100%">
              <el-option v-for="item in goodsList" :key="item.id" 
                         :label="`${item.goodsCode} - ${item.goodsName}`" :value="item.id">
                <span>{{ item.goodsCode }} - {{ item.goodsName }}</span>
                <span class="text-muted" style="margin-left: 10px">{{ item.spec }}</span>
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column prop="requestQty" label="数量" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.requestQty" :min="0.01" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcAmount(row)" />
            <span v-else>{{ row.requestQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="referencePrice" label="参考单价" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.referencePrice" :min="0" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcAmount(row)" />
            <span v-else>¥{{ row.referencePrice?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ (row.amount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center" v-if="!isView">
          <template #default="{ $index }">
            <el-button link type="danger" @click="handleRemoveItem($index)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 合计 -->
      <div class="summary-row">
        <span>合计数量: <strong>{{ totalQty }}</strong></span>
        <span>合计金额: <strong class="text-primary">¥{{ totalAmount.toFixed(2) }}</strong></span>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" v-if="!isView" @click="handleSubmit" :loading="submitting">
        保存
      </el-button>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { getRequestById, addRequest, updateRequest } from '@/api/purchase/request'
import { getGoodsList } from '@/api/base/goods'
import type { PurRequestDTO, PurRequestItemDTO } from '@/types/purchase'
import type { GoodsDetailVO } from '@/types/base'

interface Props {
  modelValue: boolean
  requestId?: number
  mode: 'add' | 'edit' | 'view'
}

interface ItemForm extends PurRequestItemDTO {
  goodsCode?: string
  goodsName?: string
  spec?: string
  unitName?: string
  amount?: number
}

const props = defineProps<Props>()
const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const title = computed(() => {
  const titles = { add: '新增采购申请', edit: '编辑采购申请', view: '查看采购申请' }
  return titles[props.mode]
})

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
const formData = ref<PurRequestDTO & { items: ItemForm[] }>({
  requestDate: '',
  expectDate: '',
  remark: '',
  items: []
})

// 商品列表
const goodsList = ref<GoodsDetailVO[]>([])

// 表单校验规则
const rules: FormRules = {
  requestDate: [{ required: true, message: '请选择申请日期', trigger: 'change' }]
}

// 计算合计
const totalQty = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.requestQty || 0), 0)
})

const totalAmount = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.amount || 0), 0)
})

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    await loadGoodsList()
    if (props.requestId) {
      await loadRequestData()
    } else {
      resetForm()
    }
  }
})

// 加载商品列表
async function loadGoodsList() {
  try {
    const res = await getGoodsList({ pageNum: 1, pageSize: 1000, status: 1 })
    goodsList.value = res.list as unknown as GoodsDetailVO[]
  } catch (error) {
    console.error('加载商品列表失败:', error)
  }
}

// 加载申请数据
async function loadRequestData() {
  if (!props.requestId) return
  try {
    const data = await getRequestById(props.requestId)
    formData.value = {
      requestDate: data.requestDate,
      expectDate: data.expectDate,
      remark: data.remark,
      items: data.items.map(item => ({
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        requestQty: item.requestQty,
        referencePrice: item.referencePrice,
        amount: item.amount,
        remark: item.remark
      }))
    }
  } catch (error) {
    console.error('加载申请数据失败:', error)
  }
}

// 重置表单
function resetForm() {
  formData.value = {
    requestDate: new Date().toISOString().split('T')[0],
    expectDate: '',
    remark: '',
    items: []
  }
}

// 添加商品行
function handleAddItem() {
  formData.value.items.push({
    goodsId: undefined as unknown as number,
    requestQty: 1,
    referencePrice: 0,
    amount: 0
  })
}

// 删除商品行
function handleRemoveItem(index: number) {
  formData.value.items.splice(index, 1)
}

// 商品选择变化
function handleGoodsChange(goodsId: number, index: number) {
  const goods = goodsList.value.find(g => g.id === goodsId)
  if (goods) {
    const item = formData.value.items[index]
    item.goodsCode = goods.goodsCode
    item.goodsName = goods.goodsName
    item.spec = goods.spec
    item.unitName = goods.unitName
    item.referencePrice = goods.costPrice || 0
    calcAmount(item)
  }
}

// 计算金额
function calcAmount(item: ItemForm) {
  item.amount = (item.requestQty || 0) * (item.referencePrice || 0)
}

// 关闭弹窗
function handleClose() {
  visible.value = false
  formRef.value?.resetFields()
}

// 提交表单
async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate()
  
  if (formData.value.items.length === 0) {
    ElMessage.warning('请添加商品明细')
    return
  }
  
  const invalidItem = formData.value.items.find(item => !item.goodsId)
  if (invalidItem) {
    ElMessage.warning('请选择商品')
    return
  }
  
  submitting.value = true
  try {
    const submitData: PurRequestDTO = {
      requestDate: formData.value.requestDate,
      expectDate: formData.value.expectDate,
      remark: formData.value.remark,
      items: formData.value.items.map(item => ({
        goodsId: item.goodsId,
        requestQty: item.requestQty,
        referencePrice: item.referencePrice,
        remark: item.remark
      }))
    }
    
    if (props.requestId) {
      await updateRequest(props.requestId, submitData)
      ElMessage.success('修改成功')
    } else {
      await addRequest(submitData)
      ElMessage.success('新增成功')
    }
    
    emit('success')
    handleClose()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.items-toolbar {
  margin-bottom: 10px;
}

.text-muted {
  color: #909399;
  font-size: 12px;
}

.text-primary {
  color: #409eff;
}

.summary-row {
  display: flex;
  justify-content: flex-end;
  gap: 30px;
  margin-top: 16px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 4px;
  
  strong {
    margin-left: 8px;
  }
}
</style>
