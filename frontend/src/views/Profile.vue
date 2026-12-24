<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { USER_ROLE } from '../utils/dict'
import { initialOf } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()
</script>

<template>
  <div class="page-container profile-page">
    <el-card shadow="never" class="profile-card">
      <div class="profile-head">
        <el-avatar :size="72" class="avatar">{{ initialOf(userStore.displayName) }}</el-avatar>
        <div class="head-info">
          <h1>{{ userStore.profile?.nickname || userStore.profile?.username || '未登录' }}</h1>
          <div class="tags">
            <el-tag :type="USER_ROLE[userStore.profile?.role]?.color || 'info'" effect="plain" round>
              {{ USER_ROLE[userStore.profile?.role]?.label || userStore.profile?.role || '-' }}
            </el-tag>
            <span class="username">@{{ userStore.profile?.username || '-' }}</span>
          </div>
        </div>
      </div>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        class="tip"
        title="当前后端暂未提供修改资料、修改密码等接口，个人信息仅支持查看"
      />

      <el-descriptions :column="1" border class="desc">
        <el-descriptions-item label="用户 ID">{{ userStore.profile?.id ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ userStore.profile?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ userStore.profile?.nickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          {{ USER_ROLE[userStore.profile?.role]?.label || userStore.profile?.role || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="shortcuts">
        <el-button type="primary" @click="router.push('/my-items')">
          <el-icon><Document /></el-icon>
          <span>我的发布</span>
        </el-button>
        <el-button @click="router.push('/my-claims')">
          <el-icon><List /></el-icon>
          <span>我的认领</span>
        </el-button>
        <el-button @click="router.push('/publish')">
          <el-icon><Plus /></el-icon>
          <span>发布信息</span>
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.profile-page {
  padding-bottom: 12px;
}

.profile-card {
  max-width: 720px;
  margin: 0 auto;
  padding: 8px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 18px;
}

.avatar {
  background: #2f6bff;
  color: #ffffff;
  font-size: 28px;
  flex-shrink: 0;
}

.head-info h1 {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 500;
  color: #1f2937;
}

.tags {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 13px;
  color: #8a94a6;
}

.tip {
  margin-bottom: 16px;
}

.desc {
  margin-bottom: 20px;
}

.shortcuts {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
