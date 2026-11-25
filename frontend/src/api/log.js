/**
 * 操作日志接口
 * 堤防工程文档管理系统 - 系统操作日志的查询
 */

import request from '@/utils/request'

/** 获取操作日志列表（分页查询） */
export function getLogList(params) {
  return request({
    url: '/api/system/log/list',
    method: 'get',
    params
  })
}
