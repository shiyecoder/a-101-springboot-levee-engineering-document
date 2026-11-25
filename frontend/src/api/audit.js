/**
 * 审核管理接口
 * 堤防工程文档管理系统 - 文档审核的待办查询、审批操作及历史记录
 */

import request from '@/utils/request'

/** 获取待审核文档列表（分页查询） */
export function getPendingList(params) {
  return request({
    url: '/api/audit/pending',
    method: 'get',
    params
  })
}

/** 审核文档（通过或驳回） */
export function auditDoc(data) {
  return request({
    url: '/api/audit/audit',
    method: 'post',
    data
  })
}

/** 获取审核历史记录（分页查询） */
export function getAuditRecords(params) {
  return request({
    url: '/api/audit/record',
    method: 'get',
    params
  })
}
