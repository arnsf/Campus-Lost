<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { initialOf } from '../utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.meta.activeMenu || route.path)

function backHome() {
  router.push('/')
}

function logout() {
  userStore.logout()
  ElMessage.success({ message: '已退出登录', duration: 800 })
  router.push('/login')
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside width="210px" class="aside">
      <div class="brand" @click="backHome">
        <span class="brand-mark">寻</span>
        <div class="brand-text">
          <strong>管理后台</strong>
          <small>校园失物招领平台</small>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router class="menu">
        <el-menu-item index="/admin/stats">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/items">
          <el-icon><Document /></el-icon>
          <span>信息管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Menu /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/claims">
          <el-icon><Tickets /></el-icon>
          <span>认领管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/returns">
          <el-icon><Finished /></el-icon>
          <span>归还记录</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-footer">
        <el-button text @click="backHome">
          <el-icon><Back /></el-icon>
          <span>返回前台</span>
        </el-button>
      </div>
    </el-aside>

    <el-container class="right">
      <el-header class="header">
        <span class="title">{{ route.meta.title || '管理后台' }}</span>
        <div class="user">
          <el-avatar :size="28" :src="userStore.profile?.avatar || undefined" class="avatar">{{ initialOf(userStore.displayName) }}</el-avatar>
          <span class="name">{{ userStore.displayName }}</span>
          <el-button text type="danger" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background: #f4f6fa;
}

.aside {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border-right: 1px solid #e8ecf3;
  padding: 0 10px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 64px;
  padding: 0 8px;
  cursor: pointer;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: #2f6bff;
  color: #ffffff;
  font-size: 17px;
  font-weight: 500;
  flex-shrink: 0;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.brand-text strong {
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
}

.brand-text small {
  font-size: 11px;
  color: #8a94a6;
}

.menu {
  flex: 1;
  border-right: none;
}

.menu :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  margin-bottom: 4px;
}

.menu :deep(.el-menu-item.is-active) {
  background: #eef3ff;
}

.aside-footer {
  padding: 12px 8px 16px;
  border-top: 1px solid #eef0f5;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  border-bottom: 1px solid #e8ecf3;
  height: 64px;
}

.title {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #374151;
}

.avatar {
  background: #2f6bff;
  color: #ffffff;
  font-size: 13px;
}

.name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  padding: 20px;
}
</style>
