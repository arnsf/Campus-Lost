<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminItems, deleteItem } from '../api/item'
import { typeLabel, typeColor, statusLabel, statusColor, categoryName } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const filters = reactive({
  keyword: '',
  type: '',
  status: '',
  deleted: '',
  page: 1,
  size: 10
})

async function load() {
  loading.value = true
  try {
    const params = { page: filters.page, size: filters.size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.type !== '') params.type = filters.type
    if (filters.status !== '') params.status = filters.status
    if (filters.deleted !== '') params.deleted = filters.deleted
    const data = await getAdminItems(params)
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
  filters.type = ''
  filters.status = ''
  filters.deleted = ''
  filters.page = 1
  load()
}

function handlePageChange() {
  load()
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.title}」（发布者：${item.publisherName || '-'}）吗？`, '删除信息', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    })
  } catch (e) {
    return
  }
  try {
    await deleteItem(item.id)
    ElMessage.success('删除成功')
    // 当前页最后一条被删时回退一页，避免停留在空页
    if (list.value.length === 1 && filters.page > 1) filters.page -= 1
    load()
  } catch (e) {
    // 错误提示已由拦截器统一处理
  }
}

onMounted(load)
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="head">
        <div>
          <h1>信息管理</h1>
          <p class="sub">共 {{ total }} 条信息（管理员视图，可按删除状态筛选并追溯已删除信息）</p>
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
        placeholder="搜索标题、地点或描述"
        clearable
        class="kw"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="filters.type" placeholder="全部类型" clearable class="sel" @change="search">
        <el-option label="寻物启事" :value="1" />
        <el-option label="失物招领" :value="2" />
      </el-select>
      <el-select v-model="filters.status" placeholder="全部状态" clearable class="sel" @change="search">
        <el-option label="待认领" :value="0" />
        <el-option label="已认领" :value="1" />
        <el-option label="已关闭" :value="2" />
        <el-option label="已归还" :value="3" />
      </el-select>
      <el-select v-model="filters.deleted" placeholder="删除状态" clearable class="sel" @change="search">
        <el-option label="未删除" :value="0" />
        <el-option label="已删除" :value="1" />
      </el-select>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无信息">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="标题" min-width="240">
        <template #default="{ row }">
          <span v-if="row.deleted === 1" class="deleted-title">{{ row.title }}</span>
          <span v-else class="link" @click="router.push(`/items/${row.id}`)">{{ row.title }}</span>
          <el-tag v-if="row.deleted === 1" type="danger" effect="plain" size="small" class="deleted-tag">已删除</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="类型" width="110">
        <template #default="{ row }">
          <el-tag :type="typeColor(row.type)" size="small" round>{{ typeLabel(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="分类" width="100">
        <template #default="{ row }">{{ row.categoryName || categoryName(row.categoryId) }}</template>
      </el-table-column>
      <el-table-column prop="location" label="地点" min-width="150" show-overflow-tooltip />
      <el-table-column prop="publisherName" label="发布者" width="110" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusColor(row.status)" size="small" round>{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <template v-if="row.deleted === 1">
            <span class="muted">已删除，仅追溯</span>
          </template>
          <template v-else>
            <el-button link type="primary" size="small" @click="router.push(`/items/${row.id}`)">查看</el-button>
            <el-button link type="primary" size="small" @click="router.push(`/publish/${row.id}`)">编辑</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </template>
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

.deleted-title {
  color: #9ca3af;
  text-decoration: line-through;
}

.deleted-tag {
  margin-left: 8px;
}

.muted {
  font-size: 12px;
  color: #9ca3af;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}
</style>
