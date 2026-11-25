/**
 * 菜单管理接口
 * 堤防工程文档管理系统 - 系统菜单的增删改查及树形结构获取
 */

import request from '@/utils/request'

/** 获取菜单列表（扁平列表） */
export function getMenuList() {
  return request({
    url: '/api/system/menu/list',
    method: 'get'
  })
}

/** 获取菜单树形结构 */
export function getMenuTree() {
  return request({
    url: '/api/system/menu/tree',
    method: 'get'
  })
}

/** 新增菜单 */
export function addMenu(data) {
  return request({
    url: '/api/system/menu',
    method: 'post',
    data
  })
}

/** 更新菜单信息 */
export function updateMenu(data) {
  return request({
    url: '/api/system/menu',
    method: 'put',
    data
  })
}

/** 删除菜单 */
export function deleteMenu(id) {
  return request({
    url: `/api/system/menu/${id}`,
    method: 'delete'
  })
}

/** 根据ID获取菜单详情 */
export function getMenuById(id) {
  return request({
    url: `/api/system/menu/${id}`,
    method: 'get'
  })
}
