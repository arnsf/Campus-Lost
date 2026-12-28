<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllItems, deleteItem, closeItem } from '../api/item'
import { useUserStore } from '../stores/user'
import { typeLabel, typeColor, statusLabel, statusColor, categoryName } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const all = ref([])
const filters = reactive({ keyword: '', type: '', status: '' })
const page = ref(1)
const size = ref(8)

const filtered = computed(() => {
  const kw = filters.keyword.trim().toLowerCase()
  return all.value.filter((item) => {
    if (filters.type !== '' && item.type !== filters.type) return false
    if (filters.status !== '' && item.status !== filters.status) return false
    if (kw) {
      const text = `${item.title || ''} ${item.location || ''}`.toLowerCase()
      if (!text.includes(kw)) return false
    }
    return true
  })
})

const paged = computed(() => filtered.value.slice((page.value - 1) * size.value, page.value * size.value))

async function load() {
  loading.value = true
  try {
    const items = await getAllItems()
    all.value = items.filter((item) => item.userId === userStore.profile?.id)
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

async function closeAction(item) {
  try {
    await ElMessageBox.confirm(
      `确定关闭「${item.title}」吗？关闭后不再接受认领申请，待审核的认领申请会被自动拒绝。`,
      '关闭信息',
      {
        type: 'warning',
        confirmButtonText: '确定关闭',
        cancelButtonText: '取消'
      }
    )
  } catch (e) {
    return
  }
  try {
    await closeItem(item.id)
    ElMessage.success('信息已关闭')
    item.status = 2
  } catch (e) {
    // 错误提示已由拦截器统一处理
  }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.title}」吗？删除后将不再展示。`, '删除信息', {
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
  <div class="page-container my-items-page">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <div>
            <h1>我的发布</h1>
            <p class="sub">共 {{ all.length }} 条。后端暂未提供“我的发布”接口，当前为拉取全部信息后按发布人过滤的结果。</p>
          </div>
          <el-button type="primary" @click="router.push('/publish')">
            <el-icon><Plus /></el-icon>
            <span>发布信息</span>
          </el-button>
        </div>
      </template>

      <div class="filters">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索标题或地点"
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
        <el-button @click="resetFilters">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="paged" class="table" empty-text="还没有发布过信息">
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
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusColor(row.status)" size="small" round>{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="router.push(`/items/${row.id}`)">查看</el-button>
            <el-button link type="primary" size="small" @click="router.push(`/publish/${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 0" link type="warning" size="small" @click="closeAction(row)">关闭</el-button>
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
  </div>
</template>

<style scoped>
.my-items-page {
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
