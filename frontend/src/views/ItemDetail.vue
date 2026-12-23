<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getItem, deleteItem } from '../api/item'
import { getMyClaims } from '../api/claim'
import { useUserStore } from '../stores/user'
import { typeLabel, typeColor, statusLabel, statusColor, categoryName } from '../utils/dict'
import { formatDateTime } from '../utils/format'
import ClaimDialog from '../components/ClaimDialog.vue'
import ClaimAuditDialog from '../components/ClaimAuditDialog.vue'
import CommentSection from '../components/CommentSection.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const item = ref(null)
const loading = ref(true)
const notFound = ref(false)
const activeImage = ref(0)
const claimDialogVisible = ref(false)
const auditDialogVisible = ref(false)
const myClaims = ref([])

const itemId = computed(() => Number(route.params.id))
const images = computed(() => item.value?.images || [])
const isOwner = computed(() => !!item.value && userStore.profile?.id === item.value.userId)
const canManage = computed(() => isOwner.value || userStore.isAdmin)
const myClaim = computed(() => myClaims.value.find((c) => c.itemId === item.value?.id) || null)
const categoryText = computed(() => item.value?.categoryName || categoryName(item.value?.categoryId))

async function loadMyClaims() {
  if (!userStore.isLogin) {
    myClaims.value = []
    return
  }
  try {
    myClaims.value = (await getMyClaims()) || []
  } catch (e) {
    myClaims.value = []
  }
}

// silent=true 用于审核 / 认领提交后的静默刷新，避免整页骨架屏把弹窗卸载重建
async function fetchDetail(silent = false) {
  if (!silent) loading.value = true
  try {
    const [detail] = await Promise.all([getItem(itemId.value), loadMyClaims()])
    item.value = detail
    notFound.value = false
    if (activeImage.value >= (detail.images?.length || 0)) activeImage.value = 0
  } catch (e) {
    if (!silent) {
      item.value = null
      notFound.value = true
    }
  } finally {
    if (!silent) loading.value = false
  }
}

onMounted(() => fetchDetail())
watch(
  () => route.params.id,
  (val) => {
    if (val) {
      activeImage.value = 0
      fetchDetail()
    }
  }
)

function goBack() {
  if (window.history.state && window.history.state.back) {
    router.back()
  } else {
    router.push('/')
  }
}

function openClaim() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再申请认领')
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  claimDialogVisible.value = true
}

async function removeItem() {
  try {
    await ElMessageBox.confirm('删除后该信息将不再展示（逻辑删除），确定删除吗？', '删除信息', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    })
  } catch (e) {
    return
  }
  try {
    await deleteItem(item.value.id)
    ElMessage.success('删除成功')
    router.replace(userStore.isAdmin && !isOwner.value ? '/admin/items' : '/my-items')
  } catch (e) {
    // 错误提示已由拦截器统一处理
  }
}
</script>

<template>
  <div class="page-container detail-page">
    <div class="back-bar">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </el-button>
    </div>

    <el-card v-if="loading" shadow="never" class="state-card">
      <el-skeleton :rows="8" animated />
    </el-card>

    <el-card v-else-if="notFound || !item" shadow="never" class="state-card">
      <el-empty description="物品信息不存在或已下架">
        <el-button type="primary" @click="router.replace('/')">返回首页</el-button>
      </el-empty>
    </el-card>

    <template v-else>
      <el-card shadow="never" class="main-card">
        <div class="detail-grid">
          <div class="gallery">
            <div class="main-image">
              <el-image
                v-if="images.length"
                :src="images[activeImage]"
                :preview-src-list="images"
                :initial-index="activeImage"
                fit="contain"
                hide-on-click-modal
                preview-teleported
              />
              <div v-else class="no-image">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </div>
            <div v-if="images.length > 1" class="thumbs">
              <img
                v-for="(img, index) in images"
                :key="index"
                :src="img"
                :class="{ active: index === activeImage }"
                alt="物品图片"
                @click="activeImage = index"
              />
            </div>
          </div>

          <div class="info">
            <div class="info-tags">
              <el-tag :type="typeColor(item.type)" effect="dark" round>{{ typeLabel(item.type) }}</el-tag>
              <el-tag :type="statusColor(item.status)" effect="light" round>{{ statusLabel(item.status) }}</el-tag>
              <el-tag v-if="isOwner" type="primary" effect="plain" round>我发布的</el-tag>
            </div>
            <h1 class="info-title">{{ item.title }}</h1>

            <el-descriptions :column="1" class="info-desc">
              <el-descriptions-item label="物品分类">{{ categoryText }}</el-descriptions-item>
              <el-descriptions-item :label="item.type === 1 ? '丢失地点' : '拾获地点'">{{ item.location }}</el-descriptions-item>
              <el-descriptions-item :label="item.type === 1 ? '丢失时间' : '拾获时间'">{{ formatDateTime(item.eventTime) }}</el-descriptions-item>
              <el-descriptions-item label="发布时间">{{ formatDateTime(item.createdAt) }}</el-descriptions-item>
              <el-descriptions-item label="发布者">{{ item.publisherName || '未知用户' }}</el-descriptions-item>
              <el-descriptions-item label="联系方式">
                <span v-if="item.contact">{{ item.contact }}</span>
                <span v-else class="muted">未填写</span>
              </el-descriptions-item>
            </el-descriptions>

            <div class="actions">
              <!-- 认领人视角：招领信息且非本人发布 -->
              <template v-if="item.type === 2 && !isOwner">
                <template v-if="item.status === 0">
                  <template v-if="!userStore.isLogin">
                    <el-button type="primary" size="large" @click="openClaim">登录后申请认领</el-button>
                    <p class="action-tip">登录后填写物品特征作为认领凭证，由发布者审核</p>
                  </template>
                  <template v-else-if="!myClaim">
                    <el-button type="primary" size="large" @click="openClaim">
                      <el-icon><Pointer /></el-icon>
                      <span>申请认领</span>
                    </el-button>
                    <p class="action-tip">请描述物品特征作为认领凭证，由发布者审核</p>
                  </template>
                  <template v-else-if="myClaim.status === 0">
                    <el-button type="warning" plain size="large" disabled>认领申请审核中</el-button>
                    <p class="action-tip">你已提交认领申请，请等待发布者审核</p>
                  </template>
                  <template v-else-if="myClaim.status === 1">
                    <el-button type="success" plain size="large" disabled>认领成功</el-button>
                    <p class="action-tip">发布者已通过你的认领申请，请按联系方式取回物品</p>
                  </template>
                  <template v-else>
                    <el-alert
                      type="error"
                      :closable="false"
                      show-icon
                      class="reject-alert"
                      :title="`认领申请被拒绝：${myClaim.rejectReason || '发布者未说明原因'}`"
                      description="你可以补充更详细的物品特征作为凭证后重新提交申请。"
                    />
                    <el-button type="primary" size="large" @click="openClaim">补充凭证重新申请</el-button>
                  </template>
                </template>
                <template v-else>
                  <el-alert
                    :type="item.status === 1 ? 'success' : 'info'"
                    :closable="false"
                    show-icon
                    :title="item.status === 1 ? '该物品已被认领' : '该信息已关闭'"
                    :description="item.status === 1 ? '已认领的物品不再接受新的认领申请。' : '该信息已关闭，不再接受认领申请。'"
                  />
                </template>
              </template>

              <!-- 寻物启事：非发布者视角 -->
              <el-alert
                v-else-if="item.type === 1 && !canManage"
                type="info"
                :closable="false"
                show-icon
                title="这是一条寻物启事"
                description="如果你捡到了这件物品，请通过上方联系方式直接联系发布者。"
              />

              <!-- 发布者 / 管理员操作区 -->
              <div v-if="canManage" class="manage-actions">
                <el-button v-if="item.type === 2" type="primary" @click="auditDialogVisible = true">
                  <el-icon><List /></el-icon>
                  <span>认领申请</span>
                </el-button>
                <el-button @click="router.push(`/publish/${item.id}`)">
                  <el-icon><Edit /></el-icon>
                  <span>编辑</span>
                </el-button>
                <el-button type="danger" plain @click="removeItem">删除</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="desc-block">
          <h2>详细描述</h2>
          <p v-if="item.description" class="desc-text">{{ item.description }}</p>
          <p v-else class="desc-text muted">发布者没有填写详细描述</p>
        </div>
      </el-card>

      <CommentSection
        :item-id="item.id"
        :comments="item.comments || []"
        :publisher-id="item.userId"
        @refresh="() => fetchDetail(true)"
      />

      <ClaimDialog
        v-model="claimDialogVisible"
        :item-id="item.id"
        :item-title="item.title"
        :prefill-reason="myClaim?.reason || ''"
        @submitted="() => fetchDetail(true)"
      />
      <ClaimAuditDialog
        v-model="auditDialogVisible"
        :item-id="item.id"
        :item-title="item.title"
        @changed="() => fetchDetail(true)"
      />
    </template>
  </div>
</template>

<style scoped>
.detail-page {
  padding-bottom: 12px;
}

.back-bar {
  margin-bottom: 10px;
}

.state-card {
  padding: 12px 0;
}

.main-card {
  padding: 6px 4px;
}

.detail-grid {
  display: flex;
  gap: 32px;
  align-items: flex-start;
}

.gallery {
  width: 440px;
  flex-shrink: 0;
}

.main-image {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 320px;
  background: #f4f6fb;
  border: 1px solid #eef0f5;
  border-radius: 12px;
  overflow: hidden;
}

.main-image .el-image {
  width: 100%;
  height: 100%;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #a3acbd;
  font-size: 13px;
}

.no-image .el-icon {
  font-size: 40px;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.thumbs img {
  width: 68px;
  height: 52px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid transparent;
  cursor: pointer;
  opacity: 0.72;
  transition: all 0.15s ease;
}

.thumbs img:hover {
  opacity: 1;
}

.thumbs img.active {
  border-color: #2f6bff;
  opacity: 1;
}

.info {
  flex: 1;
  min-width: 0;
}

.info-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.info-title {
  margin: 0 0 14px;
  font-size: 22px;
  font-weight: 500;
  line-height: 1.45;
  color: #1f2937;
  word-break: break-word;
}

.info-desc {
  margin-bottom: 18px;
}

.info-desc :deep(.el-descriptions__label) {
  width: 76px;
  color: #8a94a6;
  font-weight: 400;
}

.info-desc :deep(.el-descriptions__content) {
  color: #374151;
}

.muted {
  color: #a3acbd;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-start;
}

.action-tip {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.reject-alert {
  width: 100%;
}

.manage-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.desc-block {
  margin-top: 28px;
  padding-top: 22px;
  border-top: 1px solid #f0f2f6;
}

.desc-block h2 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.desc-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.9;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-word;
}

@media (max-width: 900px) {
  .detail-grid {
    flex-direction: column;
  }

  .gallery {
    width: 100%;
  }

  .main-image {
    height: 260px;
  }
}
</style>
