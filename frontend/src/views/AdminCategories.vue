<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllCategories, createCategory, updateCategory, deleteCategory } from '../api/category'

const loading = ref(false)
const list = ref([])

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref()

const switchingId = ref(null)
const deletingId = ref(null)

const form = reactive({
  name: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称长度不能超过 50 个字符', trigger: 'blur' }
  ]
}

async function load() {
  loading.value = true
  try {
    list.value = (await getAllCategories()) || []
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.sort = 0
  form.status = 1
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  editingId.value = row.id
  form.name = row.name || ''
  form.sort = row.sort ?? 0
  form.status = row.status ?? 1
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function save() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  const payload = {
    name: form.name.trim(),
    sort: form.sort ?? 0,
    status: form.status
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, payload)
      ElMessage.success('分类已更新')
    } else {
      await createCategory(payload)
      ElMessage.success('分类已新增')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 错误提示已由拦截器统一处理（如名称重复）
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row, enabled) {
  switchingId.value = row.id
  try {
    // 修改接口 name 必填，这里带上当前名称与排序，仅变更状态
    await updateCategory(row.id, {
      name: row.name,
      sort: row.sort ?? 0,
      status: enabled ? 1 : 0
    })
    ElMessage.success(enabled ? '分类已启用' : '分类已停用')
    load()
  } catch (e) {
    // 错误提示已由拦截器统一处理
  } finally {
    switchingId.value = null
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类「${row.name}」吗？若该分类下存在物品信息将无法删除。`,
      '删除分类',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch (e) {
    return
  }
  deletingId.value = row.id
  try {
    await deleteCategory(row.id)
    ElMessage.success('分类已删除')
    load()
  } catch (e) {
    // 错误提示已由拦截器统一处理（如分类已被使用）
  } finally {
    deletingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="head">
        <div>
          <h1>分类管理</h1>
          <p class="sub">
            共 {{ list.length }} 个分类；停用的分类不会出现在发布/搜索下拉中，已发布信息仍保留原分类
          </p>
        </div>
        <div class="head-actions">
          <el-button @click="load">
            <el-icon><Refresh /></el-icon>
            <span>刷新</span>
          </el-button>
          <el-button type="primary" @click="openCreate">
            <el-icon><Plus /></el-icon>
            <span>新增分类</span>
          </el-button>
        </div>
      </div>
    </template>

    <el-table v-loading="loading" :data="list" empty-text="暂无分类">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" min-width="200" />
      <el-table-column prop="sort" label="排序" width="100" />
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            :loading="switchingId === row.id"
            inline-prompt
            active-text="启用"
            inactive-text="停用"
            @change="(val) => toggleStatus(row, val)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button
            link
            type="danger"
            size="small"
            :loading="deletingId === row.id"
            @click="remove(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="460px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="84px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit placeholder="例如：运动器材" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" />
          <span class="field-tip">数值越小越靠前</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.head h1 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 500;
  color: #1f2937;
}

.sub {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.head-actions {
  display: flex;
  gap: 10px;
}

.field-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #8a94a6;
}
</style>
