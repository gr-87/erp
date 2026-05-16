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
          <el-form-item label="销售订单" prop="orderId">
            <el-select v-model="formData.orderId" placeholder="请选择销售订单" filterable 
                       style="width: 100%" @change="handleOrderChange" :disabled="!!presetOrderId">
              <el-option v-for="item in orderList" :key="item.id" 
                         :label="`${item.orderNo} - ${item.customerName}`" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发货日期" prop="deliveryDate">
            <el-date-picker v-model="formData.deliveryDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="发货仓库" prop="warehouseId">
            <el-select v-model="formData.warehouseId" placeholder="请选择仓库" style="width: 100%">
              <el-option v-for="item in warehouseList" :key="item.id" 
                         :label="item.warehouseName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户">
            <el-input v-model="customerName" disabled />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="物流公司">
            <el-input v-model="formData.logisticsCompany" placeholder="请输入物流公司" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="物流单号">
            <el-input v-model="formData.logisticsNo" placeholder="请输入物流单号" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>

      <!-- 商品明细 -->
      <el-divider content-position="left">发货明细</el-divider>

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
        <el-table-column prop="deliveredQty" label="已发数量" width="100" align="right" />
        <el-table-column prop="remainQty" label="剩余数量" width="100" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.remainQty > 0 }">{{ row.remainQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryQty" label="本次发货" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.deliveryQty" :min="0" 
                             :max="row.remainQty" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcItemAmount(row)" />
            <span v-else>{{ row.deliveryQty }}</span>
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
import type { FormInstance, FormRules } from 'element-plus'
import { getDeliveryById, addDelivery } from '@/api/sale/delivery'
import { getPendingDeliveryOrders, getOrderById } from '@/api/sale/order'
import { getAllWarehouses } from '@/api/base/warehouse'
import type { SaleDeliveryDTO, SaleDeliveryItemDTO, SaleOrderVO, SaleOrderDetailVO } from '@/types/sale'
import type { BaseWarehouse } from '@/types/base'

interface Props {
  modelValue: boolean
  deliveryId?: number
  orderId?: number
  mode: 'add' | 'view'
}

interface ItemForm extends SaleDeliveryItemDTO {
  goodsCode?: string
  goodsName?: string
  spec?: string
  unitName?: string
  orderQty?: number
  deliveredQty?: number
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
const title = computed(() => props.mode === 'add' ? '新增销售发货' : '查看销售发货')
const presetOrderId = computed(() => props.orderId)

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
interface FormDataType extends Omit<SaleDeliveryDTO, 'items'> {
  items: ItemForm[]
}

const formData = ref<FormDataType>({
  orderId: undefined as unknown as number,
  warehouseId: undefined as unknown as number,
  deliveryDate: '',
  logisticsCompany: '',
  logisticsNo: '',
  remark: '',
  items: []
})

// 下拉数据
const orderList = ref<SaleOrderVO[]>([])
const warehouseList = ref<BaseWarehouse[]>([])
const customerName = ref('')

// 表单校验规则
const rules: FormRules = {
  orderId: [{ required: true, message: '请选择销售订单', trigger: 'change' }],
  warehouseId: [{ required: true, message: '请选择发货仓库', trigger: 'change' }],
  deliveryDate: [{ required: true, message: '请选择发货日期', trigger: 'change' }]
}

// 计算合计
const totalQty = computed(() => formData.value.items.reduce((sum, item) => sum + (item.deliveryQty || 0), 0))
const totalAmount = computed(() => formData.value.items.reduce((sum, item) => sum + (item.amount || 0), 0))

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    await loadBaseData()
    if (props.deliveryId) {
      await loadDeliveryData()
    } else {
      resetForm()
      // 如果有预设订单ID，自动加载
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
      getPendingDeliveryOrders(),
      getAllWarehouses()
    ])
    orderList.value = orders
    warehouseList.value = warehouses
  } catch (error) {
    console.error('加载基础数据失败:', error)
  }
}

// 加载发货单数据
async function loadDeliveryData() {
  if (!props.deliveryId) return
  try {
    const data = await getDeliveryById(props.deliveryId)
    customerName.value = data.customerName
    formData.value = {
      orderId: data.orderId,
      warehouseId: data.warehouseId,
      deliveryDate: data.deliveryDate,
      logisticsCompany: data.logisticsCompany,
      logisticsNo: data.logisticsNo,
      remark: data.remark,
      items: data.items.map(item => ({
        orderItemId: item.orderItemId,
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        orderQty: item.orderQty,
        deliveryQty: item.deliveryQty,
        price: item.price,
        amount: item.amount
      }))
    }
  } catch (error) {
    console.error('加载发货单数据失败:', error)
  }
}

// 重置表单
function resetForm() {
  customerName.value = ''
  formData.value = {
    orderId: undefined as unknown as number,
    warehouseId: undefined as unknown as number,
    deliveryDate: new Date().toISOString().split('T')[0],
    logisticsCompany: '',
    logisticsNo: '',
    remark: '',
    items: []
  }
}

// 订单选择变化
async function handleOrderChange(orderId: number) {
  if (!orderId) {
    customerName.value = ''
    formData.value.items = []
    return
  }
  
  try {
    const order: SaleOrderDetailVO = await getOrderById(orderId)
    customerName.value = order.customerName
    
    // 加载订单明细
    formData.value.items = order.items
      .filter(item => item.orderQty > item.deliveredQty) // 只显示有剩余数量的
      .map(item => ({
        orderItemId: item.id,
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        orderQty: item.orderQty,
        deliveredQty: item.deliveredQty,
        remainQty: item.orderQty - item.deliveredQty,
        deliveryQty: item.orderQty - item.deliveredQty, // 默认发货剩余数量
        price: item.price,
        amount: (item.orderQty - item.deliveredQty) * item.price
      }))
  } catch (error) {
    console.error('加载订单数据失败:', error)
  }
}

// 计算单行金额
function calcItemAmount(item: ItemForm) {
  item.amount = (item.deliveryQty || 0) * (item.price || 0)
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
  
  // 检查是否有发货数量
  const hasDelivery = formData.value.items.some(item => item.deliveryQty && item.deliveryQty > 0)
  if (!hasDelivery) {
    ElMessage.warning('请输入发货数量')
    return
  }
  
  submitting.value = true
  try {
    const submitData: SaleDeliveryDTO = {
      orderId: formData.value.orderId,
      warehouseId: formData.value.warehouseId,
      deliveryDate: formData.value.deliveryDate,
      logisticsCompany: formData.value.logisticsCompany,
      logisticsNo: formData.value.logisticsNo,
      remark: formData.value.remark,
      items: formData.value.items
        .filter(item => item.deliveryQty && item.deliveryQty > 0)
        .map(item => ({
          orderItemId: item.orderItemId,
          goodsId: item.goodsId,
          deliveryQty: item.deliveryQty!,
          price: item.price
        }))
    }
    
    await addDelivery(submitData)
    ElMessage.success('新增成功')
    
    emit('success')
    handleClose()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped lang="scss">
.text-muted { color: #909399; font-size: 12px; }
.text-primary { color: #409eff; }
.text-danger { color: #f56c6c; }
.summary-row {
  display: flex;
  justify-content: flex-end;
  gap: 30px;
  margin-top: 16px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 4px;
  strong { margin-left: 8px; }
}
</style>
