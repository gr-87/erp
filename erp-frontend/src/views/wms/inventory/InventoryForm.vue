<template>
  <el-drawer v-model="visible" :title="title" size="900px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px" :disabled="mode === 'view'">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="盘点仓库" prop="warehouseId">
            <el-select v-model="formData.warehouseId" placeholder="请选择" style="width: 100%" @change="handleWarehouseChange" :disabled="mode !== 'add'">
              <el-option v-for="item in warehouseList" :key="item.id" :label="item.warehouseName" :value="item.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="盘点日期" prop="inventoryDate">
            <el-date-picker v-model="formData.inventoryDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="盘点类型" prop="inventoryType">
            <el-radio-group v-model="formData.inventoryType">
              <el-radio :label="1">全盘</el-radio>
              <el-radio :label="2">抽盘</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="mode === 'view'">
          <el-form-item label="盘点单号">
            <el-input v-model="detailData.inventoryNo" readonly />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注">
            <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 盘点明细 -->
      <el-divider content-position="left">盘点明细</el-divider>
      
      <el-table :data="formData.items" border max-height="400">
        <el-table-column prop="goodsCode" label="商品编码" width="120" />
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <el-table-column prop="spec" label="规格" width="100" />
        <el-table-column prop="unitName" label="单位" width="80" align="center" />
        <el-table-column prop="systemQty" label="系统数量" width="100" align="right" />
        <el-table-column label="实盘数量" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.actualQty" :min="0" :precision="2" size="small" style="width: 100%" @change="calcDiff(row)" :disabled="mode === 'view'" />
          </template>
        </el-table-column>
        <el-table-column label="差异数量" width="100" align="right">
          <template #default="{ row }">
            <span :class="getDiffClass(row.diffQty)">{{ row.diffQty?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="costPrice" label="成本单价" width="100" align="right">
          <template #default="{ row }">{{ row.costPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="差异金额" width="100" align="right">
          <template #default="{ row }">
            <span :class="getDiffClass(row.diffAmount)">{{ row.diffAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" width="120">
          <template #default="{ row }">
            <el-input v-model="row.remark" size="small" :disabled="mode === 'view'" />
          </template>
        </el-table-column>
      </el-table>

      <!-- 汇总信息 -->
      <div class="summary-row" v-if="formData.items.length > 0">
        <span>盘盈: <span class="text-success">+{{ totalProfit.qty.toFixed(2) }} / ¥{{ totalProfit.amount.toFixed(2) }}</span></span>
        <span style="margin-left: 24px">盘亏: <span class="text-danger">-{{ totalLoss.qty.toFixed(2) }} / ¥{{ totalLoss.amount.toFixed(2) }}</span></span>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" v-if="mode !== 'view'" :loading="submitting">保存</el-button>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventoryById, addInventory, updateInventory } from '@/api/wms/inventory'
import { getWarehouseList } from '@/api/base/warehouse'
import { getStockPage } from '@/api/wms/stock'
import type { InventoryDTO, InventoryDetailVO } from '@/types/wms'

const emit = defineEmits(['success'])

const visible = ref(false)
const mode = ref<'add' | 'edit' | 'view'>('add')
const submitting = ref(false)
const formRef = ref()
const warehouseList = ref<any[]>([])
const detailData = ref<InventoryDetailVO>({} as InventoryDetailVO)

const title = computed(() => {
  const map = { add: '新增盘点单', edit: '编辑盘点单', view: '查看盘点单' }
  return map[mode.value]
})

interface FormItem {
  goodsId: number
  goodsCode: string
  goodsName: string
  spec: string
  unitName: string
  systemQty: number
  actualQty: number | null
  diffQty: number
  costPrice: number
  diffAmount: number
  remark: string
}

const formData = reactive<{
  warehouseId: number | undefined
  inventoryType: number
  inventoryDate: string
  remark: string
  items: FormItem[]
}>({
  warehouseId: undefined,
  inventoryType: 1,
  inventoryDate: '',
  remark: '',
  items: []
})

const rules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  inventoryDate: [{ required: true, message: '请选择盘点日期', trigger: 'change' }]
}

const totalProfit = computed(() => {
  let qty = 0, amount = 0
  formData.items.forEach(item => {
    if (item.diffQty > 0) {
      qty += item.diffQty
      amount += item.diffAmount
    }
  })
  return { qty, amount }
})

const totalLoss = computed(() => {
  let qty = 0, amount = 0
  formData.items.forEach(item => {
    if (item.diffQty < 0) {
      qty += Math.abs(item.diffQty)
      amount += Math.abs(item.diffAmount)
    }
  })
  return { qty, amount }
})

const getDiffClass = (val: number) => {
  if (val > 0) return 'text-success'
  if (val < 0) return 'text-danger'
  return ''
}

const calcDiff = (row: FormItem) => {
  if (row.actualQty !== null && row.actualQty !== undefined) {
    row.diffQty = row.actualQty - row.systemQty
    row.diffAmount = row.diffQty * row.costPrice
  } else {
    row.diffQty = 0
    row.diffAmount = 0
  }
}

const handleWarehouseChange = async () => {
  if (!formData.warehouseId) {
    formData.items = []
    return
  }
  // 加载仓库库存
  const res = await getStockPage({ warehouseId: formData.warehouseId, pageNum: 1, pageSize: 1000 })
  formData.items = (res.list || []).map((item: any) => ({
    goodsId: item.goodsId,
    goodsCode: item.goodsCode,
    goodsName: item.goodsName,
    spec: item.spec || '',
    unitName: item.unitName || '',
    systemQty: item.currentQty || 0,
    actualQty: null,
    diffQty: 0,
    costPrice: item.costPrice || 0,
    diffAmount: 0,
    remark: ''
  }))
}

const loadWarehouseList = async () => {
  const res = await getWarehouseList()
  warehouseList.value = res || []
}

const resetForm = () => {
  formData.warehouseId = undefined
  formData.inventoryType = 1
  formData.inventoryDate = ''
  formData.remark = ''
  formData.items = []
  detailData.value = {} as InventoryDetailVO
}

const open = async (type: 'add' | 'edit' | 'view', id?: number) => {
  mode.value = type
  resetForm()
  await loadWarehouseList()
  
  if (id) {
    const res = await getInventoryById(id)
    detailData.value = res
    formData.warehouseId = res.warehouseId
    formData.inventoryType = res.inventoryType
    formData.inventoryDate = res.inventoryDate
    formData.remark = res.remark || ''
    formData.items = (res.items || []).map(item => ({
      goodsId: item.goodsId,
      goodsCode: item.goodsCode,
      goodsName: item.goodsName,
      spec: item.spec || '',
      unitName: item.unitName || '',
      systemQty: item.systemQty,
      actualQty: item.actualQty,
      diffQty: item.diffQty,
      costPrice: item.costPrice,
      diffAmount: item.diffAmount,
      remark: item.remark || ''
    }))
  }
  
  visible.value = true
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  
  const dto: InventoryDTO = {
    warehouseId: formData.warehouseId!,
    inventoryType: formData.inventoryType,
    inventoryDate: formData.inventoryDate,
    remark: formData.remark,
    items: formData.items.map(item => ({
      goodsId: item.goodsId,
      actualQty: item.actualQty ?? undefined,
      remark: item.remark
    }))
  }
  
  submitting.value = true
  try {
    if (mode.value === 'add') {
      await addInventory(dto)
    } else {
      await updateInventory(detailData.value.id, dto)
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
.summary-row {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>
