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

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    if (route.meta.requiresAuth) router.push('/')
  }
}
</script>

<template>
  <div class="layout">
    <header class="header">
      <div class="page-container header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">寻</span>
          <span class="brand-text">
            <strong>校园失物招领</strong>
            <small>Campus Lost &amp; Found</small>
          </span>
        </router-link>

        <el-menu :default-active="activeMenu" mode="horizontal" router :ellipsis="false" class="nav">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/publish">发布信息</el-menu-item>
          <el-menu-item index="/my-items">我的发布</el-menu-item>
          <el-menu-item index="/my-claims">我的认领</el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin">后台管理</el-menu-item>
        </el-menu>

        <div class="action">
          <template v-if="userStore.isLogin">
            <el-dropdown trigger="click" @command="handleCommand">
              <span class="user-entry">
                <el-avatar :size="32" class="user-avatar">{{ initialOf(userStore.displayName) }}</el-avatar>
                <span class="user-name">{{ userStore.displayName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin">
                    <el-icon><Setting /></el-icon>后台管理
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" round @click="router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="page-container footer-inner">
        <span>校园失物招领与认领平台 · 让每一件失物都能回家</span>
        <span class="copyright">© 2026 Campus Lost &amp; Found</span>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #ffffff;
  border-bottom: 1px solid #e8ecf3;
}

.header-inner {
  display: flex;
  align-items: center;
  height: 64px;
  gap: 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #2f6bff;
  color: #ffffff;
  font-size: 18px;
  font-weight: 500;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-text strong {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.brand-text small {
  font-size: 11px;
  color: #8a94a6;
  letter-spacing: 0.3px;
}

.nav {
  flex: 1;
  border-bottom: none;
  height: 64px;
  min-width: 0;
}

.nav :deep(.el-menu-item) {
  height: 64px;
  line-height: 64px;
  font-size: 14px;
  border-bottom-width: 2px;
}

.action {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #374151;
  outline: none;
}

.user-avatar {
  background: #2f6bff;
  color: #ffffff;
  font-size: 14px;
}

.user-name {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  flex: 1;
  padding: 28px 0 40px;
}

.footer {
  border-top: 1px solid #e8ecf3;
  background: #ffffff;
  color: #8a94a6;
  font-size: 12px;
  line-height: 20px;
}

.footer-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 56px;
  flex-wrap: wrap;
}

@media (max-width: 900px) {
  .brand-text small {
    display: none;
  }

  .header-inner {
    gap: 12px;
  }
}
</style>
