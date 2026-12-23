import request from './request'

// 上传图片（需登录）：form-data 字段名 file，返回访问路径 /upload/yyyy/MM/xxx.ext
export const uploadImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/upload', form)
}
