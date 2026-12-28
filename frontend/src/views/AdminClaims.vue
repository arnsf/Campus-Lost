<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminClaims } from '../api/claim'
import { claimStatusLabel, claimStatusColor } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const filters = reactive({
  keyword: '',
  status: '',
  page: 1,
  size: 10
})

async function load() {
  loading.value = true
  try {
    const params = { page: filters.page, size: filters.size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.status !== '' && filters.status !== undefined && filters.status !== null) params.status = filters.status
    const data = await getAdminClaims(params)
    list.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function search() {
  filters.page = 1
  load()
}

function resetFilters() {
  filters.keyword = ''
  filters.status = ''
  filters.page = 1
  load()
}

function handlePageChange() {
  load()
}

onMounted(load)
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="head">
        <div>
          <h1>认领管理</h1>
          <p class="sub">共 {{ total }} 条认领申请（按申请时间倒序，含全部审核状态）</p>
        </div>
        <el-button @click="load">
          <el-icon><Refresh /></el-icon>
          <span>刷新</span>
        </el-button>
      </div>
    </template>

    <div class="filters">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索物品标题或申请理由"
        clearable
        class="kw"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="filters.status" placeholder="全部状态" clearable class="sel" @change="search">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无认领申请">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="物品" min-width="200">
        <template #default="{ row }">
          <span class="link" @click="router.push(`/items/${row.itemId}`)">{{ row.itemTitle || `物品 #${row.itemId}` }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="claimUserName" label="申请人" width="110" />
      <el-table-column prop="reason" label="申请理由" min-width="220" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="claimStatusColor(row.status)" size="small" round>{{ claimStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核人" width="110">
        <template #default="{ row }">{{ row.auditUserName || '—' }}</template>
      </el-table-column>
      <el-table-column label="审核时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.auditTime) }}</template>
      </el-table-column>
      <el-table-column label="拒绝原因" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.rejectReason || '—' }}</template>
      </el-table-column>
      <el-table-column label="申请时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
    </el-table>

    <div v-if="total > 0" class="pager">
      <el-pagination
        v-model:current-page="filters.page"
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="filters.size"
        @current-change="handlePageChange"
      />
    </div>
  </el-card>
</template>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.head h1 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 500;
  color: #1f2937;
}

.sub {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.kw {
  width: 240px;
}

.sel {
  width: 140px;
}

.link {
  color: #2f5fd0;
  cursor: pointer;
}

.link:hover {
  text-decoration: underline;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}
</style>
