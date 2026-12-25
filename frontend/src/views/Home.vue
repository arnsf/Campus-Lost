<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getItems } from '../api/item'
import { getCategories } from '../api/category'
import ItemCard from '../components/ItemCard.vue'

const STORAGE_KEY = 'cl_home_query'

const filters = reactive({
  keyword: '',
  type: '',
  categoryId: '',
  status: '',
  page: 1,
  size: 8
})

const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)

function buildParams() {
  const params = { page: filters.page, size: filters.size }
  if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
  if (filters.type !== '') params.type = filters.type
  if (filters.categoryId !== '') params.categoryId = filters.categoryId
  if (filters.status !== '') params.status = filters.status
  return params
}

async function fetchList() {
  loading.value = true
  try {
    const data = await getItems(buildParams())
    list.value = data.records || []
    total.value = data.total || 0
    // 记住筛选条件，从详情页返回时恢复
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify({ ...filters }))
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function search() {
  filters.page = 1
  fetchList()
}

function handleTypeChange() {
  search()
}

function resetFilters() {
  filters.keyword = ''
  filters.type = ''
  filters.categoryId = ''
  filters.status = ''
  search()
}

function handlePageChange(page) {
  filters.page = page
  fetchList()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(async () => {
  const saved = sessionStorage.getItem(STORAGE_KEY)
  if (saved) {
    try {
      const q = JSON.parse(saved)
      Object.keys(filters).forEach((k) => {
        if (q[k] !== undefined) filters[k] = q[k]
      })
    } catch (e) {
      // 忽略损坏的缓存
    }
  }
  try {
    categories.value = await getCategories()
  } catch (e) {
    ElMessage.error('分类加载失败')
  }
  fetchList()
})
</script>

<template>
  <div class="page-container home">
    <section class="banner">
      <div class="banner-text">
        <h1>校园失物招领</h1>
        <p>发布寻物启事与失物招领，凭特征申请认领，发布者审核通过即可取回</p>
      </div>
      <div class="banner-search">
        <el-input
          v-model="filters.keyword"
          size="large"
          placeholder="搜索标题或地点，例如：校园卡、图书馆"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" size="large" @click="search">搜索</el-button>
      </div>
    </section>

    <section class="filter-card">
      <el-radio-group v-model="filters.type" class="type-tabs" @change="handleTypeChange">
        <el-radio-button value="">全部信息</el-radio-button>
        <el-radio-button :value="1">寻物启事</el-radio-button>
        <el-radio-button :value="2">失物招领</el-radio-button>
      </el-radio-group>
      <div class="filter-right">
        <el-select v-model="filters.categoryId" placeholder="全部分类" clearable class="filter-select" @change="search">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="全部状态" clearable class="filter-select" @change="search">
          <el-option label="待认领" :value="0" />
          <el-option label="已认领" :value="1" />
          <el-option label="已关闭" :value="2" />
          <el-option label="已归还" :value="3" />
        </el-select>
        <el-button @click="resetFilters">
          <el-icon><RefreshLeft /></el-icon>
          <span>重置</span>
        </el-button>
      </div>
    </section>

    <div class="result-bar">
      <span>共找到 <strong>{{ total }}</strong> 条信息</span>
      <span v-if="filters.keyword.trim()" class="keyword-tip">关键词：{{ filters.keyword.trim() }}</span>
    </div>

    <div v-loading="loading" class="list-wrap">
      <div v-if="list.length" class="grid">
        <ItemCard v-for="item in list" :key="item.id" :item="item" />
      </div>
      <el-card v-else-if="!loading" shadow="never" class="empty-card">
        <el-empty description="没有找到相关信息，换个关键词或筛选条件试试">
          <el-button type="primary" @click="resetFilters">重置筛选条件</el-button>
        </el-empty>
      </el-card>
      <div v-if="total > filters.size" class="pager">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :total="total"
          :page-size="filters.size"
          :current-page="filters.page"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 28px;
  padding: 32px 40px;
  background: #2456d8;
  border-radius: 18px;
  color: #ffffff;
}

.banner-text h1 {
  margin: 0 0 10px;
  font-size: 28px;
  font-weight: 500;
  letter-spacing: 1px;
}

.banner-text p {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.84);
}

.banner-search {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
  width: 440px;
  max-width: 100%;
}

.banner-search :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.filter-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 20px;
  padding: 14px 18px;
  background: #ffffff;
  border: 1px solid #e8ecf3;
  border-radius: 12px;
  flex-wrap: wrap;
}

.type-tabs :deep(.el-radio-button__inner) {
  padding: 8px 18px;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-select {
  width: 140px;
}

.result-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 20px 2px 12px;
  font-size: 13px;
  color: #6b7280;
}

.result-bar strong {
  color: #2f6bff;
  font-weight: 500;
}

.keyword-tip {
  color: #8a94a6;
}

.list-wrap {
  min-height: 240px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 18px;
}

.empty-card {
  padding: 16px 0;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

@media (max-width: 900px) {
  .banner {
    flex-direction: column;
    align-items: stretch;
    padding: 24px;
  }

  .banner-search {
    width: 100%;
  }
}
</style>
