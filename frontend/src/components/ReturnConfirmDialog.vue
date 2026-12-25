<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { confirmReturn } from '../api/return'
import { getItemClaims } from '../api/claim'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  itemId: { type: Number, required: true },
  itemType: { type: Number, default: 2 },
  itemTitle: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'confirmed'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isLost = computed(() => props.itemType === 1)

const formRef = ref()
const submitting = ref(false)
const loadingClaim = ref(false)
// 该信息已审核通过的认领申请（有则确认归还时自动关联，归还人为认领人）
const approvedClaim = ref(null)

// 归还方式候选：寻物启事多为自行找回/他人送还，失物招领多为线下交付；均可自行输入
const methodOptions = computed(() =>
  isLost.value
    ? ['自行找回', '他人送还', '线下交付', '邮寄', '其他']
    : ['线下交付', '邮寄', '其他']
)

const form = reactive({
  returnTime: '',
  method: '',
  remark: ''
})

// 后端 ReturnDTO：method ≤ 50，remark ≤ 500，returnTime 选填
const rules = {
  method: [{ max: 50, message: '归还方式不能超过 50 个字符', trigger: 'blur' }],
  remark: [{ max: 500, message: '备注不能超过 500 个字符', trigger: 'blur' }]
}

function nowString() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

async function loadApprovedClaim() {
  approvedClaim.value = null
  if (!props.itemId) return
  loadingClaim.value = true
  try {
    const claims = (await getItemClaims(props.itemId)) || []
    approvedClaim.value = claims.find((c) => c.status === 1) || null
  } catch (e) {
    approvedClaim.value = null
  } finally {
    loadingClaim.value = false
  }
}

watch(
  () => props.modelValue,
  (val) => {
    if (!val) return
    form.returnTime = nowString()
    form.method = isLost.value ? '自行找回' : '线下交付'
    form.remark = ''
    formRef.value?.clearValidate()
    loadApprovedClaim()
  }
)

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      returnTime: form.returnTime || null,
      method: form.method?.trim() || null,
      remark: form.remark?.trim() || null
    }
    if (approvedClaim.value?.id) payload.claimId = approvedClaim.value.id
    await confirmReturn(props.itemId, payload)
    ElMessage.success(isLost.value ? '已确认找回，信息标记为「已归还」' : '已确认归还，信息标记为「已归还」')
    visible.value = false
    emit('confirmed')
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="isLost ? '确认已找回' : '确认归还'"
    width="560px"
    :close-on-click-modal="false"
    append-to-body
  >
    <div class="dialog-sub">
      <span class="label">物品信息</span>
      <span class="title">{{ itemTitle }}</span>
    </div>

    <el-alert
      type="warning"
      :closable="false"
      show-icon
      class="tip"
      :title="isLost ? '确认后该寻物启事将标记为「已归还」' : '确认后该招领信息将标记为「已归还」'"
      :description="
        isLost
          ? '表示物品已经找回，信息完成结案；确认后不可撤销，也不能再提交认领申请。'
          : '表示物品已交还失主，信息完成结案；确认后不可撤销。'
      "
    />

    <div v-if="approvedClaim" class="claim-tip">
      <el-icon><InfoFilled /></el-icon>
      <span>
        将关联已通过的认领申请：<strong>{{ approvedClaim.claimUserName || '认领人' }}</strong>
        ，归还人记为认领人
      </span>
    </div>
    <div v-else-if="loadingClaim" class="claim-tip muted">
      <el-icon><Loading /></el-icon>
      <span>正在检查是否有已通过的认领申请…</span>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
      <el-form-item :label="isLost ? '找回时间（选填）' : '归还时间（选填）'">
        <el-date-picker
          v-model="form.returnTime"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          :placeholder="isLost ? '默认当前时间，可修改为实际找回时间' : '默认当前时间，可修改为实际归还时间'"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item :label="isLost ? '找回方式（选填）' : '归还方式（选填）'" prop="method">
        <el-select
          v-model="form.method"
          filterable
          allow-create
          default-first-option
          clearable
          :placeholder="isLost ? '选择或输入找回方式' : '选择或输入归还方式'"
          style="width: 100%"
        >
          <el-option v-for="m in methodOptions" :key="m" :label="m" :value="m" />
        </el-select>
      </el-form-item>

      <el-form-item :label="isLost ? '备注 / 凭证说明（选填）' : '备注 / 凭证说明（选填）'" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          :placeholder="
            isLost
              ? '例如：已与拾到者见面取回并核对证件尾号；自行在图书馆找到'
              : '例如：已当面交付失主并核对证件尾号；通过快递寄回'
          "
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="success" :loading="submitting" @click="submit">
        {{ isLost ? '确认已找回' : '确认归还' }}
      </el-button>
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
  word-break: break-word;
}

.tip {
  margin-bottom: 14px;
}

.claim-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 14px;
  padding: 8px 12px;
  background: #eef3ff;
  border-radius: 8px;
  font-size: 13px;
  color: #2f5fd0;
  line-height: 1.6;
}

.claim-tip.muted {
  background: #f4f6fb;
  color: #8a94a6;
}

.form {
  margin-top: 4px;
}
</style>
