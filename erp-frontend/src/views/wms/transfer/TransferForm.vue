<template>
  <el-drawer v-model="visible" :title="title" size="900px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px" :disabled="mode === 'view'">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="调出仓库" prop="fromWarehouseId">
            <el-select v-model="formData.fromWarehouseId" placeholder="请选择" style="width: 100%" @change="handleFromWarehouseChange" :disabled="mode !== 'add'">
              <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" :disabled="item.id === formData.toWarehouseId" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="调入仓库" prop="toWarehouseId">
            <el-select v-model="formData.toWarehouseId" placeholder="请选择" style="width: 100%" :disabled="mode !== 'add'">
              <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" :disabled="item.id === formData.fromWarehouseId" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="调拨日期" prop="transferDate">
            <el-date-picker v-model="formData.transferDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="mode === 'view'">
          <el-form-item label="调拨单号">
            <el-input v-model="detailData.transferNo" readonly />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="调拨原因">
            <el-input v-model="formData.transferReason" type="textarea" :rows="2" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 调拨明细 -->
      <el-divider content-position="left">调拨明细</el-divider>
      
      <div class="mb-2" v-if="mode !== 'view'">
        <el-button type="primary" size="small" @click="openGoodsSelect">
          <el-icon><Plus /></el-icon>添加商品
        </el-button>
      </div>
      
      <el-table :data="formData.items" border max-height="400">
        <el-table-column prop="goodsCode" label="商品编码" width="120" />
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column prop="stock" label="可用库存" width="100" align="right" />
        <el-table-column label="调拨数量" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.transferQty" :min="0" :max="row.stock" :precision="2" size="small" style="width: 100%" @change="calcAmount(row)" :disabled="mode === 'view'" />
          </template>
        </el-table-column>
        <el-table-column prop="costPrice" label="成本单价" width="100" align="right">
          <template #default="{ row }">{{ row.costPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">¥{{ row.amount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" v-if="mode !== 'view'">
          <template #default="{ $index }">
            <el-button link type="danger" @click="removeItem($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 汇总信息 -->
      <div class="summary-row" v-if="formData.items.length > 0">
        <span>总数量: <strong>{{ totalQty.toFixed(2) }}</strong></span>
        <span style="margin-left: 24px">总金额: <strong>¥{{ totalAmount.toFixed(2) }}</strong></span>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" v-if="mode !== 'view'" :loading="submitting">保存</el-button>
    </template>
  </el-drawer>

  <!-- 商品选择弹窗 -->
  <el-dialog v-model="goodsSelectVisible" title="选择商品" width="800px">
    <el-table :data="stockList" border @selection-change="handleSelectionChange" max-height="400">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="goodsCode" label="商品编码" width="120" />
      <el-table-column prop="goodsName" label="商品名称" min-width="150" />
      <el-table-column prop="spec" label="规格" width="100" />
      <el-table-column prop="unitName" label="单位" width="80" align="center" />
      <el-table-column prop="availableQty" label="可用库存" width="100" align="right" />
      <el-table-column prop="costPrice" label="成本单价" width="100" align="right" />
    </el-table>
    <template #footer>
      <el-button @click="goodsSelectVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmGoodsSelect">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getTransferById, addTransfer, updateTransfer } from '@/api/wms/transfer'
import { getWarehouseList } from '@/api/base/warehouse'
import { getStockPage } from '@/api/wms/stock'
import type { TransferDTO, TransferDetailVO } from '@/types/wms'

const emit = defineEmits(['success'])

const visible = ref(false)
const mode = ref<'add' | 'edit' | 'view'>('add')
const submitting = ref(false)
const formRef = ref()
const warehouseList = ref<any[]>([])
const detailData = ref<TransferDetailVO>({} as TransferDetailVO)
const goodsSelectVisible = ref(false)
const stockList = ref<any[]>([])
const selectedGoods = ref<any[]>([])

const title = computed(() => {
  const map = { add: '新增调拨单', edit: '编辑调拨单', view: '查看调拨单' }
  return map[mode.value]
})

interface FormItem {
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  stock: number
  transferQty: number
  costPrice: number
  amount: number
  remark: string
}

const formData = reactive<{
  fromWarehouseId: number | undefined
  toWarehouseId: number | undefined
  transferDate: string
  transferReason: string
  remark: string
  items: FormItem[]
}>({
  fromWarehouseId: undefined,
  toWarehouseId: undefined,
  transferDate: '',
  transferReason: '',
  remark: '',
  items: []
})

const rules = {
  fromWarehouseId: [{ required: true, message: '请选择调出仓库', trigger: 'change' }],
  toWarehouseId: [{ required: true, message: '请选择调入仓库', trigger: 'change' }],
  transferDate: [{ required: true, message: '请选择调拨日期', trigger: 'change' }]
}

const totalQty = computed(() => formData.items.reduce((sum, item) => sum + (item.transferQty || 0), 0))
const totalAmount = computed(() => formData.items.reduce((sum, item) => sum + (item.amount || 0), 0))

const calcAmount = (row: FormItem) => {
  row.amount = (row.transferQty || 0) * (row.costPrice || 0)
}

const handleFromWarehouseChange = () => {
  formData.items = []
}

const openGoodsSelect = async () => {
  if (!formData.fromWarehouseId) {
    ElMessage.warning('请先选择调出仓库')
    return
  }
  const res = await getStockPage({ warehouseId: formData.fromWarehouseId, pageNum: 1, pageSize: 1000 })
  stockList.value = (res.list || []).filter((item: any) => item.availableQty > 0)
  selectedGoods.value = []
  goodsSelectVisible.value = true
}

const handleSelectionChange = (selection: any[]) => {
  selectedGoods.value = selection
}

const confirmGoodsSelect = () => {
  const existIds = formData.items.map(item => item.goodsId)
  selectedGoods.value.forEach(item => {
    if (!existIds.includes(item.goodsId)) {
      formData.items.push({
        goodsId: item.goodsId,
        goodsCode: item.goodsCode,
        goodsName: item.goodsName,
        spec: item.spec || '',
        unitName: item.unitName || '',
        stock: item.availableQty || 0,
        transferQty: 0,
        costPrice: item.costPrice || 0,
        amount: 0,
        remark: ''
      })
    }
  })
  goodsSelectVisible.value = false
}

const removeItem = (index: number) => {
  formData.items.splice(index, 1)
}

const loadWarehouseList = async () => {
  const res = await getWarehouseList()
  warehouseList.value = res || []
}

const resetForm = () => {
  formData.fromWarehouseId = undefined
  formData.toWarehouseId = undefined
  formData.transferDate = ''
  formData.transferReason = ''
  formData.remark = ''
  formData.items = []
  detailData.value = {} as TransferDetailVO
}

const open = async (type: 'add' | 'edit' | 'view', id?: number) => {
  mode.value = type
  resetForm()
  await loadWarehouseList()
  
  if (id) {
    const res = await getTransferById(id)
    detailData.value = res
    formData.fromWarehouseId = res.fromWarehouseId
    formData.toWarehouseId = res.toWarehouseId
    formData.transferDate = res.transferDate
    formData.transferReason = res.transferReason || ''
    formData.remark = res.remark || ''
    formData.items = (res.items || []).map(item => ({
      goodsId: item.goodsId,
      goodsCode: item.goodsCode,
      goodsName: item.goodsName,
      spec: item.spec || '',
      unitName: item.unitName || '',
      stock: 9999,
      transferQty: item.transferQty,
      costPrice: item.costPrice,
      amount: item.amount,
      remark: item.remark || ''
    }))
  }
  
  visible.value = true
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  if (formData.items.length === 0) {
    ElMessage.warning('请添加调拨商品')
    return
  }
  
  const dto: TransferDTO = {
    fromWarehouseId: formData.fromWarehouseId!,
    toWarehouseId: formData.toWarehouseId!,
    transferDate: formData.transferDate,
    transferReason: formData.transferReason,
    remark: formData.remark,
    items: formData.items.map(item => ({
      goodsId: item.goodsId,
      transferQty: item.transferQty,
      remark: item.remark
    }))
  }
  
  submitting.value = true
  try {
    if (mode.value === 'add') {
      await addTransfer(dto)
    } else {
      await updateTransfer(detailData.value.id, dto)
    }
    ElMessage.success('保存成功')
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

defineExpose({ open })
</script>

<style scoped>
.mb-2 {
  margin-bottom: 8px;
}
.summary-row {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
