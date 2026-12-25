<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createItem, updateItem, getItem } from '../api/item'
import { getCategories } from '../api/category'
import { uploadImage } from '../api/upload'
import { useUserStore } from '../stores/user'
import { ITEM_TYPE, typeColor, statusLabel, statusColor } from '../utils/dict'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const editingId = computed(() => (route.params.id ? Number(route.params.id) : null))
const isEdit = computed(() => editingId.value !== null)

const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const sourceStatus = ref(null)
// el-upload 图片列表：编辑时回填 detail.images，新增时由上传结果填充
const fileList = ref([])

// 与后端 ItemDTO 字段一一对应
const form = reactive({
  type: 2,
  title: '',
  description: '',
  categoryId: null,
  location: '',
  eventTime: '',
  contact: ''
})

const rules = {
  type: [{ required: true, message: '请选择信息类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 100, message: '标题长度不能超过 100 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  location: [
    { required: true, message: '请输入地点', trigger: 'blur' },
    { max: 100, message: '地点长度不能超过 100 个字符', trigger: 'blur' }
  ],
  description: [{ max: 5000, message: '描述长度不能超过 5000 个字符', trigger: 'blur' }],
  contact: [{ max: 100, message: '联系方式长度不能超过 100 个字符', trigger: 'blur' }]
}

async function loadEditData() {
  loading.value = true
  try {
    const data = await getItem(editingId.value)
    if (data.userId !== userStore.profile?.id && !userStore.isAdmin) {
      ElMessage.warning('无权限修改该信息')
      router.replace(`/items/${editingId.value}`)
      return
    }
    sourceStatus.value = data.status
    form.type = data.type
    form.title = data.title || ''
    form.description = data.description || ''
    form.categoryId = data.categoryId
    form.location = data.location || ''
    form.eventTime = data.eventTime ? String(data.eventTime).replace(' ', 'T').slice(0, 19) : ''
    form.contact = data.contact || ''
    fileList.value = (data.images || []).map((url, index) => ({
      name: url.split('/').pop() || `图片${index + 1}`,
      url,
      status: 'success',
      uid: -(index + 1)
    }))
  } catch (e) {
    router.replace('/my-items')
  } finally {
    loading.value = false
  }
}

// ---------------- 图片上传（POST /api/upload，最多 9 张，单张 ≤ 5MB） ----------------
const ALLOWED_IMAGE_EXT = ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp']
const MAX_IMAGE_SIZE = 5 * 1024 * 1024

const hasUploading = computed(() => fileList.value.some((f) => f.status === 'uploading' || f.status === 'ready'))

function beforeUpload(rawFile) {
  const ext = (rawFile.name.split('.').pop() || '').toLowerCase()
  if (!ALLOWED_IMAGE_EXT.includes(ext)) {
    ElMessage.warning('仅支持 jpg / jpeg / png / gif / webp / bmp 格式的图片')
    return false
  }
  if (rawFile.size > MAX_IMAGE_SIZE) {
    ElMessage.warning('单张图片不能超过 5MB')
    return false
  }
  return true
}

// 注意：这里不能用 async/await 声明。el-upload 会把 http-request 返回的 Promise 再当成
// 上传结果调用一次 onSuccess(undefined)，会把刚写好的预览地址清空。
function handleUpload(options) {
  const { file, onSuccess, onError } = options
  uploadImage(file)
    // 后端返回 { url, path }，统一取相对路径 /upload/... 用于预览与提交
    .then((res) => onSuccess(res.path))
    .catch((err) => onError(err))
}

function handleSuccess(path, uploadFile) {
  // 后端返回 /upload/yyyy/MM/xxx.ext，写入文件对象供预览与提交时收集
  if (typeof path === 'string' && path.startsWith('/upload/')) {
    uploadFile.url = path
  }
}

function handleExceed() {
  ElMessage.warning('最多上传 9 张图片')
}

function collectImageUrls() {
  return fileList.value
    .filter((f) => f.status === 'success')
    .map((f) => f.url || f.response)
    .filter((url) => typeof url === 'string' && url.startsWith('/upload/'))
}

onMounted(async () => {
  categories.value = await getCategories()
  if (isEdit.value) {
    await loadEditData()
  }
})

async function submit() {
  if (hasUploading.value) {
    ElMessage.warning('图片上传中，请稍候提交')
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      type: Number(form.type),
      title: form.title.trim(),
      description: form.description?.trim() || '',
      categoryId: Number(form.categoryId),
      location: form.location.trim(),
      eventTime: form.eventTime || null,
      contact: form.contact?.trim() || '',
      // 编辑时传当前完整列表（[] 表示清空图片）；新增时传已上传图片
      imageUrls: collectImageUrls()
    }
    if (isEdit.value) {
      await updateItem(editingId.value, payload)
      ElMessage.success('修改成功')
      router.push(`/items/${editingId.value}`)
    } else {
      const created = await createItem(payload)
      ElMessage.success('发布成功')
      router.push(`/items/${created.id}`)
    }
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  formRef.value?.resetFields()
  form.description = ''
  form.eventTime = ''
  form.contact = ''
  fileList.value = []
}
</script>

<template>
  <div class="page-container publish-page">
    <el-card shadow="never" class="publish-card" v-loading="loading">
      <template #header>
        <div class="card-head">
          <div>
            <h1>{{ isEdit ? '编辑信息' : '发布信息' }}</h1>
            <p class="sub">发布寻物启事或失物招领，填写清楚物品特征与联系方式，便于失主或拾获者联系</p>
          </div>
          <el-button v-if="isEdit" @click="router.push(`/items/${editingId}`)">返回详情</el-button>
        </div>
      </template>

      <el-alert
        v-if="isEdit && sourceStatus !== 0"
        type="warning"
        :closable="false"
        show-icon
        class="tip"
        :title="`该信息当前状态为「${statusLabel(sourceStatus)}」，修改内容不会改变状态`"
      />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form">
        <el-form-item label="信息类型" prop="type">
          <el-radio-group v-model="form.type" class="type-group">
            <el-radio-button :value="1">{{ ITEM_TYPE[1].label }} · {{ ITEM_TYPE[1].desc }}</el-radio-button>
            <el-radio-button :value="2">{{ ITEM_TYPE[2].label }} · {{ ITEM_TYPE[2].desc }}</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="例如：在图书馆一楼捡到一张校园卡" />
        </el-form-item>

        <div class="row">
          <el-form-item label="物品分类" prop="categoryId" class="half">
            <el-select v-model="form.categoryId" placeholder="请选择物品分类" class="full">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item :label="form.type === 1 ? '丢失时间' : '拾获时间'" class="half">
            <el-date-picker
              v-model="form.eventTime"
              type="datetime"
              placeholder="请选择时间（选填）"
              value-format="YYYY-MM-DDTHH:mm:ss"
              format="YYYY-MM-DD HH:mm"
              class="full"
            />
          </el-form-item>
        </div>

        <div class="row">
          <el-form-item :label="form.type === 1 ? '丢失地点' : '拾获地点'" prop="location" class="half">
            <el-input v-model="form.location" maxlength="100" placeholder="例如：图书馆一楼大厅" />
          </el-form-item>
          <el-form-item label="联系方式" prop="contact" class="half">
            <el-input v-model="form.contact" maxlength="100" placeholder="手机号 / 微信 / QQ 等（选填）" />
          </el-form-item>
        </div>

        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            maxlength="5000"
            show-word-limit
            placeholder="请尽量描述物品的颜色、特征、内部物品等，便于识别与认领核验"
          />
        </el-form-item>

        <el-form-item label="物品图片（选填）">
          <div class="upload-wrap">
            <el-upload
              v-model:file-list="fileList"
              list-type="picture-card"
              :limit="9"
              :http-request="handleUpload"
              :before-upload="beforeUpload"
              :on-success="handleSuccess"
              :on-exceed="handleExceed"
              accept=".jpg,.jpeg,.png,.gif,.webp,.bmp"
              class="image-uploader"
            >
              <div class="upload-trigger">
                <el-icon><Plus /></el-icon>
                <span>上传图片</span>
              </div>
            </el-upload>
            <p class="upload-tip">支持 jpg / jpeg / png / gif / webp / bmp，单张不超过 5MB，最多 9 张；修改时删除的图片会在保存后一并清理</p>
          </div>
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="submitting" @click="submit">{{ isEdit ? '保存修改' : '立即发布' }}</el-button>
          <el-button v-if="!isEdit" @click="resetForm">重置</el-button>
          <el-button @click="router.back()">取消</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.publish-page {
  padding-bottom: 12px;
}

.publish-card {
  padding: 4px 8px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.card-head h1 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 500;
  color: #1f2937;
}

.sub {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.tip {
  margin-bottom: 14px;
}

.form {
  margin-top: 8px;
}

.type-group {
  display: flex;
  flex-wrap: wrap;
}

.row {
  display: flex;
  gap: 16px;
}

.half {
  flex: 1;
  min-width: 0;
}

.full {
  width: 100%;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 6px;
}

.upload-wrap {
  width: 100%;
}

.upload-tip {
  margin: 6px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #8a94a6;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.upload-trigger .el-icon {
  font-size: 22px;
}

.image-uploader :deep(.el-upload--picture-card),
.image-uploader :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 96px;
  height: 96px;
  border-radius: 10px;
}

@media (max-width: 760px) {
  .row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
