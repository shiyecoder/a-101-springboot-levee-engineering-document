/**
 * 文档管理接口
 * 堤防工程文档管理系统 - 工程文档的增删改查、下载操作
 */

import request from '@/utils/request'

/** 获取文档列表（分页查询） */
export function getDocList(params) {
  return request({
    url: '/api/document/list',
    method: 'get',
    params
  })
}

/** 新增文档（上传文档信息） */
export function addDoc(data) {
  return request({
    url: '/api/document',
    method: 'post',
    data
  })
}

/** 更新文档信息 */
export function updateDoc(data) {
  return request({
    url: '/api/document',
    method: 'put',
    data
  })
}

/** 删除文档 */
export function deleteDoc(id) {
  return request({
    url: `/api/document/${id}`,
    method: 'delete'
  })
}

/** 根据ID获取文档详情 */
export function getDocById(id) {
  return request({
    url: `/api/document/${id}`,
    method: 'get'
  })
}

/** 下载文档 */
export function downloadDoc(id) {
  return request({
    url: `/api/document/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

/** 智能检索（按相关度排序） */
export function smartSearchDoc(params) {
  return request({
    url: '/api/document/search',
    method: 'get',
    params
  })
}
