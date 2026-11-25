/**
 * 个人中心接口
 * 堤防工程文档管理系统 - 当前用户的个人信息查看、修改、密码变更、头像更新
 */

import request from '@/utils/request'

/**
 * 获取当前用户的个人资料
 * @returns {Promise} 返回当前登录用户的详细信息
 */
export function getProfile() {
  return request({
    url: '/api/profile/info',
    method: 'get'
  })
}

/**
 * 更新个人资料
 * @param {Object} data - 要更新的个人信息
 * @param {string} [data.realName] - 真实姓名
 * @param {string} [data.email] - 邮箱地址
 * @param {string} [data.phone] - 手机号码
 * @returns {Promise} 返回操作结果
 */
export function updateProfile(data) {
  return request({
    url: '/api/profile/update',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {Object} data - 密码修改参数
 * @param {string} data.oldPassword - 原密码
 * @param {string} data.newPassword - 新密码
 * @param {string} data.confirmPassword - 确认新密码
 * @returns {Promise} 返回操作结果
 */
export function changePassword(data) {
  return request({
    url: '/api/profile/password',
    method: 'put',
    data
  })
}

/**
 * 更新头像
 * @param {Object} data - 头像数据
 * @param {string} data.avatar - 头像文件路径（由文件上传接口返回）
 * @returns {Promise} 返回操作结果
 */
export function updateAvatar(data) {
  return request({
    url: '/api/profile/avatar',
    method: 'put',
    data
  })
}
