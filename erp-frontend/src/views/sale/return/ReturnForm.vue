<template>
  <el-drawer 
    v-model="visible" 
    :title="title" 
    size="900px"
    :close-on-click-modal="false"
    @open="handleOpen">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px"
      :disabled="isView">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="formData.customerId" placeholder="请选择客户" filterable style="width: 100%">
              <el-option v-for="item in customerList" :key="item.id" 
                         :label="item.customerName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="仓库" prop="warehouseId">
            <el-select v-model="formData.warehouseId" placeholder="请选择仓库" style="width: 100%">
              <el-option v-for="item in warehouseList" :key="item.id" 
                         :label="item.warehouseName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="退货日期" prop="returnDate">
            <el-date-picker v-model="formData.returnDate" type="date" 
                            placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="质量状态" prop="qualityStatus">
            <el-select v-model="formData.qualityStatus" placeholder="请选择" style="width: 100%">
              <el-option label="良品" :value="1" />
              <el-option label="次品" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="退货原因">
            <el-input v-model="formData.returnReason" placeholder="请输入退货原因" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="备注">
            <el-input v-model="formData.remark" placeholder="请输入备注" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 商品明细 -->
      <el-divider content-position="left">商品明细</el-divider>
      <el-button v-if="!isView" type="primary" link @click="handleAddItem" style="margin-bottom: 10px">
        <el-icon><Plus /></el-icon> 添加商品
      </el-button>
      <el-table :data="formData.items" border>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row, $index }">
            <el-select v-if="!isView" v-model="row.goodsId" placeholder="选择商品" filterable 
                       @change="handleGoodsChange($index)" style="width: 100%">
              <el-option v-for="item in goodsList" :key="item.id" 
                         :label="`${item.goodsCode} - ${item.goodsName}`" :value="item.id" />
            </el-select>
            <span v-else>{{ row.goodsCode }} - {{ row.goodsName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column label="退货数量" width="120">
          <template #default="{ row, $index }">
            <el-input-number v-if="!isView" v-model="row.returnQty" :min="1" :precision="0" 
                             @change="calcAmount($index)" style="width: 100%" />
            <span v-else>{{ row.returnQty }}</span>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row, $index }">
            <el-input-number v-if="!isView" v-model="row.price" :min="0" :precision="2" 
                             @change="calcAmount($index)" style="width: 100%" />
            <span v-else>¥{{ row.price?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.amount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="退货原因" width="150">
          <template #default="{ row }">
            <el-input v-if="!isView" v-model="row.returnReason" placeholder="原因" />
            <span v-else>{{ row.returnReason }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="!isView" label="操作" width="80" align="center">
          <template #default="{ $index }">
            <el-button link type="danger" @click="handleRemoveItem($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="total-row">
        <span>合计金额：</span>
        <span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">{{ isView ? '关闭' : '取消' }}</el-button>
      <el-button v-if="!isView" type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { getReturnById, addReturn } from '@/api/sale/return'
import { getAllCustomers } from '@/api/base/customer'
import { getAllWarehouses } from '@/api/base/warehouse'
import { getAllGoods } from '@/api/base/goods'
import type { SaleReturnDTO, SaleReturnItemDTO } from '@/types/sale'
import type { BaseCustomer, BaseWarehouse, GoodsDetailVO } from '@/types/base'

interface ItemRow extends SaleReturnItemDTO {
  goodsCode?: string
  goodsName?: string
  spec?: string
  unitName?: string
  amount?: number
}

interface FormData extends Omit<SaleReturnDTO, 'items'> {
  items: ItemRow[]
}

const props = defineProps<{
  modelValue: boolean
  returnId?: number
  mode: 'add' | 'view'
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const title = computed(() => props.mode === 'add' ? '新增退货' : '查看退货')

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 下拉数据
const customerList = ref<BaseCustomer[]>([])
const warehouseList = ref<BaseWarehouse[]>([])
const goodsList = ref<GoodsDetailVO[]>([])

// 表单数据
const formData = ref<FormData>({
  customerId: undefined as unknown as number,
  warehouseId: undefined as unknown as number,
  returnDate: '',
  returnReason: '',
  qualityStatus: 1,
  remark: '',
  items: []
})

// 表单校验规则
const rules: FormRules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  returnDate: [{ required: true, message: '请选择退货日期', trigger: 'change' }]
}

// 计算合计金额
const totalAmount = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.amount || 0), 0)
})

// 加载下拉数据
async function loadSelectData() {
  try {
    const [customers, warehouses, goods] = await Promise.all([
      getAllCustomers(),
      getAllWarehouses(),
      getAllGoods()
    ])
    customerList.value = customers
    warehouseList.value = warehouses
    goodsList.value = goods
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

// 加载详情
async function loadDetail() {
  if (!props.returnId) return
  try {
    const detail = await getReturnById(props.returnId)
    formData.value = {
      customerId: detail.customerId,
      warehouseId: detail.warehouseId,
      returnDate: detail.returnDate,
      returnReason: detail.returnReason,
      qualityStatus: detail.qualityStatus,
      remark: detail.remark,
      items: detail.items.map(item => ({
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        returnQty: item.returnQty,
        price: item.price,
        amount: item.amount,
        returnReason: item.returnReason
      }))
    }
  } catch (error) {
    console.error('加载详情失败:', error)
  }
}

// 打开弹窗
async function handleOpen() {
  await loadSelectData()
  if (props.returnId) {
    await loadDetail()
  } else {
    formData.value = {
      customerId: undefined as unknown as number,
      warehouseId: undefined as unknown as number,
      returnDate: new Date().toISOString().split('T')[0],
      returnReason: '',
      qualityStatus: 1,
      remark: '',
      items: []
    }
  }
}

// 添加商品行
function handleAddItem() {
  formData.value.items.push({
    goodsId: undefined as unknown as number,
    returnQty: 1,
    price: 0,
    amount: 0
  })
}

// 删除商品行
function handleRemoveItem(index: number) {
  formData.value.items.splice(index, 1)
}

// 商品选择变化
function handleGoodsChange(index: number) {
  const item = formData.value.items[index]
  const goods = goodsList.value.find(g => g.id === item.goodsId)
  if (goods) {
    item.goodsCode = goods.goodsCode
    item.goodsName = goods.goodsName
    item.spec = goods.spec
    item.unitName = goods.unitName
    item.price = goods.salePrice || 0
    calcAmount(index)
  }
}

// 计算金额
function calcAmount(index: number) {
  const item = formData.value.items[index]
  item.amount = (item.returnQty || 0) * (item.price || 0)
}

// 提交
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  
  if (formData.value.items.length === 0) {
    ElMessage.warning('请添加商品明细')
    return
  }

  submitting.value = true
  try {
    const data: SaleReturnDTO = {
      customerId: formData.value.customerId,
      warehouseId: formData.value.warehouseId,
      returnDate: formData.value.returnDate,
      returnReason: formData.value.returnReason,
      qualityStatus: formData.value.qualityStatus,
      remark: formData.value.remark,
      items: formData.value.items.map(item => ({
        goodsId: item.goodsId,
        returnQty: item.returnQty,
        price: item.price,
        returnReason: item.returnReason
      }))
    }

    await addReturn(data)
    ElMessage.success('保存成功')
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.total-row {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 16px;
  font-size: 14px;
  
  .total-amount {
    font-size: 18px;
    font-weight: bold;
    color: #f56c6c;
    margin-left: 8px;
  }
}
</style>
