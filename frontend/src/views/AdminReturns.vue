<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminReturns } from '../api/return'
import { formatDateTime } from '../utils/format'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const filters = reactive({
  keyword: '',
  page: 1,
  size: 10
})

async function load() {
  loading.value = true
  try {
    const params = { page: filters.page, size: filters.size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    const data = await getAdminReturns(params)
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
          <h1>归还记录</h1>
          <p class="sub">共 {{ total }} 条归还/找回记录（按确认时间倒序）</p>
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
        placeholder="搜索物品标题"
        clearable
        class="kw"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无归还记录">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="物品" min-width="200">
        <template #default="{ row }">
          <span class="link" @click="router.push(`/items/${row.itemId}`)">{{ row.itemTitle || `物品 #${row.itemId}` }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发布人" width="110">
        <template #default="{ row }">{{ row.publisherName || '—' }}</template>
      </el-table-column>
      <el-table-column label="归还人" width="130">
        <template #default="{ row }">{{ row.returnerName || '发布者自行找回/归还' }}</template>
      </el-table-column>
      <el-table-column label="确认人" width="110">
        <template #default="{ row }">{{ row.confirmerName || '—' }}</template>
      </el-table-column>
      <el-table-column label="归还方式" width="130">
        <template #default="{ row }">{{ row.method || '未填写' }}</template>
      </el-table-column>
      <el-table-column label="归还/找回时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.returnTime) }}</template>
      </el-table-column>
      <el-table-column label="确认时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.confirmTime) }}</template>
      </el-table-column>
      <el-table-column label="备注" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.remark || '—' }}</template>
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
