<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const users = ref([])

const roleOptions = [
  { value: 0, label: '管理员' },
  { value: 1, label: '家长' },
  { value: 2, label: '小孩' }
]

function roleTagType(roleText) {
  if (!roleText) return 'info'
  if (roleText === '管理员') return ''
  if (roleText === '家长') return 'primary'
  if (roleText === '小孩') return 'success'
  return 'info'
}

async function fetchUsers() {
  loading.value = true
  try {
    const res = await axios.get('/api/users')
    if (res.data?.code === 0 && Array.isArray(res.data.data)) {
      users.value = res.data.data
    }
  } catch (e) {
    console.error('fetchUsers', e)
  } finally {
    loading.value = false
  }
}

async function changeRole(row, newRole) {
  if (row.role === newRole) return
  try {
    const res = await axios.put(`/api/users/${row.userId}/role`, { role: newRole })
    if (res.data?.code === 0) {
      ElMessage.success('角色已更新')
      row.role = newRole
      row.roleText = roleOptions.find((o) => o.value === newRole)?.label || '未知'
    } else {
      ElMessage.error(res.data?.message || '更新失败')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '请求失败')
  }
}

function resetPassword(row) {
  ElMessageBox.confirm(`确定将用户「${row.nickname || row.username}」的密码重置为 123456？`, '重置密码', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.post(`/api/users/${row.userId}/reset-password`)
      if (res.data?.code === 0) {
        ElMessage.success('密码已重置为 123456')
      } else {
        ElMessage.error(res.data?.message || '重置失败')
      }
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '请求失败')
    }
  }).catch(() => {})
}

onMounted(fetchUsers)
</script>

<template>
  <div class="content">
    <h2 class="section-title">用户管理</h2>
    <el-card v-loading="loading" shadow="hover">
      <el-table :data="users" stripe style="width: 100%">
        <el-table-column prop="userId" label="ID" width="100" />
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column label="角色" width="200">
          <template #default="{ row }">
            <el-select
              :model-value="row.role"
              placeholder="角色"
              size="small"
              style="width: 100px"
              @change="(v) => changeRole(row, v)"
            >
              <el-option v-for="opt in roleOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="resetPassword(row)">重置密码</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; }
.section-title { margin-bottom: 20px; font-size: 20px; font-weight: 600; }
/* 家长蓝、子女绿、管理员紫 */
:deep(.el-tag) { border: none; }
:deep(.el-tag--primary) { background-color: #409eff; }
:deep(.el-tag--success) { background-color: #67c23a; }
:deep(.role-admin) { background-color: #9c27b0; color: #fff; }
</style>
