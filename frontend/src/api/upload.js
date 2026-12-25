import request from './request'

// 上传图片（需登录）：form-data 字段名 file
// 后端返回 UploadVO { url: 完整访问地址, path: /upload/yyyy/MM/xxx.ext 相对路径 }
// 前端统一使用相对路径 path（经 Vite 的 /upload 代理访问），预览与提交都用它
export const uploadImage = async (file) => {
  const form = new FormData()
  form.append('file', file)
  const data = await request.post('/upload', form)
  // 兼容旧版后端直接返回字符串 / 新版返回对象两种结构
  const raw = typeof data === 'string' ? data : data?.path || data?.url || ''
  const matched = String(raw).match(/\/upload\/.+$/)
  if (!matched) {
    throw new Error('上传返回的图片地址异常')
  }
  return { path: matched[0], url: matched[0] }
}
