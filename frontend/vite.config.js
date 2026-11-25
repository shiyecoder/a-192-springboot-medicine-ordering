import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite构建配置
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5177,
    // 代理后端API请求
    proxy: {
      '/api': {
        target: 'http://localhost:8083',
        changeOrigin: true
      }
    }
  },
  resolve: {
    alias: {
      '@': '/src'
    }
  }
})
