<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'
import axios from 'axios'

const loading = ref(false)
const allRecords = ref([])
const keyword = ref('')
const dateRange = ref(null)
const editDialogVisible = ref(false)
const editSubmitLoading = ref(false)
const editForm = ref({
  id: null,
  userId: null,
  amount: null,
  typeName: '支出',
  category: '',
  remark: '',
  date: ''
})

const SENSITIVE_WORDS = ['敏感', '异常', '测试', '违规', '可疑', '虚假']
const ABNORMAL_AMOUNT_THRESHOLD = 10000

function isAbnormal(row) {
  const amount = Number(row.amount || 0)
  if (amount >= ABNORMAL_AMOUNT_THRESHOLD || amount <= -ABNORMAL_AMOUNT_THRESHOLD) return true
  const remark = (row.remark || '').toLowerCase()
  return SENSITIVE_WORDS.some((w) => remark.includes(w.toLowerCase()))
}

function getRowClassName({ row }) {
  return isAbnormal(row) ? 'row-abnormal' : ''
}

const filteredRecords = computed(() => {
  let list = allRecords.value
  const k = (keyword.value || '').trim().toLowerCase()
  if (k) {
    list = list.filter(
      (r) =>
        (r.remark && r.remark.toLowerCase().includes(k)) ||
        (r.category && r.category.toLowerCase().includes(k)) ||
        (r.typeName && r.typeName.toLowerCase().includes(k))
    )
  }
  if (dateRange.value && dateRange.value.length === 2) {
    const [s, e] = dateRange.value
    const start = s ? String(s).slice(0, 10) : ''
    const end = e ? String(e).slice(0, 10) : ''
    list = list.filter((r) => {
      const d = (r.date || '').slice(0, 10)
      return (!start || d >= start) && (!end || d <= end)
    })
  }
  return list
})

function amountDisplay(row) {
  const num = Number(row.amount || 0)
  const isIncome = row.typeName === '收入'
  const sign = isIncome ? '+' : '-'
  const abs = Math.abs(num)
  return { sign, text: `${sign}¥${abs.toFixed(2)}`, isIncome }
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await axios.get('/admin/records/list', { params: { page: 1, size: 500, sortBy: 'date', sortOrder: 'desc' } })
    if (res.data?.code === 0 && res.data?.data?.list) {
      allRecords.value = res.data.data.list
    }
  } catch (e) {
    console.error('fetchRecords', e)
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  const amt = row.amount != null ? Number(row.amount) : 0
  editForm.value = {
    id: row.id,
    userId: row.userId,
    amount: Math.abs(amt),
    typeName: row.typeName === '收入' ? '收入' : '支出',
    category: row.category ?? '',
    remark: row.remark ?? '',
    date: (row.date || '').toString().slice(0, 19)
  }
  editDialogVisible.value = true
}

function closeEditDialog() {
  editDialogVisible.value = false
}

async function submitEdit() {
  const form = editForm.value
  if (form.id == null) {
    ElMessage.warning('无法确定要修改的记录')
    return
  }
  editSubmitLoading.value = true
  try {
    const res = await axios.put('/api/records', {
      id: form.id,
      userId: form.userId,
      amount: form.typeName === '收入' ? Math.abs(Number(form.amount) || 0) : -Math.abs(Number(form.amount) || 0),
      typeName: form.typeName,
      category: form.category || '',
      remark: form.remark || '',
      date: form.date || null
    })
    if (res.data?.code === 0) {
      ElMessage.success('修改成功')
      closeEditDialog()
      await fetchRecords()
    } else {
      ElMessage.error(res.data?.message || '修改失败')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  } finally {
    editSubmitLoading.value = false
  }
}

onMounted(fetchRecords)
</script>

<template>
  <div class="content">
    <h2 class="section-title">账单监控</h2>
    <el-card shadow="hover">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="关键词搜索（备注/分类/类型）"
          clearable
          style="width: 260px; margin-right: 12px"
        />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="margin-right: 12px"
        />
        <el-button type="primary" @click="fetchRecords">刷新</el-button>
      </div>
      <p class="tip">异常检测：金额 ≥ 10000 或备注含敏感词（如 敏感/异常/测试/违规/可疑/虚假）的行将高亮显示</p>
      <el-table v-loading="loading" :data="filteredRecords" stripe :row-class-name="getRowClassName" style="width: 100%; margin-top: 16px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="typeName" label="类型" width="80" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="amount" label="金额" width="140">
          <template #default="{ row }">
            <span :class="amountDisplay(row).isIncome ? 'amount-income' : 'amount-expense'">
              {{ amountDisplay(row).text }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="date" label="时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" round :icon="Edit" @click="openEdit(row)">
              修改
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="editDialogVisible" title="修改账单" width="520px" destroy-on-close @close="closeEditDialog">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="类型">
          <el-select v-model="editForm.typeName" placeholder="类型" style="width: 100%">
            <el-option label="支出" value="支出" />
            <el-option label="收入" value="收入" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="editForm.amount" :min="-999999" :max="999999" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="editForm.category" placeholder="分类" clearable />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="3" placeholder="备注" />
        </el-form-item>
        <el-form-item label="时间">
          <el-input v-model="editForm.date" placeholder="如 2025-01-01 12:00:00" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeEditDialog">取消</el-button>
        <el-button type="primary" :loading="editSubmitLoading" @click="submitEdit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; }
.section-title { margin-bottom: 20px; font-size: 20px; font-weight: 600; }
.toolbar { display: flex; align-items: center; flex-wrap: wrap; }
.amount-income { color: #67c23a; font-weight: 500; }
.amount-expense { color: #f56c6c; font-weight: 500; }
.tip { margin: 0 0 8px 0; font-size: 12px; color: #909399; }
:deep(.row-abnormal) { background-color: #fdf6ec !important; }
:deep(.el-table .row-abnormal:hover > td) { background-color: #faecd8 !important; }
</style>
