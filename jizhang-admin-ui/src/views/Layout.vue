<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  if (route.name === 'Users') return 'users'
  if (route.name === 'Records') return 'records'
  return 'overview'
})

function goTo(name) {
  router.push({ name })
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">记账管理</div>
      <el-menu
        :default-active="activeMenu"
        class="aside-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="overview" @click="goTo('Overview')">数据概览</el-menu-item>
        <el-menu-item index="users" @click="goTo('Users')">用户管理</el-menu-item>
        <el-menu-item index="records" @click="goTo('Records')">账单监控</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}
.aside {
  background-color: #304156;
}
.logo {
  height: 50px;
  line-height: 50px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}
.aside-menu {
  border-right: none;
}
.main {
  background: #f0f2f5;
  padding: 20px;
}
</style>
