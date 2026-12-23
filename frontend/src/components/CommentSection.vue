<script setup>
import { computed } from 'vue'
import { formatDateTime, initialOf } from '../utils/format'

const props = defineProps({
  comments: { type: Array, default: () => [] },
  publisherId: { type: Number, default: null }
})

const topComments = computed(() => props.comments.filter((c) => c.parentId === null || c.parentId === undefined))

const repliesMap = computed(() => {
  const map = {}
  props.comments.forEach((c) => {
    if (c.parentId !== null && c.parentId !== undefined) {
      if (!map[c.parentId]) map[c.parentId] = []
      map[c.parentId].push(c)
    }
  })
  return map
})

function isPublisher(comment) {
  return props.publisherId !== null && comment.userId === props.publisherId
}
</script>

<template>
  <section class="comment-section">
    <div class="section-head">
      <h2>
        <el-icon><ChatDotRound /></el-icon>
        <span>留言</span>
        <small>{{ comments.length }} 条</small>
      </h2>
      <p class="head-tip">当前仅展示历史留言，留言发布接口后端暂未开放</p>
    </div>

    <div v-if="!topComments.length" class="comment-empty">
      <el-icon><ChatLineSquare /></el-icon>
      <span>暂无留言</span>
    </div>

    <div v-else class="comment-list">
      <div v-for="comment in topComments" :key="comment.id" class="comment-item">
        <el-avatar :size="36" class="c-avatar">{{ initialOf(comment.nickname) }}</el-avatar>
        <div class="c-main">
          <div class="c-head">
            <span class="c-name">{{ comment.nickname || '已注销用户' }}</span>
            <el-tag v-if="isPublisher(comment)" type="warning" effect="dark" size="small" round>发布者</el-tag>
            <span class="c-time">{{ formatDateTime(comment.createdAt) }}</span>
          </div>
          <div class="c-content">{{ comment.content }}</div>

          <div v-if="repliesMap[comment.id]?.length" class="reply-list">
            <div v-for="reply in repliesMap[comment.id]" :key="reply.id" class="reply-item">
              <el-avatar :size="26" class="r-avatar">{{ initialOf(reply.nickname) }}</el-avatar>
              <div class="r-main">
                <div class="c-head">
                  <span class="c-name">{{ reply.nickname || '已注销用户' }}</span>
                  <el-tag v-if="isPublisher(reply)" type="warning" effect="dark" size="small" round>发布者</el-tag>
                  <span class="c-time">{{ formatDateTime(reply.createdAt) }}</span>
                </div>
                <div class="c-content">{{ reply.content }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.comment-section {
  margin-top: 20px;
  padding: 24px 28px 28px;
  background: #ffffff;
  border: 1px solid #e8ecf3;
  border-radius: 14px;
}

.section-head h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 500;
  color: #1f2937;
}

.section-head h2 small {
  font-size: 13px;
  font-weight: 400;
  color: #8a94a6;
}

.head-tip {
  margin: 0 0 16px;
  font-size: 12px;
  color: #8a94a6;
}

.comment-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 36px 0 12px;
  font-size: 13px;
  color: #a3acbd;
}

.comment-empty .el-icon {
  font-size: 18px;
}

.comment-list {
  margin-top: 8px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 18px 0;
  border-bottom: 1px solid #f0f2f6;
}

.comment-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.c-avatar {
  flex-shrink: 0;
  background: #2f6bff;
  color: #ffffff;
  font-size: 14px;
}

.r-avatar {
  flex-shrink: 0;
  background: #8fa8e8;
  color: #ffffff;
  font-size: 12px;
}

.c-main {
  flex: 1;
  min-width: 0;
}

.c-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.c-name {
  font-size: 13px;
  font-weight: 500;
  color: #1f2937;
}

.c-time {
  font-size: 12px;
  color: #a3acbd;
}

.c-content {
  margin: 6px 0 4px;
  font-size: 14px;
  line-height: 1.75;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-list {
  margin-top: 12px;
  padding: 4px 14px;
  background: #f8fafd;
  border-radius: 10px;
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #eef0f5;
}

.reply-item:last-child {
  border-bottom: none;
}

.r-main {
  flex: 1;
  min-width: 0;
}
</style>
