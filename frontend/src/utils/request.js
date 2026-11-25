/**
 * Axios 请求工具封装
 * 堤防工程文档管理系统 - 统一的 HTTP 请求处理，包含拦截器和错误处理
 */

import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 创建 Axios 实例
 * baseURL 设为空字符串，因为开发环境下由 Vite 代理转发 /api 请求
 * 生产环境下可在此处配置实际的后端接口地址
 */
const service = axios.create({
  /* 基础请求路径（开发环境通过 Vite 代理，无需前缀） */
  baseURL: '',
  /* 请求超时时间：30秒 */
  timeout: 30000
})

/**
 * 请求拦截器
 * 在每个请求发出前自动附加认证令牌（JWT Token）
 */
service.interceptors.request.use(
  (config) => {
    /* 从本地存储获取令牌 */
    const token = localStorage.getItem('token')
    if (token) {
      /* 将令牌添加到请求头的 Authorization 字段，格式为 Bearer Token */
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    /* 请求配置出错时打印错误信息 */
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理后端返回的响应数据和各类错误情况
 */
service.interceptors.response.use(
  (response) => {
    /* 提取响应体数据 */
    const res = response.data

    /**
     * 与后端约定：code === 200 表示请求成功
     * 非 200 的情况视为业务逻辑错误，弹出错误提示
     */
    if (res.code !== undefined && res.code !== 200) {
      ElMessage.error(res.msg || res.message || '请求失败')

      /* 401 状态码表示令牌过期或未认证，需要重新登录 */
      if (res.code === 401) {
        localStorage.removeItem('token')
        const currentPath = router.currentRoute.value.fullPath
        router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
      }

      return Promise.reject(new Error(res.msg || res.message || '请求失败'))
    }

    /* 请求成功，返回响应数据 */
    return res
  },
  (error) => {
    /* HTTP 状态码级别的错误处理 */
    if (error.response) {
      const { status } = error.response
      switch (status) {
        case 401:
          /* 未授权：清除令牌并跳转到登录页 */
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          const currentPath = router.currentRoute.value.fullPath
          router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
          break
        case 403:
          /* 禁止访问：当前用户无权限 */
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          /* 资源不存在 */
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          /* 服务器内部错误 */
          ElMessage.error('服务器内部错误，请稍后再试')
          break
        default:
          /* 其他未知错误 */
          ElMessage.error(error.response.data?.msg || `请求失败(${status})`)
      }
    } else if (error.code === 'ECONNABORTED') {
      /* 请求超时 */
      ElMessage.error('请求超时，请检查网络连接')
    } else {
      /* 网络异常或其他未知错误 */
      ElMessage.error('网络异常，请检查网络连接')
    }

    return Promise.reject(error)
  }
)

export default service
