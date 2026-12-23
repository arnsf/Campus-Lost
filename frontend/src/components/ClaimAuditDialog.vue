<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getItemClaims, auditClaim } from '../api/claim'
import { claimStatusLabel, claimStatusColor } from '../utils/dict'
import { formatDateTime, initialOf } from '../utils/format'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  itemId: { type: Number, required: true },
  itemTitle: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'changed'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const auditingId = ref(null)
const claims = ref([])

async function loadClaims() {
  loading.value = true
  try {
    claims.value = (await getItemClaims(props.itemId)) || []
  } catch (e) {
    claims.value = []
  } finally {
    loading.value = false
  }
}

watch(
  () => props.modelValue,
  (val) => {
    if (val) loadClaims()
  }
)

async function approve(claim) {
  try {
    await ElMessageBox.confirm(
      `通过后物品状态将变为「已认领」，其他待审核的申请会自动拒绝。确定通过「${claim.claimUserName || '该同学'}」的认领申请吗？`,
      '通过认领申请',
      { type: 'success', confirmButtonText: '确定通过', cancelButtonText: '再看看' }
    )
  } catch (e) {
    return
  }
  auditingId.value = claim.id
  try {
    await auditClaim(claim.id, { status: 1 })
    ElMessage.success('已通过认领申请')
    emit('changed')
    await loadClaims()
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    auditingId.value = null
  }
}

async function reject(claim) {
  let reason = ''
  try {
    const res = await ElMessageBox.prompt(
      '请填写拒绝原因，申请人可补充凭证后重新提交申请。',
      '拒绝认领申请',
      {
        confirmButtonText: '确定拒绝',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '例如：描述的特征与物品不符，请补充物品内部细节',
        inputValidator: (val) => {
          const text = String(val || '').trim()
          if (!text) return '请填写拒绝原因'
          if (text.length > 255) return '拒绝原因不能超过 255 个字符'
          return true
        }
      }
    )
    reason = res.value.trim()
  } catch (e) {
    return
  }
  auditingId.value = claim.id
  try {
    await auditClaim(claim.id, { status: 2, rejectReason: reason })
    ElMessage.success('已拒绝该认领申请')
    emit('changed')
    await loadClaims()
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    auditingId.value = null
  }
}
</script>

<template>
  <el-dialog v-model="visible" title="认领申请审核" width="620px" append-to-body>
    <div class="dialog-sub">
      <span class="label">物品信息</span>
      <span class="title">{{ itemTitle }}</span>
    </div>

    <div v-loading="loading" class="claim-list">
      <el-empty v-if="!loading && !claims.length" description="还没有人提交认领申请" :image-size="80" />
      <div v-for="claim in claims" :key="claim.id" class="claim-item">
        <div class="claim-head">
          <el-avatar :size="32" class="avatar">{{ initialOf(claim.claimUserName) }}</el-avatar>
          <div class="claimant">
            <strong>{{ claim.claimUserName || '未知用户' }}</strong>
          </div>
          <el-tag :type="claimStatusColor(claim.status)" size="small" round>{{ claimStatusLabel(claim.status) }}</el-tag>
        </div>
        <div class="claim-reason">{{ claim.reason }}</div>
        <div v-if="claim.status === 2 && claim.rejectReason" class="reject-reason">
          拒绝原因：{{ claim.rejectReason }}
        </div>
        <div class="claim-foot">
          <span class="time">申请时间：{{ formatDateTime(claim.createdAt) }}</span>
          <span v-if="claim.auditTime" class="time">审核时间：{{ formatDateTime(claim.auditTime) }}</span>
          <span v-if="claim.auditUserName" class="time">审核人：{{ claim.auditUserName }}</span>
          <div v-if="claim.status === 0" class="claim-actions">
            <el-button type="danger" plain size="small" :loading="auditingId === claim.id" @click="reject(claim)">拒绝</el-button>
            <el-button type="primary" size="small" :loading="auditingId === claim.id" @click="approve(claim)">通过</el-button>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.dialog-sub {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 14px;
}

.dialog-sub .label {
  flex-shrink: 0;
  color: #8a94a6;
  font-size: 13px;
}

.dialog-sub .title {
  color: #1f2937;
  font-weight: 500;
  line-height: 1.5;
}

.claim-list {
  min-height: 120px;
  max-height: 460px;
  overflow-y: auto;
}

.claim-item {
  padding: 14px 16px;
  margin-bottom: 12px;
  background: #f8fafd;
  border: 1px solid #e8ecf3;
  border-radius: 10px;
}

.claim-item:last-child {
  margin-bottom: 0;
}

.claim-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  background: #2f6bff;
  color: #ffffff;
  font-size: 13px;
  flex-shrink: 0;
}

.claimant {
  display: flex;
  align-items: baseline;
  gap: 6px;
  flex: 1;
  min-width: 0;
}

.claimant strong {
  font-weight: 500;
  color: #1f2937;
}

.claim-reason {
  margin: 10px 0 0;
  padding: 10px 12px;
  background: #ffffff;
  border: 1px solid #eef0f5;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-word;
}

.reject-reason {
  margin-top: 8px;
  font-size: 12px;
  color: #c45656;
  line-height: 1.6;
}

.claim-foot {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 16px;
  margin-top: 10px;
}

.time {
  font-size: 12px;
  color: #8a94a6;
}

.claim-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}
</style>
