<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 与 sql/data.sql 内置账号一致
const demoAccounts = [
  { label: '管理员 admin', username: 'admin', password: 'admin123' },
  { label: '用户 zhangsan', username: 'zhangsan', password: '123456' },
  { label: '用户 lisi', username: 'lisi', password: '123456' }
]

onMounted(() => {
  if (typeof route.query.username === 'string' && route.query.username) {
    form.username = route.query.username
  }
})

function fillDemo(account) {
  form.username = account.username
  form.password = account.password
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const user = await userStore.login({ username: form.username.trim(), password: form.password })
    ElMessage.success({ message: `欢迎回来，${user.nickname || user.username}`, duration: 800 })
    // 登录成功后统一回到首页（不再跳回登录前访问的受限页面）
    router.replace('/')
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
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
          <h2>欢迎登录</h2>
          <p>还没有账号？<router-link to="/register" class="register-link">立即注册</router-link>，或使用下方演示账号登录</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @submit.prevent>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" clearable @keyup.enter="submit">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password @keyup.enter="submit">
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <div class="demo">
          <span class="demo-label">演示账号（点击自动填充）</span>
          <div class="demo-tags">
            <el-tag
              v-for="account in demoAccounts"
              :key="account.username"
              class="demo-tag"
              effect="plain"
              round
              @click="fillDemo(account)"
            >
              {{ account.label }}
            </el-tag>
          </div>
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
  padding: 48px 48px 36px;
  display: flex;
  flex-direction: column;
}

.form-head {
  margin-bottom: 24px;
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

.register-link {
  color: #2456d8;
  font-weight: 500;
  text-decoration: none;
}

.register-link:hover {
  text-decoration: underline;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  letter-spacing: 4px;
}

.demo {
  margin-top: auto;
  padding-top: 28px;
}

.demo-label {
  display: block;
  margin-bottom: 10px;
  font-size: 12px;
  color: #8a94a6;
}

.demo-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-tag {
  cursor: pointer;
}

@media (max-width: 820px) {
  .auth-brand {
    display: none;
  }

  .auth-form {
    padding: 36px 28px;
  }
}
</style>
