/**
 * Pinia 状态管理 - 用户状态仓库
 * 堤防工程文档管理系统 - 管理用户登录状态、个人信息及菜单权限
 */

import { defineStore } from 'pinia'
import { getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: {
      id: null,
      username: '',
      realName: '',
      avatar: '',
      roleName: '',
      roleId: null
    },
    menus: [],
    currentProject: JSON.parse(localStorage.getItem('currentProject') || 'null')
  }),

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    setUser(user) {
      this.user = user
    },

    setMenus(menus) {
      this.menus = menus
    },

    setCurrentProject(project) {
      this.currentProject = project
      if (project) {
        localStorage.setItem('currentProject', JSON.stringify(project))
      } else {
        localStorage.removeItem('currentProject')
      }
    },

    logout() {
      this.token = ''
      this.user = {
        id: null,
        username: '',
        realName: '',
        avatar: '',
        roleName: '',
        roleId: null
      }
      this.menus = []
      this.currentProject = null
      localStorage.removeItem('token')
      localStorage.removeItem('currentProject')
    },

    async loadUserInfo() {
      try {
        const res = await getUserInfo()
        if (res.code === 200) {
          this.setUser(res.data.user)
          if (res.data.menus) {
            this.setMenus(res.data.menus)
          }
        }
        return res
      } catch (error) {
        console.error('获取用户信息失败:', error)
        throw error
      }
    }
  }
})
