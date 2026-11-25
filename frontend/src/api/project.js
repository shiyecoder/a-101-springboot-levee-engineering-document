/**
 * 项目管理接口
 * 堤防工程文档管理系统 - 堤防工程项目的增删改查操作
 */

import request from '@/utils/request'

/** 获取项目列表（分页查询） */
export function getProjectList(params) {
  return request({
    url: '/api/project/list',
    method: 'get',
    params
  })
}

/** 获取所有项目（不分页，用于下拉选择框） */
export function getAllProjects() {
  return request({
    url: '/api/project/all',
    method: 'get'
  })
}

/** 新增项目 */
export function addProject(data) {
  return request({
    url: '/api/project',
    method: 'post',
    data
  })
}

/** 更新项目信息 */
export function updateProject(data) {
  return request({
    url: '/api/project',
    method: 'put',
    data
  })
}

/** 删除项目 */
export function deleteProject(id) {
  return request({
    url: `/api/project/${id}`,
    method: 'delete'
  })
}

/** 根据ID获取项目详情 */
export function getProjectById(id) {
  return request({
    url: `/api/project/${id}`,
    method: 'get'
  })
}
