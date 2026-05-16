<template>
  <div class="user-management">
    <!-- 搜索表单 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" 
                    clearable @keyup.enter="handleSearch" style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <el-button type="primary" v-permission="'sys:user:add'" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增用户
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="deptName" label="部门" width="150" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" min-width="180">
          <template #default="{ row }">
            <el-tag v-for="name in row.roleNames" :key="name" size="small" style="margin-right: 4px">
              {{ name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
                       :disabled="row.username?.toLowerCase() === 'admin'"
                       @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" v-permission="'sys:user:edit'" 
                       @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" v-permission="'sys:user:reset'" 
                       @click="handleResetPwd(row)">重置密码</el-button>
            <el-button link type="danger" v-permission="'sys:user:delete'" 
                       :disabled="row.username?.toLowerCase() === 'admin'"
                       @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination 
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total" 
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <UserForm v-model="formVisible" :user-id="currentUserId" :role-list="roleList" :dept-list="deptList" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getUserList, deleteUser, resetPassword, updateUserStatus } from '@/api/system/user'
import { getAllRoles } from '@/api/system/role'
import { getDeptList } from '@/api/system/dept'
import type { UserVO, UserQueryDTO, RoleVO, DeptVO } from '@/types/system'
import UserForm from './UserForm.vue'

// 查询参数
const queryParams = reactive<UserQueryDTO>({
  pageNum: 1,
  pageSize: 10,
  username: '',
  status: undefined
})

// 表格数据
const tableData = ref<UserVO[]>([])
const total = ref(0)
const loading = ref(false)

// 弹窗控制
const formVisible = ref(false)
const currentUserId = ref<number | undefined>()

// 角色列表
const roleList = ref<RoleVO[]>([])

// 部门列表
const deptList = ref<DeptVO[]>([])

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 加载角色列表
async function loadRoles() {
  try {
    roleList.value = await getAllRoles()
  } catch (error) {
    console.error('加载角色列表失败', error)
  }
}

// 加载部门列表
async function loadDepts() {
  try {
    deptList.value = await getDeptList()
  } catch (error) {
    console.error('加载部门列表失败', error)
  }
}

// 搜索
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

// 重置
function handleReset() {
  queryParams.username = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

// 新增
function handleAdd() {
  currentUserId.value = undefined
  formVisible.value = true
}

// 编辑
function handleEdit(row: UserVO) {
  currentUserId.value = row.id
  formVisible.value = true
}

// 删除
async function handleDelete(row: UserVO) {
  try {
    await ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error: any) {
    // 用户点击取消时 error 是 'cancel'
    if (error !== 'cancel' && error?.message !== 'cancel') {
      console.error('删除用户失败:', error)
    }
  }
}

// 重置密码
async function handleResetPwd(row: UserVO) {
  try {
    await ElMessageBox.confirm(`确定要重置用户「${row.username}」的密码吗？`, '提示', {
      type: 'warning'
    })
    await resetPassword(row.id)
    ElMessage.success('密码已重置为默认密码：123456')
  } catch (error) {
    // 用户取消
  }
}

// 修改状态
async function handleStatusChange(row: UserVO) {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

onMounted(() => {
  loadData()
  loadRoles()
  loadDepts()
})
</script>


<style scoped lang="scss">
.user-management {
  padding: 16px;
}

.search-card {
  :deep(.el-card__body) {
    padding-bottom: 0;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
