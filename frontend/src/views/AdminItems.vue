<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllItems, deleteItem } from '../api/item'
import { typeLabel, typeColor, statusLabel, statusColor, categoryName } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const router = useRouter()

const loading = ref(true)
const all = ref([])
const filters = reactive({ keyword: '', type: '', status: '' })
const page = ref(1)
const size = ref(10)

const filtered = computed(() => {
  const kw = filters.keyword.trim().toLowerCase()
  return all.value.filter((item) => {
    if (filters.type !== '' && item.type !== filters.type) return false
    if (filters.status !== '' && item.status !== filters.status) return false
    if (kw) {
      const text = `${item.title || ''} ${item.location || ''} ${item.publisherName || ''}`.toLowerCase()
      if (!text.includes(kw)) return false
    }
    return true
  })
})

const paged = computed(() => filtered.value.slice((page.value - 1) * size.value, page.value * size.value))

async function load() {
  loading.value = true
  try {
    all.value = await getAllItems()
  } catch (e) {
    all.value = []
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
}

function resetFilters() {
  filters.keyword = ''
  filters.type = ''
  filters.status = ''
  page.value = 1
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
    all.value = all.value.filter((i) => i.id !== item.id)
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
          <p class="sub">共 {{ all.length }} 条信息（逻辑删除的信息不在列表中）</p>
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
        placeholder="搜索标题、地点或发布者"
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
      </el-select>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="paged" empty-text="暂无信息">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="标题" min-width="220">
        <template #default="{ row }">
          <span class="link" @click="router.push(`/items/${row.id}`)">{{ row.title }}</span>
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
          <el-button link type="primary" size="small" @click="router.push(`/items/${row.id}`)">查看</el-button>
          <el-button link type="primary" size="small" @click="router.push(`/publish/${row.id}`)">编辑</el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="filtered.length > size" class="pager">
      <el-pagination
        v-model:current-page="page"
        background
        layout="prev, pager, next, total"
        :total="filtered.length"
        :page-size="size"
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
