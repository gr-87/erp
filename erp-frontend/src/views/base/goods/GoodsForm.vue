<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :title="goodsId ? '编辑商品' : '新增商品'" 
    width="700px"
    align-center
    :close-on-click-modal="false"
    @close="handleClose">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="rules" 
      label-width="100px"
      v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商品分类" prop="categoryId">
            <el-tree-select
              v-model="formData.categoryId"
              :data="categoryTree"
              :props="{ label: 'categoryName', value: 'id', children: 'children' }"
              placeholder="请选择分类"
              check-strictly
              style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="商品编码" prop="goodsCode">
            <el-input v-model="formData.goodsCode" placeholder="留空自动生成" maxlength="50" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商品名称" prop="goodsName">
            <el-input v-model="formData.goodsName" placeholder="请输入商品名称" maxlength="100" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="商品简称">
            <el-input v-model="formData.shortName" placeholder="请输入简称" maxlength="50" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="规格型号">
            <el-input v-model="formData.spec" placeholder="请输入规格型号" maxlength="100" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="计量单位" prop="unitId">
            <el-select v-model="formData.unitId" placeholder="请选择单位" style="width: 100%">
              <el-option 
                v-for="unit in unitList" 
                :key="unit.id" 
                :label="unit.unitName" 
                :value="unit.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-divider content-position="left">价格信息</el-divider>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="成本价">
            <el-input-number 
              v-model="formData.costPrice" 
              :min="0" 
              :precision="2" 
              :controls="false"
              placeholder="0.00"
              style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="销售价">
            <el-input-number 
              v-model="formData.salePrice" 
              :min="0" 
              :precision="2" 
              :controls="false"
              placeholder="0.00"
              style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="最低售价">
            <el-input-number 
              v-model="formData.minPrice" 
              :min="0" 
              :precision="2" 
              :controls="false"
              placeholder="0.00"
              style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-divider content-position="left">库存信息</el-divider>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="安全库存">
            <el-input-number v-model="formData.safeStock" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="最大库存">
            <el-input-number v-model="formData.maxStock" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-divider content-position="left">条码管理</el-divider>
      
      <el-form-item label="商品条码">
        <div class="barcode-list">
          <div v-for="(_barcode, index) in formData.barcodes" :key="index" class="barcode-item">
            <el-input 
              v-model="formData.barcodes![index]" 
              placeholder="请输入条码" 
              maxlength="50"
              style="width: 200px" />
            <el-button type="danger" link @click="removeBarcode(index)">
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-tag v-if="index === 0" type="success" size="small">主条码</el-tag>
          </div>
          <el-button type="primary" link @click="addBarcode">
            <el-icon><Plus /></el-icon> 添加条码
          </el-button>
        </div>
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="状态">
            <el-radio-group v-model="formData.status">
              <el-radio :value="1">上架</el-radio>
              <el-radio :value="2">下架</el-radio>
              <el-radio :value="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="备注">
        <el-input 
          v-model="formData.remark" 
          type="textarea" 
          :rows="3" 
          placeholder="请输入备注" 
          maxlength="500"
          show-word-limit />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { getGoodsById, addGoods, updateGoods } from '@/api/base/goods'
import { getUnitList } from '@/api/base/unit'
import type { GoodsDTO, CategoryTreeVO, UnitVO } from '@/types/base'

const props = defineProps<{
  modelValue: boolean
  goodsId?: number
  categoryTree: CategoryTreeVO[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)

// 单位列表
const unitList = ref<UnitVO[]>([])

// 表单数据
const formData = ref<GoodsDTO>({
  categoryId: undefined as unknown as number,
  goodsCode: '',
  goodsName: '',
  shortName: '',
  spec: '',
  unitId: undefined as unknown as number,
  costPrice: 0,
  salePrice: 0,
  minPrice: 0,
  safeStock: 0,
  maxStock: 0,
  status: 1,
  remark: '',
  barcodes: ['']
})

// 表单校验规则
const rules: FormRules = {
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  goodsName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  unitId: [
    { required: true, message: '请选择计量单位', trigger: 'change' }
  ]
}

// 加载单位列表
async function loadUnitList() {
  try {
    unitList.value = await getUnitList()
  } catch (error) {
    console.error('加载单位失败:', error)
  }
}

// 添加条码
function addBarcode() {
  if (!formData.value.barcodes) {
    formData.value.barcodes = []
  }
  formData.value.barcodes.push('')
}

// 删除条码
function removeBarcode(index: number) {
  formData.value.barcodes?.splice(index, 1)
}

// 监听弹窗打开
watch(() => props.modelValue, async (val) => {
  if (val) {
    formRef.value?.resetFields()
    if (props.goodsId) {
      // 编辑模式：加载商品详情
      loading.value = true
      try {
        const detail = await getGoodsById(props.goodsId)
        formData.value = {
          categoryId: detail.categoryId,
          goodsCode: detail.goodsCode,
          goodsName: detail.goodsName,
          shortName: detail.shortName,
          spec: detail.spec,
          unitId: detail.unitId,
          costPrice: detail.costPrice,
          salePrice: detail.salePrice,
          minPrice: detail.minPrice,
          imageUrl: detail.imageUrl,
          images: detail.images,
          safeStock: detail.safeStock,
          maxStock: detail.maxStock,
          status: detail.status,
          remark: detail.remark,
          barcodes: detail.barcodes?.map(b => b.barcode) || ['']
        }
      } finally {
        loading.value = false
      }
    } else {
      // 新增模式
      formData.value = {
        categoryId: undefined as unknown as number,
        goodsCode: '',
        goodsName: '',
        shortName: '',
        spec: '',
        unitId: undefined as unknown as number,
        costPrice: 0,
        salePrice: 0,
        minPrice: 0,
        safeStock: 0,
        maxStock: 0,
        status: 1,
        remark: '',
        barcodes: ['']
      }
    }
  }
})

// 关闭弹窗
function handleClose() {
  formRef.value?.resetFields()
}

// 提交表单
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    // 过滤空条码
    const submitData = {
      ...formData.value,
      barcodes: formData.value.barcodes?.filter(b => b.trim()) || []
    }
    
    if (props.goodsId) {
      await updateGoods(props.goodsId, submitData)
      ElMessage.success('修改成功')
    } else {
      await addGoods(submitData)
      ElMessage.success('新增成功')
    }
    
    emit('update:modelValue', false)
    emit('success')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadUnitList()
})
</script>

<style scoped lang="scss">
.barcode-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  .barcode-item {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}
</style>
