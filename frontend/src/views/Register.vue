<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 规则与后端 RegisterDTO 保持一致
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]+$/, message: '用户名只能包含字母、数字或下划线', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度需为 4-20 个字符', trigger: 'blur' }
  ],
  nickname: [{ max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const user = await userStore.register({
      username: form.username.trim(),
      password: form.password,
      nickname: form.nickname.trim()
    })
    ElMessage.success({ message: `注册成功，欢迎你，${user.nickname || user.username}`, duration: 800 })
    router.replace('/')
  } catch (e) {
    // 错误提示已由请求拦截器统一处理（如用户名重复）
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-shell">
      <section class="auth-brand">
        <div class="brand-top">
          <span class="brand-mark">寻</span>
          <span class="brand-name">校园失物招领</span>
        </div>
        <div class="brand-copy">
          <h1>丢了别着急<br />捡到请接力</h1>
          <p>一个属于全校师生的失物招领互助平台，发布信息、在线认领、审核确认，一站式完成。</p>
        </div>
        <ul class="brand-points">
          <li>发布寻物启事与失物招领信息</li>
          <li>凭物品特征申请认领，发布者审核</li>
          <li>查看认领进度与审核结果</li>
        </ul>
      </section>

      <section class="auth-form">
        <div class="form-head">
          <h2>注册账号</h2>
          <p>填写以下信息创建普通用户账号，注册成功后自动登录</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @submit.prevent>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="4-20 位字母、数字或下划线" clearable maxlength="20" @keyup.enter="submit">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="昵称（选填）" prop="nickname">
            <el-input v-model="form.nickname" placeholder="不填则默认与用户名相同" clearable maxlength="50" @keyup.enter="submit">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="6-32 位密码" show-password maxlength="32" @keyup.enter="submit">
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password maxlength="32" @keyup.enter="submit">
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">注 册</el-button>
        </el-form>

        <div class="switch-link">
          已有账号？<router-link to="/login">返回登录</router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px 20px;
  background: #eef3fb;
}

.auth-shell {
  display: flex;
  width: 100%;
  max-width: 960px;
  min-height: 560px;
  background: #ffffff;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 18px 48px rgba(31, 58, 110, 0.12);
}

.auth-brand {
  display: flex;
  flex-direction: column;
  width: 44%;
  padding: 44px 40px;
  background: #2456d8;
  color: #ffffff;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.18);
  font-size: 18px;
  font-weight: 500;
}

.brand-name {
  font-size: 17px;
  font-weight: 500;
  letter-spacing: 1px;
}

.brand-copy {
  margin-top: 56px;
}

.brand-copy h1 {
  margin: 0 0 16px;
  font-size: 32px;
  line-height: 1.35;
  font-weight: 500;
  letter-spacing: 1px;
}

.brand-copy p {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.82);
}

.brand-points {
  margin: auto 0 0;
  padding: 0;
  list-style: none;
  font-size: 13px;
  line-height: 2.2;
  color: rgba(255, 255, 255, 0.86);
}

.brand-points li::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 10px;
  border-radius: 50%;
  background: #9fc0ff;
  vertical-align: middle;
}

.auth-form {
  flex: 1;
  padding: 40px 48px 32px;
  display: flex;
  flex-direction: column;
}

.form-head {
  margin-bottom: 20px;
}

.form-head h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 500;
  color: #1f2937;
}

.form-head p {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  letter-spacing: 4px;
}

.switch-link {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: #8a94a6;
}

.switch-link a {
  color: #2456d8;
  text-decoration: none;
}

.switch-link a:hover {
  text-decoration: underline;
}

@media (max-width: 820px) {
  .auth-brand {
    display: none;
  }

  .auth-form {
    padding: 32px 28px;
  }
}
</style>
