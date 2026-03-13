<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)

async function handleLogin() {
  const u = (username.value || '').trim()
  const p = password.value ?? ''
  if (!u || !p) {
    ElMessage({ type: 'warning', message: '请输入账号和密码' })
    return
  }
  loading.value = true
  try {
    const res = await axios.post('/api/admin/login', { username: u, password: p })
    if (res.data?.code === 0 && res.data?.data) {
      const user = res.data.data
      localStorage.setItem('adminUser', JSON.stringify({
        adminId: user.adminId,
        nickname: user.nickname,
        token: user.token
      }))
      ElMessage({ type: 'success', message: '登录成功' })
      router.push('/dashboard')
    } else {
      ElMessage({ type: 'error', message: res.data?.message || '权限不足或账号错误' })
    }
  } catch (err) {
    const msg = err.response?.data?.message || err.message || '网络错误，请稍后重试'
    ElMessage({ type: 'error', message: msg })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">家庭记账系统 · 管理后台</h1>
      <el-form label-position="top" class="form">
        <el-form-item label="账号">
          <el-input
            v-model="username"
            placeholder="请输入管理员账号"
            size="large"
            clearable
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            clearable
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 48px 40px;
}
.title {
  margin: 0 0 32px 0;
  font-size: 22px;
  font-weight: 600;
  color: #2c3e50;
  text-align: center;
  letter-spacing: 0.5px;
}
.form {
  margin-top: 8px;
}
.form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}
.form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 12px;
}
.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  letter-spacing: 4px;
}
</style>
