/**
 * 文档下载记录接口
 * 堤防工程文档管理系统 - 提供"我的下载记录"分页查询
 */
import request from '@/utils/request'

/**
 * 获取当前登录用户的下载历史
 * @param {Object} params 查询参数 { docTitle, pageNum, pageSize }
 */
export function getMyDownloadRecords(params) {
  return request({
    url: '/api/download-record/my',
    method: 'get',
    params
  })
}
