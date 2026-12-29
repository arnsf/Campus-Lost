<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { changePassword } from '../api/auth'
import { uploadImage } from '../api/upload'
import { USER_ROLE } from '../utils/dict'
import { initialOf } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()

const profileFormRef = ref()
const passwordFormRef = ref()
const savingProfile = ref(false)
const savingPassword = ref(false)
const uploadingAvatar = ref(false)

const profileForm = reactive({
  nickname: '',
  avatar: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const currentAvatar = computed(() => profileForm.avatar || userStore.profile?.avatar || '')

watch(
  () => userStore.profile?.nickname,
  (val) => {
    profileForm.nickname = val || ''
  },
  { immediate: true }
)

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }
  ]
}

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需为6-32个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

const ALLOWED_IMAGE_EXT = ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp']
const MAX_IMAGE_SIZE = 5 * 1024 * 1024

function beforeAvatarUpload(rawFile) {
  const ext = (rawFile.name.split('.').pop() || '').toLowerCase()
  if (!ALLOWED_IMAGE_EXT.includes(ext)) {
    ElMessage.warning('仅支持jpg/png/gif/webp/bmp格式的图片')
    return false
  }
  if (rawFile.size > MAX_IMAGE_SIZE) {
    ElMessage.warning('头像大小不能超过5MB')
    return false
  }
  return true
}

//不能用async声明，避免el-upload重复回调onSuccess清空结果
function handleAvatarUpload(options) {
  const { file, onSuccess, onError } = options
  uploadingAvatar.value = true
  uploadImage(file)
    .then((res) => {
      profileForm.avatar = res.path
      onSuccess(res.path)
      ElMessage.success('头像已上传，保存后生效')
    })
    .catch((err) => onError(err))
    .finally(() => {
      uploadingAvatar.value = false
    })
}

async function saveProfile() {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return
  const payload = {}
  const nickname = profileForm.nickname.trim()
  if (nickname !== (userStore.profile?.nickname || '')) payload.nickname = nickname
  if (profileForm.avatar) payload.avatar = profileForm.avatar
  if (!Object.keys(payload).length) {
    ElMessage.warning('没有需要保存的修改')
    return
  }
  savingProfile.value = true
  try {
    await userStore.updateProfile(payload)
    profileForm.avatar = ''
    ElMessage.success('资料已更新')
  } catch (e) {
    //错误提示由拦截器统一处理
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  savingPassword.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordFormRef.value.resetFields()
  } catch (e) {
    //错误提示由拦截器统一处理
  } finally {
    savingPassword.value = false
  }
}
</script>

<template>
  <div class="page-container profile-page">
    <el-card shadow="never" class="profile-card">
      <div class="profile-head">
        <el-avatar :size="72" :src="userStore.profile?.avatar || undefined" class="avatar">
          {{ initialOf(userStore.displayName) }}
        </el-avatar>
        <div class="head-info">
          <h1>{{ userStore.profile?.nickname || userStore.profile?.username || '未登录' }}</h1>
          <div class="tags">
            <el-tag :type="USER_ROLE[userStore.profile?.role]?.color || 'info'" effect="plain" round>
              {{ USER_ROLE[userStore.profile?.role]?.label || userStore.profile?.role || '-' }}
            </el-tag>
            <span class="username">@{{ userStore.profile?.username || '-' }}</span>
          </div>
        </div>
      </div>

      <div class="shortcuts">
        <el-button type="primary" @click="router.push('/my-items')">
          <el-icon><Document /></el-icon>
          <span>我的发布</span>
        </el-button>
        <el-button @click="router.push('/my-claims')">
          <el-icon><List /></el-icon>
          <span>我的认领</span>
        </el-button>
        <el-button @click="router.push('/publish')">
          <el-icon><Plus /></el-icon>
          <span>发布信息</span>
        </el-button>
      </div>
    </el-card>

    <div class="edit-grid">
      <el-card shadow="never" class="edit-card">
        <template #header>
          <h2>基本资料</h2>
        </template>

        <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
          <el-form-item label="头像">
            <div class="avatar-edit">
              <el-avatar :size="72" :src="currentAvatar || undefined" class="avatar">
                {{ initialOf(userStore.displayName) }}
              </el-avatar>
              <div class="avatar-actions">
                <el-upload
                  :show-file-list="false"
                  accept="image/*"
                  :before-upload="beforeAvatarUpload"
                  :http-request="handleAvatarUpload"
                >
                  <el-button :loading="uploadingAvatar">
                    <el-icon><Upload /></el-icon>
                    <span>更换头像</span>
                  </el-button>
                </el-upload>
                <p class="hint">支持jpg/png/gif/webp/bmp，不超过5MB</p>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="用户名">
            <el-input :model-value="userStore.profile?.username || ''" disabled />
            <span class="hint">用户名是登录凭据，不可修改</span>
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="profileForm.nickname" placeholder="请输入昵称" maxlength="50" show-word-limit clearable />
          </el-form-item>

          <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
        </el-form>
      </el-card>

      <el-card shadow="never" class="edit-card">
        <template #header>
          <h2>修改密码</h2>
        </template>

        <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="6-32位新密码" show-password maxlength="32" />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password maxlength="32" @keyup.enter="savePassword" />
          </el-form-item>

          <el-button type="primary" :loading="savingPassword" @click="savePassword">修改密码</el-button>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  padding-bottom: 12px;
}

.profile-card,
.edit-grid {
  max-width: 960px;
  margin: 0 auto;
}

.profile-card {
  margin-bottom: 16px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 18px;
}

.avatar {
  background: #2f6bff;
  color: #ffffff;
  font-size: 28px;
  flex-shrink: 0;
}

.head-info h1 {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 500;
  color: #1f2937;
}

.tags {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 13px;
  color: #8a94a6;
}

.shortcuts {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.edit-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  align-items: start;
}

.edit-card h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.avatar-edit {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.hint {
  display: block;
  font-size: 12px;
  color: #8a94a6;
  line-height: 1.6;
}

@media (max-width: 820px) {
  .edit-grid {
    grid-template-columns: 1fr;
  }
}
</style>
