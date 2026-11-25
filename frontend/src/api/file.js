/**
 * 文件上传接口
 * 堤防工程文档管理系统 - 通用文件上传和头像上传
 */

import request from '@/utils/request'

/**
 * 上传文件（通用）
 * 用于上传工程文档等附件，使用 FormData 格式提交
 * @param {File} file - 要上传的文件对象（从 <input type="file"> 或 Element Plus Upload 组件获取）
 * @returns {Promise} 返回上传结果，通常包含文件存储路径
 */
export function uploadFile(file) {
  /* 构建 FormData 对象，将文件追加到表单数据中 */
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/api/file/upload',
    method: 'post',
    data: formData,
    /* 设置请求头为 multipart/form-data，让浏览器自动处理 boundary */
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传用户头像
 * 使用独立的接口，后端可能会对头像进行裁剪、压缩等处理
 * @param {File} file - 头像图片文件（支持 jpg、png 等常见图片格式）
 * @returns {Promise} 返回上传结果，通常包含头像访问地址
 */
export function uploadAvatar(file) {
  /* 构建 FormData 对象 */
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/api/file/uploadAvatar',
    method: 'post',
    data: formData,
    /* 设置请求头为 multipart/form-data */
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
