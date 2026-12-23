import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发与预览统一代理：/api 接口与 /upload 静态图片都转发到后端 8080
const proxy = {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  },
  '/upload': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy
  },
  preview: {
    port: 4173,
    proxy
  }
})
