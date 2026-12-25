<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { typeLabel, typeColor, statusLabel, statusColor, categoryName } from '../utils/dict'
import { formatDateTime } from '../utils/format'

const props = defineProps({
  item: { type: Object, required: true }
})

const router = useRouter()

// 列表接口返回 coverUrl（首图相对路径 /upload/...），无图时按分类展示占位图标
const CATEGORY_ICONS = {
  1: 'Postcard',
  2: 'Key',
  3: 'Monitor',
  4: 'Reading',
  5: 'ShoppingBag',
  6: 'Box'
}

const icon = computed(() => CATEGORY_ICONS[props.item.categoryId] || 'Box')
const categoryText = computed(() => props.item.categoryName || categoryName(props.item.categoryId))

// 封面图加载失败（文件被清理、网络异常等）时回退到分类占位图标
const coverFailed = ref(false)
watch(
  () => props.item.coverUrl,
  () => {
    coverFailed.value = false
  }
)
const coverUrl = computed(() => props.item.coverUrl || '')
const showCover = computed(() => !!coverUrl.value && !coverFailed.value)

function goDetail() {
  router.push(`/items/${props.item.id}`)
}
</script>

<template>
  <article class="item-card" @click="goDetail">
    <div class="cover">
      <img
        v-if="showCover"
        class="cover-img"
        :src="coverUrl"
        :alt="item.title || '物品图片'"
        loading="lazy"
        @error="coverFailed = true"
      />
      <div v-else class="cover-empty">
        <el-icon><component :is="icon" /></el-icon>
        <span>{{ categoryText }}</span>
      </div>
      <el-tag class="tag-type" :type="typeColor(item.type)" effect="dark" size="small" round>
        {{ typeLabel(item.type) }}
      </el-tag>
      <el-tag class="tag-status" :type="statusColor(item.status)" effect="light" size="small" round>
        {{ statusLabel(item.status) }}
      </el-tag>
    </div>
    <div class="body">
      <h3 class="title" :title="item.title">{{ item.title }}</h3>
      <div class="meta-row">
        <span class="category">{{ categoryText }}</span>
        <span class="location" :title="item.location">
          <el-icon><Location /></el-icon>
          <span>{{ item.location }}</span>
        </span>
      </div>
      <div class="footer">
        <span class="publisher">
          <el-icon><User /></el-icon>
          <span>{{ item.publisherName || '未知用户' }}</span>
        </span>
        <span class="time">{{ formatDateTime(item.eventTime || item.createdAt) }}</span>
      </div>
    </div>
  </article>
</template>

<style scoped>
.item-card {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border: 1px solid #e8ecf3;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.item-card:hover {
  transform: translateY(-3px);
  border-color: #c9d8ff;
  box-shadow: 0 10px 24px rgba(31, 58, 110, 0.1);
}

.cover {
  position: relative;
  height: 150px;
  overflow: hidden;
  background: linear-gradient(135deg, #eef3ff 0%, #e6edfb 100%);
}

.cover-img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.item-card:hover .cover-img {
  transform: scale(1.04);
}

.cover-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 100%;
  color: #7f97d6;
  font-size: 13px;
}

.cover-empty .el-icon {
  font-size: 40px;
}

.tag-type {
  position: absolute;
  top: 10px;
  left: 10px;
}

.tag-status {
  position: absolute;
  top: 10px;
  right: 10px;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px 16px 16px;
}

.title {
  margin: 0;
  min-height: 44px;
  font-size: 15px;
  font-weight: 500;
  line-height: 22px;
  color: #1f2937;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #6b7280;
}

.category {
  flex-shrink: 0;
  padding: 2px 8px;
  border-radius: 999px;
  background: #eef3ff;
  color: #2f5fd0;
  font-size: 12px;
  line-height: 18px;
}

.location {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.location span {
  overflow: hidden;
  text-overflow: ellipsis;
}

.footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px dashed #e8ecf3;
  font-size: 12px;
  color: #8a94a6;
}

.publisher {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.time {
  flex-shrink: 0;
}
</style>
