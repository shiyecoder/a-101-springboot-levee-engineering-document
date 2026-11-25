/**
 * 仪表盘（首页概览）接口
 * 堤防工程文档管理系统 - 获取首页统计数据，包括项目数、文档数、待审核数等
 */

import request from '@/utils/request'

/**
 * 获取仪表盘统计数据
 * 返回的数据通常包括：
 * - 项目总数
 * - 文档总数
 * - 待审核文档数
 * - 用户总数
 * - 近期文档上传趋势等
 * @returns {Promise} 返回首页概览所需的统计数据
 */
export function getDashboardStats() {
  return request({
    url: '/api/dashboard/stats',
    method: 'get'
  })
}

export function getMyDashboardStats() {
  return request({
    url: '/api/dashboard/my-stats',
    method: 'get'
  })
}
