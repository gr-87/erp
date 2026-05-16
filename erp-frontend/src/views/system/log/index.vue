<template>
  <div class="log-management">
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 操作日志 -->
        <el-tab-pane label="操作日志" name="operation">
          <el-form :model="operationQuery" inline class="search-form">
            <el-form-item label="用户名">
              <el-input v-model="operationQuery.username" placeholder="请输入用户名" 
                        clearable style="width: 150px" />
            </el-form-item>
            <el-form-item label="操作模块">
              <el-input v-model="operationQuery.module" placeholder="请输入模块" 
                        clearable style="width: 150px" />
            </el-form-item>
            <el-form-item label="操作时间">
              <el-date-picker
                v-model="operationDateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 360px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadOperationLogs">
                <el-icon><Search /></el-icon> 搜索
              </el-button>
              <el-button @click="resetOperationQuery">
                <el-icon><Refresh /></el-icon> 重置
              </el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="operationData" v-loading="operationLoading" stripe border>
            <el-table-column prop="username" label="操作用户" width="120" />
            <el-table-column prop="module" label="操作模块" width="120" />
            <el-table-column prop="operation" label="操作类型" width="120" />
            <el-table-column prop="method" label="请求方法" min-width="250" show-overflow-tooltip />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operationTime" label="操作时间" width="180" />
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button link type="primary" @click="showDetail(row, 'operation')">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-wrapper">
            <el-pagination 
              v-model:current-page="operationQuery.pageNum"
              v-model:page-size="operationQuery.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="operationTotal" 
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadOperationLogs"
              @current-change="loadOperationLogs" />
          </div>
        </el-tab-pane>

        <!-- 登录日志 -->
        <el-tab-pane label="登录日志" name="login">
          <el-form :model="loginQuery" inline class="search-form">
            <el-form-item label="用户名">
              <el-input v-model="loginQuery.username" placeholder="请输入用户名" 
                        clearable style="width: 150px" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="loginQuery.status" placeholder="请选择" clearable style="width: 120px">
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item label="登录时间">
              <el-date-picker
                v-model="loginDateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 360px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadLoginLogs">
                <el-icon><Search /></el-icon> 搜索
              </el-button>
              <el-button @click="resetLoginQuery">
                <el-icon><Refresh /></el-icon> 重置
              </el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="loginData" v-loading="loginLoading" stripe border>
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="ip" label="登录IP" width="130" />
            <el-table-column prop="location" label="登录地点" width="150" show-overflow-tooltip />
            <el-table-column prop="browser" label="浏览器" width="150" show-overflow-tooltip />
            <el-table-column prop="os" label="操作系统" width="150" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="msg" label="提示消息" min-width="150" show-overflow-tooltip />
            <el-table-column prop="loginTime" label="登录时间" width="180" />
          </el-table>
          
          <div class="pagination-wrapper">
            <el-pagination 
              v-model:current-page="loginQuery.pageNum"
              v-model:page-size="loginQuery.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="loginTotal" 
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadLoginLogs"
              @current-change="loadLoginLogs" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog title="日志详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="1" border>
        <template v-if="detailType === 'operation'">
          <el-descriptions-item label="操作用户">{{ detailData.username }}</el-descriptions-item>
          <el-descriptions-item label="操作模块">{{ detailData.module }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">{{ detailData.operation }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ detailData.method }}</el-descriptions-item>
          <el-descriptions-item label="请求参数">
            <div style="max-height: 200px; overflow: auto; word-break: break-all;">
              {{ detailData.params }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ detailData.ip }}</el-descriptions-item>
          <el-descriptions-item label="操作状态">
            <el-tag :type="detailData.status === 1 ? 'success' : 'danger'" size="small">
              {{ detailData.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="detailData.errorMsg" label="错误信息">
            <div style="color: #f56c6c;">{{ detailData.errorMsg }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ detailData.operationTime }}</el-descriptions-item>
        </template>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getOperationLogs, getLoginLogs } from '@/api/system/log'
import type { OperationLogVO, OperationLogQueryDTO, LoginLogVO, LoginLogQueryDTO } from '@/types/system'

const activeTab = ref('operation')

// 操作日志
const operationQuery = reactive<OperationLogQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  username: '',
  module: '',
  startTime: '',
  endTime: ''
})
const operationDateRange = ref<string[]>([])
const operationData = ref<OperationLogVO[]>([])
const operationTotal = ref(0)
const operationLoading = ref(false)

// 登录日志
const loginQuery = reactive<LoginLogQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  username: '',
  status: undefined,
  startTime: '',
  endTime: ''
})
const loginDateRange = ref<string[]>([])
const loginData = ref<LoginLogVO[]>([])
const loginTotal = ref(0)
const loginLoading = ref(false)

// 详情弹窗
const detailVisible = ref(false)
const detailType = ref<'operation' | 'login'>('operation')
const detailData = ref<any>({})

// 加载操作日志
async function loadOperationLogs() {
  operationLoading.value = true
  try {
    if (operationDateRange.value?.length === 2) {
      operationQuery.startTime = operationDateRange.value[0]
      operationQuery.endTime = operationDateRange.value[1]
    } else {
      operationQuery.startTime = ''
      operationQuery.endTime = ''
    }
    const res = await getOperationLogs(operationQuery)
    operationData.value = res.list
    operationTotal.value = res.total
  } finally {
    operationLoading.value = false
  }
}

// 加载登录日志
async function loadLoginLogs() {
  loginLoading.value = true
  try {
    if (loginDateRange.value?.length === 2) {
      loginQuery.startTime = loginDateRange.value[0]
      loginQuery.endTime = loginDateRange.value[1]
    } else {
      loginQuery.startTime = ''
      loginQuery.endTime = ''
    }
    const res = await getLoginLogs(loginQuery)
    loginData.value = res.list
    loginTotal.value = res.total
  } finally {
    loginLoading.value = false
  }
}

// 重置操作日志查询
function resetOperationQuery() {
  operationQuery.username = ''
  operationQuery.module = ''
  operationDateRange.value = []
  operationQuery.pageNum = 1
  loadOperationLogs()
}

// 重置登录日志查询
function resetLoginQuery() {
  loginQuery.username = ''
  loginQuery.status = undefined
  loginDateRange.value = []
  loginQuery.pageNum = 1
  loadLoginLogs()
}

// Tab切换
function handleTabChange(tab: string) {
  if (tab === 'operation' && operationData.value.length === 0) {
    loadOperationLogs()
  } else if (tab === 'login' && loginData.value.length === 0) {
    loadLoginLogs()
  }
}

// 显示详情
function showDetail(row: any, type: 'operation' | 'login') {
  detailType.value = type
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadOperationLogs()
})
</script>

<style scoped lang="scss">
.log-management {
  padding: 16px;
}

.search-form {
  margin-bottom: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
