/**
 * 角色管理接口
 * 堤防工程文档管理系统 - 角色的增删改查及菜单权限分配
 */

import request from '@/utils/request'

/** 获取角色列表（分页查询） */
export function getRoleList(params) {
  return request({
    url: '/api/system/role/list',
    method: 'get',
    params
  })
}

/** 获取所有角色（不分页，用于下拉选择框） */
export function getAllRoles() {
  return request({
    url: '/api/system/role/all',
    method: 'get'
  })
}

/** 新增角色 */
export function addRole(data) {
  return request({
    url: '/api/system/role',
    method: 'post',
    data
  })
}

/** 更新角色信息 */
export function updateRole(data) {
  return request({
    url: '/api/system/role',
    method: 'put',
    data
  })
}

/** 删除角色 */
export function deleteRole(id) {
  return request({
    url: `/api/system/role/${id}`,
    method: 'delete'
  })
}

/** 为角色分配菜单权限 */
export function assignMenus(data) {
  return request({
    url: '/api/system/role/assignMenus',
    method: 'post',
    data
  })
}

/** 获取角色已分配的菜单ID列表 */
export function getMenuIds(roleId) {
  return request({
    url: `/api/system/role/menuIds/${roleId}`,
    method: 'get'
  })
}
