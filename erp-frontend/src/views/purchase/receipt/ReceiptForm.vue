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
          <el-form-item label="采购订单" prop="orderId">
            <el-select v-model="formData.orderId" placeholder="请选择采购订单" filterable 
                       @change="handleOrderChange" style="width: 100%">
              <el-option v-for="item in pendingOrders" :key="item.id" 
                         :label="`${item.orderNo} - ${item.supplierName}`" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入库日期" prop="receiptDate">
            <el-date-picker v-model="formData.receiptDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="入库仓库" prop="warehouseId">
            <el-select v-model="formData.warehouseId" placeholder="请选择仓库" style="width: 100%">
              <el-option v-for="item in warehouseList" :key="item.id" 
                         :label="item.warehouseName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="供应商">
            <el-input :value="selectedOrder?.supplierName" disabled />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <!-- 入库明细 -->
      <el-divider content-position="left">入库明细</el-divider>

      <el-table :data="formData.items" border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="goodsName" label="商品" min-width="200">
          <template #default="{ row }">
            <div>{{ row.goodsCode }} - {{ row.goodsName }}</div>
            <div class="text-muted">{{ row.spec }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column prop="orderQty" label="订购数量" width="100" align="right" />
        <el-table-column prop="receivedQty" label="已入库" width="90" align="right" />
        <el-table-column prop="remainQty" label="剩余" width="90" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-warning': row.remainQty > 0 }">{{ row.remainQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="receiptQty" label="本次入库" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.receiptQty" :min="0" 
                             :max="row.remainQty" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcAmount(row)" />
            <span v-else>{{ row.receiptQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="100" align="right">
          <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ (row.amount || 0).toFixed(2) }}</template>
        </el-table-column>
      </el-table>

      <!-- 合计 -->
      <div class="summary-row">
        <span>合计入库数量: <strong>{{ totalQty }}</strong></span>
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
import type { FormInstance, FormRules } from 'element-plus'
import { getReceiptById, addReceipt } from '@/api/purchase/receipt'
import { getPendingReceiptOrders, getOrderById } from '@/api/purchase/order'
import { getAllWarehouses } from '@/api/base/warehouse'
import type { PurReceiptDTO, PurReceiptItemDTO, PurOrderVO, PurOrderDetailVO } from '@/types/purchase'
import type { BaseWarehouse } from '@/types/base'

interface Props {
  modelValue: boolean
  receiptId?: number
  orderId?: number
  mode: 'add' | 'view'
}

interface ItemForm extends PurReceiptItemDTO {
  goodsCode?: string
  goodsName?: string
  spec?: string
  unitName?: string
  orderQty?: number
  receivedQty?: number
  remainQty?: number
  amount?: number
}

const props = defineProps<Props>()
const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const title = computed(() => isView.value ? '查看采购入库' : '新增采购入库')

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
const formData = ref<PurReceiptDTO & { items: ItemForm[] }>({
  orderId: undefined as unknown as number,
  warehouseId: undefined as unknown as number,
  receiptDate: '',
  remark: '',
  items: []
})

// 下拉数据
const pendingOrders = ref<PurOrderVO[]>([])
const warehouseList = ref<BaseWarehouse[]>([])
const selectedOrder = ref<PurOrderDetailVO | null>(null)

// 表单校验规则
const rules: FormRules = {
  orderId: [{ required: true, message: '请选择采购订单', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择入库仓库', trigger: 'change' }],
  receiptDate: [{ required: true, message: '请选择入库日期', trigger: 'change' }]
}

// 计算合计
const totalQty = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.receiptQty || 0), 0)
})

const totalAmount = computed(() => {
  return formData.value.items.reduce((sum, item) => sum + (item.amount || 0), 0)
})

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    await loadBaseData()
    if (props.receiptId) {
      await loadReceiptData()
    } else {
      resetForm()
      // 如果有预设的订单ID，自动加载
      if (props.orderId) {
        formData.value.orderId = props.orderId
        await handleOrderChange(props.orderId)
      }
    }
  }
})

// 加载基础数据
async function loadBaseData() {
  try {
    const [orders, warehouses] = await Promise.all([
      getPendingReceiptOrders(),
      getAllWarehouses()
    ])
    pendingOrders.value = orders
    warehouseList.value = warehouses
  } catch (error) {
    console.error('加载基础数据失败:', error)
  }
}

// 加载入库单数据
async function loadReceiptData() {
  if (!props.receiptId) return
  try {
    const data = await getReceiptById(props.receiptId)
    formData.value = {
      orderId: data.orderId,
      warehouseId: data.warehouseId,
      receiptDate: data.receiptDate,
      remark: data.remark,
      items: data.items.map(item => ({
        orderItemId: item.orderItemId,
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        orderQty: item.orderQty,
        receiptQty: item.receiptQty,
        price: item.price,
        amount: item.amount
      }))
    }
  } catch (error) {
    console.error('加载入库单数据失败:', error)
  }
}

// 重置表单
function resetForm() {
  formData.value = {
    orderId: undefined as unknown as number,
    warehouseId: undefined as unknown as number,
    receiptDate: new Date().toISOString().split('T')[0],
    remark: '',
    items: []
  }
  selectedOrder.value = null
}

// 订单选择变化
async function handleOrderChange(orderId: number) {
  if (!orderId) {
    formData.value.items = []
    selectedOrder.value = null
    return
  }
  
  try {
    const order = await getOrderById(orderId)
    selectedOrder.value = order
    
    // 设置默认仓库
    if (order.warehouseId) {
      formData.value.warehouseId = order.warehouseId
    }
    
    // 加载订单明细
    formData.value.items = order.items
      .filter(item => item.remainQty > 0) // 只显示有剩余数量的
      .map(item => ({
        orderItemId: item.id,
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        orderQty: item.orderQty,
        receivedQty: item.receivedQty,
        remainQty: item.remainQty,
        receiptQty: item.remainQty, // 默认入库剩余数量
        price: item.price,
        amount: item.remainQty * item.price
      }))
  } catch (error) {
    console.error('加载订单数据失败:', error)
  }
}

// 计算金额
function calcAmount(item: ItemForm) {
  item.amount = (item.receiptQty || 0) * (item.price || 0)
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
  
  // 检查是否有入库数量
  const hasQty = formData.value.items.some(item => item.receiptQty && item.receiptQty > 0)
  if (!hasQty) {
    ElMessage.warning('请输入入库数量')
    return
  }
  
  submitting.value = true
  try {
    const submitData: PurReceiptDTO = {
      orderId: formData.value.orderId,
      warehouseId: formData.value.warehouseId,
      receiptDate: formData.value.receiptDate,
      remark: formData.value.remark,
      items: formData.value.items
        .filter(item => item.receiptQty && item.receiptQty > 0)
        .map(item => ({
          orderItemId: item.orderItemId,
          goodsId: item.goodsId,
          receiptQty: item.receiptQty!,
          price: item.price
        }))
    }
    
    await addReceipt(submitData)
    ElMessage.success('新增成功')
    
    emit('success')
    handleClose()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.text-muted {
  color: #909399;
  font-size: 12px;
}

.text-warning {
  color: #e6a23c;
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
