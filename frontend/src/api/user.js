/**
 * 用户管理接口
 * 堤防工程文档管理系统 - 用户的增删改查及密码重置操作
 */

import request from '@/utils/request'

/** 获取用户列表（分页查询） */
export function getUserList(params) {
  return request({
    url: '/api/system/user/list',
    method: 'get',
    params
  })
}

/** 新增用户 */
export function addUser(data) {
  return request({
    url: '/api/system/user',
    method: 'post',
    data
  })
}

/** 更新用户信息 */
export function updateUser(data) {
  return request({
    url: '/api/system/user',
    method: 'put',
    data
  })
}

/** 删除用户 */
export function deleteUser(id) {
  return request({
    url: `/api/system/user/${id}`,
    method: 'delete'
  })
}

/** 重置用户密码 */
export function resetPassword(id) {
  return request({
    url: `/api/system/user/resetPassword/${id}`,
    method: 'put'
  })
}

/** 根据ID获取用户详情 */
export function getUserById(id) {
  return request({
    url: `/api/system/user/${id}`,
    method: 'get'
  })
}
