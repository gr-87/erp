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
          <el-form-item label="客户" prop="customerId">
            <el-select v-model="formData.customerId" placeholder="请选择客户" filterable 
                       style="width: 100%" @change="handleCustomerChange">
              <el-option v-for="item in customerList" :key="item.id" 
                         :label="item.customerName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="订单日期" prop="orderDate">
            <el-date-picker v-model="formData.orderDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="预计发货">
            <el-date-picker v-model="formData.expectDate" type="date" placeholder="选择日期"
                            value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结算方式">
            <el-select v-model="formData.settlementType" placeholder="请选择" style="width: 100%">
              <el-option label="现结" :value="1" />
              <el-option label="账期" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="联系人">
            <el-input v-model="formData.contact" placeholder="请输入联系人" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话">
            <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="收货地址">
            <el-input v-model="formData.deliveryAddress" placeholder="请输入收货地址" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="整单折扣(%)">
            <el-input-number v-model="formData.discountRate" :min="0" :max="100" :precision="2" 
                             controls-position="right" style="width: 100%" @change="calcTotal" />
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
        <el-table-column prop="orderQty" label="数量" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.orderQty" :min="0.01" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcItemAmount(row)" />
            <span v-else>{{ row.orderQty }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="120">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.price" :min="0" :precision="2" 
                             controls-position="right" size="small" style="width: 100%"
                             @change="calcItemAmount(row)" />
            <span v-else>¥{{ row.price?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ (row.amount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="taxRate" label="税率(%)" width="100">
          <template #default="{ row }">
            <el-input-number v-if="!isView" v-model="row.taxRate" :min="0" :max="100" :precision="2" 
                             controls-position="right" size="small" style="width: 100%" />
            <span v-else>{{ row.taxRate }}%</span>
          </template>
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
        <span>合计金额: <strong>¥{{ totalAmount.toFixed(2) }}</strong></span>
        <span>折扣金额: <strong>¥{{ discountAmount.toFixed(2) }}</strong></span>
        <span>应收金额: <strong class="text-primary">¥{{ receivableAmount.toFixed(2) }}</strong></span>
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
import { getOrderById, addOrder, updateOrder } from '@/api/sale/order'
import { getAllCustomers, getCustomerById } from '@/api/base/customer'
import { getGoodsList } from '@/api/base/goods'
import type { SaleOrderDTO, SaleOrderItemDTO } from '@/types/sale'
import type { BaseCustomer, GoodsDetailVO } from '@/types/base'

interface Props {
  modelValue: boolean
  orderId?: number
  mode: 'add' | 'edit' | 'view'
}

interface ItemForm extends SaleOrderItemDTO {
  goodsCode?: string
  goodsName?: string
  spec?: string
  unitName?: string
  amount?: number
  minPrice?: number
}

const props = defineProps<Props>()
const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const title = computed(() => {
  const titles = { add: '新增销售订单', edit: '编辑销售订单', view: '查看销售订单' }
  return titles[props.mode]
})

const formRef = ref<FormInstance>()
const submitting = ref(false)

// 表单数据
interface FormDataType extends Omit<SaleOrderDTO, 'items'> {
  items: ItemForm[]
}

const formData = ref<FormDataType>({
  customerId: undefined as unknown as number,
  orderDate: '',
  expectDate: '',
  deliveryAddress: '',
  contact: '',
  contactPhone: '',
  discountRate: 0,
  settlementType: 1,
  remark: '',
  items: []
})

// 下拉数据
const customerList = ref<BaseCustomer[]>([])
const goodsList = ref<GoodsDetailVO[]>([])

// 表单校验规则
const rules: FormRules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  orderDate: [{ required: true, message: '请选择订单日期', trigger: 'change' }]
}

// 计算合计
const totalQty = computed(() => formData.value.items.reduce((sum, item) => sum + (item.orderQty || 0), 0))
const totalAmount = computed(() => formData.value.items.reduce((sum, item) => sum + (item.amount || 0), 0))
const discountAmount = computed(() => totalAmount.value * (formData.value.discountRate || 0) / 100)
const receivableAmount = computed(() => totalAmount.value - discountAmount.value)

// 监听弹窗打开
watch(visible, async (val) => {
  if (val) {
    await loadBaseData()
    if (props.orderId) {
      await loadOrderData()
    } else {
      resetForm()
    }
  }
})

// 加载基础数据
async function loadBaseData() {
  try {
    const [customers, goods] = await Promise.all([
      getAllCustomers(),
      getGoodsList({ pageNum: 1, pageSize: 1000, status: 1 })
    ])
    customerList.value = customers
    goodsList.value = goods.list as unknown as GoodsDetailVO[]
  } catch (error) {
    console.error('加载基础数据失败:', error)
  }
}

// 加载订单数据
async function loadOrderData() {
  if (!props.orderId) return
  try {
    const data = await getOrderById(props.orderId)
    formData.value = {
      customerId: data.customerId,
      orderDate: data.orderDate,
      expectDate: data.expectDate,
      deliveryAddress: data.deliveryAddress,
      contact: data.contact,
      contactPhone: data.contactPhone,
      discountRate: data.discountRate,
      settlementType: data.settlementType,
      remark: data.remark,
      items: data.items.map(item => ({
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec,
        unitName: item.unitName,
        orderQty: item.orderQty,
        price: item.price,
        amount: item.amount,
        discountRate: item.discountRate,
        taxRate: item.taxRate,
        remark: item.remark
      }))
    }
  } catch (error) {
    console.error('加载订单数据失败:', error)
  }
}

// 重置表单
function resetForm() {
  formData.value = {
    customerId: undefined as unknown as number,
    orderDate: new Date().toISOString().split('T')[0],
    expectDate: '',
    deliveryAddress: '',
    contact: '',
    contactPhone: '',
    discountRate: 0,
    settlementType: 1,
    remark: '',
    items: []
  }
}

// 客户选择变化
async function handleCustomerChange(customerId: number) {
  if (!customerId) return
  try {
    const customer = await getCustomerById(customerId)
    formData.value.contact = customer.contact || ''
    formData.value.contactPhone = customer.phone || ''
    formData.value.deliveryAddress = customer.address || ''
  } catch (error) {
    console.error('获取客户信息失败:', error)
  }
}

// 添加商品行
function handleAddItem() {
  formData.value.items.push({
    goodsId: undefined as unknown as number,
    orderQty: 1,
    price: 0,
    discountRate: 0,
    taxRate: 13,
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
    item.price = goods.salePrice || 0
    item.minPrice = goods.minPrice || 0
    calcItemAmount(item)
  }
}

// 计算单行金额
function calcItemAmount(item: ItemForm) {
  item.amount = (item.orderQty || 0) * (item.price || 0)
}

// 计算合计
function calcTotal() {
  // 触发计算属性更新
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

  // 检查最低售价
  for (const item of formData.value.items) {
    if (item.minPrice && item.price < item.minPrice) {
      ElMessage.warning(`商品「${item.goodsName}」的销售价格不能低于最低售价 ¥${item.minPrice}`)
      return
    }
  }
  
  submitting.value = true
  try {
    const submitData: SaleOrderDTO = {
      customerId: formData.value.customerId,
      orderDate: formData.value.orderDate,
      expectDate: formData.value.expectDate,
      deliveryAddress: formData.value.deliveryAddress,
      contact: formData.value.contact,
      contactPhone: formData.value.contactPhone,
      discountRate: formData.value.discountRate,
      settlementType: formData.value.settlementType,
      remark: formData.value.remark,
      items: formData.value.items.map(item => ({
        goodsId: item.goodsId,
        orderQty: item.orderQty,
        price: item.price,
        discountRate: item.discountRate,
        taxRate: item.taxRate,
        remark: item.remark
      }))
    }
    
    if (props.orderId) {
      await updateOrder(props.orderId, submitData)
      ElMessage.success('修改成功')
    } else {
      await addOrder(submitData)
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
.items-toolbar { margin-bottom: 10px; }
.text-muted { color: #909399; font-size: 12px; }
.text-primary { color: #409eff; }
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
