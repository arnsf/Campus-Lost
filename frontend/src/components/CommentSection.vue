<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addComment, deleteComment } from '../api/comment'
import { useUserStore } from '../stores/user'
import { formatDateTime, initialOf } from '../utils/format'

const props = defineProps({
  itemId: { type: Number, required: true },
  comments: { type: Array, default: () => [] },
  publisherId: { type: Number, default: null }
})
const emit = defineEmits(['refresh'])

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const content = ref('')
const submitting = ref(false)
const replyTarget = ref(null)
const replyContent = ref('')
const replySubmitting = ref(false)
const deletingId = ref(null)

const topComments = computed(() => props.comments.filter((c) => c.parentId === null || c.parentId === undefined))

const commentMap = computed(() => {
  const map = {}
  props.comments.forEach((c) => {
    map[c.id] = c
  })
  return map
})

// 向上找到所属顶层留言 id（最多两层，带防环保护）
function topLevelIdOf(comment) {
  let current = comment
  let guard = 0
  while (current && current.parentId !== null && current.parentId !== undefined && guard < 10) {
    const parent = commentMap.value[current.parentId]
    if (!parent) break
    current = parent
    guard += 1
  }
  return current?.id
}

// 二级及以上的回复统一归到其顶层留言下展示
const repliesMap = computed(() => {
  const map = {}
  props.comments.forEach((c) => {
    if (c.parentId === null || c.parentId === undefined) return
    const rootId = topLevelIdOf(c)
    if (!rootId) return
    if (!map[rootId]) map[rootId] = []
    map[rootId].push(c)
  })
  return map
})

function isPublisher(comment) {
  if (typeof comment.isPublisher === 'boolean') return comment.isPublisher
  return props.publisherId !== null && comment.userId === props.publisherId
}

function canDelete(comment) {
  return userStore.isLogin && (userStore.isAdmin || comment.userId === userStore.profile?.id)
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: route.fullPath } })
}

async function submitComment() {
  const text = content.value.trim()
  if (!text) {
    ElMessage.warning('请输入留言内容')
    return
  }
  submitting.value = true
  try {
    await addComment(props.itemId, { content: text })
    content.value = ''
    ElMessage.success('留言已发表')
    emit('refresh')
  } catch (e) {
    // 错误提示已由拦截器统一处理
  } finally {
    submitting.value = false
  }
}

function startReply(comment) {
  if (!userStore.isLogin) {
    goLogin()
    return
  }
  replyTarget.value = comment
  replyContent.value = ''
}

function cancelReply() {
  replyTarget.value = null
  replyContent.value = ''
}

async function submitReply() {
  const target = replyTarget.value
  if (!target) return
  const text = replyContent.value.trim()
  if (!text) {
    ElMessage.warning('请输入回复内容')
    return
  }
  const payload = `@${target.nickname || '用户'} ${text}`
  if (payload.length > 500) {
    ElMessage.warning('回复内容不能超过 500 个字符')
    return
  }
  replySubmitting.value = true
  try {
    // 回复二级回复时挂到同一顶层留言下，避免出现超出两级的孤儿回复
    await addComment(props.itemId, { content: payload, parentId: topLevelIdOf(target) })
    ElMessage.success('回复已发表')
    cancelReply()
    emit('refresh')
  } catch (e) {
    // 错误提示已由拦截器统一处理
  } finally {
    replySubmitting.value = false
  }
}

async function removeComment(comment) {
  try {
    await ElMessageBox.confirm('确定删除这条留言吗？删除顶层留言会一并删除其回复。', '删除留言', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    })
  } catch (e) {
    return
  }
  deletingId.value = comment.id
  try {
    await deleteComment(comment.id)
    ElMessage.success('留言已删除')
    const target = replyTarget.value
    if (target && (target.id === comment.id || (comment.parentId == null && topLevelIdOf(target) === comment.id))) {
      cancelReply()
    }
    emit('refresh')
  } catch (e) {
    // 错误提示已由拦截器统一处理
  } finally {
    deletingId.value = null
  }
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
      <p class="head-tip">登录后可发表留言；发布者可回复，本人或管理员可删除留言</p>
    </div>

    <!-- 发表留言 -->
    <div v-if="userStore.isLogin" class="editor">
      <el-avatar :size="36" class="c-avatar">{{ initialOf(userStore.displayName) }}</el-avatar>
      <div class="editor-main">
        <el-input
          v-model="content"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="写下你的留言，例如物品特征线索、拾获/丢失经过等"
        />
        <div class="editor-actions">
          <el-button type="primary" :loading="submitting" :disabled="!content.trim()" @click="submitComment">
            发表留言
          </el-button>
        </div>
      </div>
    </div>
    <div v-else class="login-tip">
      <el-icon><ChatLineSquare /></el-icon>
      <span>登录后即可发表留言</span>
      <el-button type="primary" link @click="goLogin">去登录</el-button>
    </div>

    <!-- 回复编辑器 -->
    <div v-if="replyTarget" class="editor reply-editor">
      <el-avatar :size="36" class="c-avatar">{{ initialOf(userStore.displayName) }}</el-avatar>
      <div class="editor-main">
        <div class="reply-title">
          <span>回复 @{{ replyTarget.nickname || '已注销用户' }}</span>
          <el-button link @click="cancelReply">取消</el-button>
        </div>
        <el-input
          v-model="replyContent"
          type="textarea"
          :rows="3"
          maxlength="490"
          show-word-limit
          :placeholder="`回复 ${replyTarget.nickname || '该用户'}`"
        />
        <div class="editor-actions">
          <el-button type="primary" :loading="replySubmitting" :disabled="!replyContent.trim()" @click="submitReply">
            发表回复
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="!topComments.length" class="comment-empty">
      <el-icon><ChatLineSquare /></el-icon>
      <span>暂无留言，来发表第一条留言吧</span>
    </div>

    <div v-else class="comment-list">
      <div v-for="comment in topComments" :key="comment.id" class="comment-item">
        <el-avatar :size="36" class="c-avatar">{{ initialOf(comment.nickname) }}</el-avatar>
        <div class="c-main">
          <div class="c-head">
            <span class="c-name">{{ comment.nickname || '已注销用户' }}</span>
            <el-tag v-if="isPublisher(comment)" type="warning" effect="dark" size="small" round>发布者</el-tag>
            <span class="c-time">{{ formatDateTime(comment.createdAt) }}</span>
            <span class="c-ops">
              <el-button
                v-if="userStore.isLogin && comment.userId !== userStore.profile?.id"
                link
                type="primary"
                size="small"
                @click="startReply(comment)"
              >
                回复
              </el-button>
              <el-button
                v-if="canDelete(comment)"
                link
                type="danger"
                size="small"
                :loading="deletingId === comment.id"
                @click="removeComment(comment)"
              >
                删除
              </el-button>
            </span>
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
                  <span class="c-ops">
                    <el-button
                      v-if="userStore.isLogin && reply.userId !== userStore.profile?.id"
                      link
                      type="primary"
                      size="small"
                      @click="startReply(reply)"
                    >
                      回复
                    </el-button>
                    <el-button
                      v-if="canDelete(reply)"
                      link
                      type="danger"
                      size="small"
                      :loading="deletingId === reply.id"
                      @click="removeComment(reply)"
                    >
                      删除
                    </el-button>
                  </span>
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

.editor {
  display: flex;
  gap: 12px;
  padding: 14px;
  margin-bottom: 14px;
  background: #f8fafd;
  border: 1px solid #eef0f5;
  border-radius: 12px;
}

.editor-main {
  flex: 1;
  min-width: 0;
}

.editor-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.reply-editor {
  border-color: #d6e2ff;
  background: #f3f7ff;
}

.reply-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #2f5fd0;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 16px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #6b7280;
  background: #f8fafd;
  border: 1px dashed #dfe5ef;
  border-radius: 12px;
}

.login-tip .el-icon {
  font-size: 16px;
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

.c-ops {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  margin-left: auto;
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

@media (max-width: 640px) {
  .comment-section {
    padding: 18px 16px 20px;
  }
}
</style>
