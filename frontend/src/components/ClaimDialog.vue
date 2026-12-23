<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { submitClaim } from '../api/claim'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  itemId: { type: Number, required: true },
  itemTitle: { type: String, default: '' },
  prefillReason: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'submitted'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref()
const submitting = ref(false)
const form = reactive({ reason: '' })

// 后端 ClaimDTO：reason 必填，最长 2000 字符
const rules = {
  reason: [
    { required: true, message: '请填写认领理由，描述物品特征作为凭证', trigger: 'blur' },
    { min: 5, max: 2000, message: '认领理由需为 5-2000 个字符', trigger: 'blur' }
  ]
}

watch(
  () => props.modelValue,
  (val) => {
    if (val) {
      form.reason = props.prefillReason || ''
      formRef.value?.clearValidate()
    }
  }
)

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await submitClaim(props.itemId, { reason: form.reason.trim() })
    ElMessage.success('认领申请已提交，请等待发布者审核')
    visible.value = false
    emit('submitted')
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <el-dialog v-model="visible" title="申请认领" width="520px" :close-on-click-modal="false" append-to-body>
    <div class="claim-item">
      <span class="label">认领物品</span>
      <span class="title">{{ itemTitle }}</span>
    </div>
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="请填写只有失主才知道的物品特征作为凭证"
      description="例如：颜色、贴纸、划痕、内部物品、卡片尾号等。发布者会据此审核，描述越具体越容易通过。"
      class="tip"
    />
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
      <el-form-item label="认领理由" prop="reason">
        <el-input
          v-model="form.reason"
          type="textarea"
          :rows="5"
          maxlength="2000"
          show-word-limit
          placeholder="请描述物品特征，说明为什么这是你的物品"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.claim-item {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 14px;
}

.claim-item .label {
  flex-shrink: 0;
  color: #8a94a6;
  font-size: 13px;
}

.claim-item .title {
  color: #1f2937;
  font-weight: 500;
  line-height: 1.5;
}

.tip {
  margin-bottom: 16px;
}

.form {
  margin-bottom: -8px;
}
</style>
