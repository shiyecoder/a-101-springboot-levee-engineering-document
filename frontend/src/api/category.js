/**
 * 文档分类管理接口
 * 堤防工程文档管理系统 - 文档分类的增删改查及树形结构获取
 */

import request from '@/utils/request'

/** 获取分类列表（扁平列表） */
export function getCategoryList() {
  return request({
    url: '/api/category/list',
    method: 'get'
  })
}

/** 获取分类树形结构 */
export function getCategoryTree() {
  return request({
    url: '/api/category/tree',
    method: 'get'
  })
}

/** 新增文档分类 */
export function addCategory(data) {
  return request({
    url: '/api/category',
    method: 'post',
    data
  })
}

/** 更新文档分类信息 */
export function updateCategory(data) {
  return request({
    url: '/api/category',
    method: 'put',
    data
  })
}

/** 删除文档分类 */
export function deleteCategory(id) {
  return request({
    url: `/api/category/${id}`,
    method: 'delete'
  })
}
