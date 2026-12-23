<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getMyClaims } from '../api/claim'
import { claimStatusColor, claimStatusLabel } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const claims = ref([])
const statusFilter = ref('')

const filtered = computed(() => {
  if (statusFilter.value === '') return claims.value
  return claims.value.filter((c) => c.status === statusFilter.value)
})

async function load() {
  loading.value = true
  try {
    claims.value = (await getMyClaims()) || []
  } catch (e) {
    claims.value = []
  } finally {
    loading.value = false
  }
}

function goItem(claim) {
  router.push(`/items/${claim.itemId}`)
}

onMounted(load)
</script>

<template>
  <div class="page-container my-claims-page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <div>
            <h1>我的认领</h1>
            <p class="sub">共 {{ claims.length }} 条认领申请记录</p>
          </div>
          <el-button @click="load">
            <el-icon><Refresh /></el-icon>
            <span>刷新</span>
          </el-button>
        </div>
      </template>

      <div class="filters">
        <el-radio-group v-model="statusFilter">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button :value="0">待审核</el-radio-button>
          <el-radio-button :value="1">已通过</el-radio-button>
          <el-radio-button :value="2">已拒绝</el-radio-button>
        </el-radio-group>
      </div>

      <div v-loading="loading" class="list">
        <el-empty v-if="!loading && !filtered.length" description="还没有认领申请记录">
          <el-button type="primary" @click="router.push('/')">去首页看看</el-button>
        </el-empty>

        <div v-for="claim in filtered" :key="claim.id" class="claim-card">
          <div class="claim-head">
            <div class="title-wrap">
              <span class="item-title link" @click="goItem(claim)">{{ claim.itemTitle || `物品 #${claim.itemId}` }}</span>
              <el-tag :type="claimStatusColor(claim.status)" size="small" round>{{ claimStatusLabel(claim.status) }}</el-tag>
            </div>
            <el-button link type="primary" @click="goItem(claim)">查看物品</el-button>
          </div>
          <div class="reason">{{ claim.reason }}</div>
          <div v-if="claim.status === 2 && claim.rejectReason" class="reject">
            拒绝原因：{{ claim.rejectReason }}
            <span class="reapply-tip">可进入物品详情页补充凭证后重新申请</span>
          </div>
          <div class="foot">
            <span>申请时间：{{ formatDateTime(claim.createdAt) }}</span>
            <span v-if="claim.auditTime">审核时间：{{ formatDateTime(claim.auditTime) }}</span>
            <span v-if="claim.auditUserName">审核人：{{ claim.auditUserName }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.my-claims-page {
  padding-bottom: 12px;
}

.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.head h1 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 500;
  color: #1f2937;
}

.sub {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.filters {
  margin-bottom: 16px;
}

.list {
  min-height: 200px;
}

.claim-card {
  padding: 16px 18px;
  margin-bottom: 12px;
  background: #f8fafd;
  border: 1px solid #e8ecf3;
  border-radius: 10px;
}

.claim-card:last-child {
  margin-bottom: 0;
}

.claim-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.title-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.item-title {
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.link {
  cursor: pointer;
}

.link:hover {
  color: #2f5fd0;
}

.reason {
  margin-top: 10px;
  padding: 10px 12px;
  background: #ffffff;
  border: 1px solid #eef0f5;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-word;
}

.reject {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.7;
  color: #c45656;
}

.reapply-tip {
  margin-left: 8px;
  color: #8a94a6;
}

.foot {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 18px;
  margin-top: 10px;
  font-size: 12px;
  color: #8a94a6;
}
</style>
