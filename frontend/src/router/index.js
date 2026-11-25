/**
 * Vue Router 路由配置文件
 * 堤防工程文档管理系统 - 定义所有页面路由规则和导航守卫
 */

import { createRouter, createWebHistory } from 'vue-router'
/* 导入 NProgress 进度条，用于页面切换时显示加载效果 */
import NProgress from 'nprogress'
/* 导入用户状态仓库，用于路由守卫中读取当前角色 */
import { useUserStore } from '@/store'

/**
 * 路由规则定义
 * 采用懒加载（动态导入）方式，按需加载页面组件，提升首屏加载速度
 */
const routes = [
  {
    /* 登录页面 - 无需认证即可访问 */
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '用户登录' }
  },
  {
    /* 注册页面 - 无需认证即可访问 */
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '用户注册' }
  },
  {
    /* 主布局框架 - 包含侧边栏、顶栏和内容区域 */
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    /* 访问根路径时自动重定向到仪表盘页面 */
    redirect: '/dashboard',
    children: [
      {
        /* 仪表盘 / 首页概览 */
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页概览' }
      },
      {
        /* 项目列表管理 */
        path: 'project/list',
        name: 'ProjectList',
        component: () => import('@/views/project/index.vue'),
        meta: { title: '项目管理' }
      },
      {
        /* 文档列表管理 */
        path: 'document/list',
        name: 'DocumentList',
        component: () => import('@/views/document/index.vue'),
        meta: { title: '文档管理' }
      },
      {
        /* 文档分类管理 - 仅超级管理员/管理员可访问 */
        path: 'document/category',
        name: 'DocumentCategory',
        component: () => import('@/views/document/category.vue'),
        meta: { title: '文档分类', roles: [1, 4] }
      },
      {
        /* 待审核文档列表 */
        path: 'audit/pending',
        name: 'AuditPending',
        component: () => import('@/views/audit/index.vue'),
        meta: { title: '待审核文档' }
      },
      {
        /* 审核历史记录 */
        path: 'audit/record',
        name: 'AuditRecord',
        component: () => import('@/views/audit/record.vue'),
        meta: { title: '审核记录' }
      },
      {
        /* 用户管理 */
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        /* 角色管理 */
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理' }
      },
      {
        /* 菜单管理 */
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu.vue'),
        meta: { title: '菜单管理' }
      },
      {
        /* 操作日志 */
        path: 'system/log',
        name: 'SystemLog',
        component: () => import('@/views/system/log.vue'),
        meta: { title: '操作日志' }
      },
      {
        /* 工程详情页 */
        path: 'project/detail/:id',
        name: 'ProjectDetail',
        component: () => import('@/views/project/detail.vue'),
        meta: { title: '工程详情' }
      },
      {
        /* 个人中心 */
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

/**
 * 创建路由实例
 * 使用 HTML5 History 模式（URL 中不含 # 号，更美观）
 */
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 定义无需登录即可访问的页面路径白名单
 */
const whiteList = ['/login', '/register']

/**
 * 全局前置导航守卫
 * 每次路由跳转前执行，用于权限校验和页面标题设置
 */
router.beforeEach((to, from, next) => {
  /* 开启页面加载进度条 */
  NProgress.start()

  /* 动态设置页面标题 */
  if (to.meta && to.meta.title) {
    document.title = `${to.meta.title} - 堤防工程文档管理系统`
  }

  /* 从本地存储中获取用户登录令牌 */
  const token = localStorage.getItem('token')

  if (token) {
    /* 已登录状态 */
    if (to.path === '/login') {
      /* 已登录用户访问登录页时，自动重定向到首页 */
      next({ path: '/' })
    } else if (to.meta && to.meta.roles && to.meta.roles.length > 0) {
      /* 路由声明了角色限制，校验当前用户角色 */
      const userStore = useUserStore()
      const userRoleId = userStore.user && userStore.user.roleId
      if (userRoleId == null || to.meta.roles.includes(userRoleId)) {
        /* 角色尚未加载时先放行（页面加载后会拉取用户信息），有权时放行 */
        next()
      } else {
        /* 无权访问，跳转首页 */
        next({ path: '/' })
      }
    } else {
      /* 正常放行 */
      next()
    }
  } else {
    /* 未登录状态 */
    if (whiteList.includes(to.path)) {
      /* 目标页面在白名单内，允许直接访问 */
      next()
    } else {
      /* 目标页面需要登录，重定向到登录页，并携带原始目标路径以便登录后跳回 */
      next(`/login?redirect=${to.fullPath}`)
    }
  }
})

/**
 * 全局后置导航守卫
 * 路由跳转完成后关闭进度条
 */
router.afterEach(() => {
  NProgress.done()
})

export default router
