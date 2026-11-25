/**
 * Vite 构建工具配置文件
 * 堤防工程文档管理系统 - 前端项目
 */

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  /* 注册 Vue 单文件组件插件 */
  plugins: [vue()],

  /* 路径解析配置 */
  resolve: {
    alias: {
      /* 使用 @ 符号作为 src 目录的快捷别名，方便模块导入 */
      '@': path.resolve(__dirname, 'src')
    }
  },

  /* 开发服务器配置 */
  server: {
    /* 开发服务器端口号 */
    port: 5178,
    /* 启动时自动打开浏览器 */
    open: true,
    /* 代理配置：将 /api 前缀的请求转发到后端服务 */
    proxy: {
      '/api': {
        target: 'http://localhost:8084',
        changeOrigin: true
      },
      '/avatars': {
        target: 'http://localhost:8084',
        changeOrigin: true
      },
      '/upload': {
        target: 'http://localhost:8084',
        changeOrigin: true
      }
    }
  }
})
