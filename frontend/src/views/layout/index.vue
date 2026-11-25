<template>
  <el-container class="layout-container">
    <!-- 左侧工程列表侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '260px'" class="layout-sidebar">
      <div class="sidebar-logo" :class="{ 'is-collapse': isCollapse }">
        <img src="" alt="" class="logo-icon" style="display:none" />
        <h1 v-if="!isCollapse" class="logo-title">堤防工程文档管理</h1>
        <h1 v-else class="logo-title-short">堤防</h1>
      </div>

      <el-scrollbar class="sidebar-scrollbar">
        <div v-if="!isCollapse" class="project-list">
          <div
            v-for="basin in groupedProjects"
            :key="basin.name"
            class="basin-group"
          >
            <div class="basin-title">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ basin.name }}</span>
            </div>
            <div
              v-for="project in basin.projects"
              :key="project.id"
              class="project-item"
              :class="{ 'is-active': currentProject && currentProject.id === project.id }"
              @click="selectProject(project)"
            >
              <el-icon class="project-icon"><Folder /></el-icon>
              <span class="project-name">{{ project.projectName }}</span>
              <el-tag
                :type="statusTagType(project.status)"
                size="small"
                class="project-status"
              >{{ project.status }}</el-tag>
            </div>
          </div>
          <el-empty v-if="groupedProjects.length === 0" description="暂无工程数据" :image-size="60" />
        </div>
        <div v-else class="project-list-collapsed">
          <el-tooltip
            v-for="project in allProjects"
            :key="project.id"
            :content="project.projectName"
            placement="right"
          >
            <div
              class="project-item-mini"
              :class="{ 'is-active': currentProject && currentProject.id === project.id }"
              @click="selectProject(project)"
            >
              <el-icon><Folder /></el-icon>
            </div>
          </el-tooltip>
        </div>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container class="layout-main-wrapper">
      <!-- 顶部导航 + 功能菜单 -->
      <el-header class="layout-header">
        <div class="header-left">
          <div class="collapse-btn" @click="toggleCollapse">
            <el-icon :size="20">
              <component :is="isCollapse ? 'Expand' : 'Fold'" />
            </el-icon>
          </div>

          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            :ellipsis="false"
            router
            class="top-nav-menu"
          >
            <el-menu-item index="/dashboard">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>

            <el-sub-menu v-if="canSeeDocMenu" index="doc-group">
              <template #title>
                <el-icon><Document /></el-icon>
                <span>文档管理</span>
              </template>
              <el-menu-item index="/document/list">
                <el-icon><Document /></el-icon>
                文档列表
              </el-menu-item>
              <el-menu-item v-if="canManageDocCategory" index="/document/category">
                <el-icon><FolderOpened /></el-icon>
                文档分类
              </el-menu-item>
            </el-sub-menu>

            <el-menu-item v-if="canSeeProjectMenu" index="/project/list">
              <el-icon><OfficeBuilding /></el-icon>
              <span>工程管理</span>
            </el-menu-item>

            <el-sub-menu v-if="canSeeAuditMenu" index="audit-group">
              <template #title>
                <el-icon><EditPen /></el-icon>
                <span>文档审核</span>
              </template>
              <el-menu-item index="/audit/pending">
                <el-icon><EditPen /></el-icon>
                待审核文档
              </el-menu-item>
              <el-menu-item index="/audit/record">
                <el-icon><Finished /></el-icon>
                审核记录
              </el-menu-item>
            </el-sub-menu>

            <el-sub-menu v-if="canSeeSystemMenu" index="system-group">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/system/user">
                <el-icon><User /></el-icon>
                用户管理
              </el-menu-item>
              <el-menu-item index="/system/role">
                <el-icon><UserFilled /></el-icon>
                角色管理
              </el-menu-item>
              <el-menu-item index="/system/log">
                <el-icon><Notebook /></el-icon>
                操作日志
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </div>

        <div class="header-right">
          <el-tag class="role-tag" type="info" effect="plain" size="small">
            {{ roleName }}
          </el-tag>
          <el-dropdown trigger="click" @command="handleDropdownCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar" class="user-avatar">
                <span>{{ userStore.user.username?.charAt(0)?.toUpperCase() }}</span>
              </el-avatar>
              <span class="username">{{ userStore.user.realName || userStore.user.username }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 面包屑 -->
      <div class="breadcrumb-bar">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item
            v-if="currentProject"
            @click="goToProjectDetail"
            class="breadcrumb-clickable"
          >
            {{ currentProject.projectName }}
          </el-breadcrumb-item>
          <el-breadcrumb-item
            v-for="item in breadcrumbList"
            :key="item.path"
          >
            {{ item.meta?.title || item.name }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <!-- 主内容区域 -->
      <el-main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/index'
import { getAllProjects } from '@/api/project'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const allProjects = ref([])

const currentProject = computed(() => userStore.currentProject)

const roleId = computed(() => userStore.user.roleId)

const roleName = computed(() => {
  const map = { 1: '超级管理员', 2: '审核人员', 3: '普通用户', 4: '管理员' }
  return map[roleId.value] || '未知角色'
})

const canSeeDocMenu = computed(() => [1, 3, 4].includes(roleId.value))
// 文档分类仅超级管理员(1)和管理员(4)可见，普通用户(3)无管理权限
const canManageDocCategory = computed(() => [1, 4].includes(roleId.value))
const canSeeProjectMenu = computed(() => [1, 4].includes(roleId.value))
const canSeeAuditMenu = computed(() => [1, 2].includes(roleId.value))
const canSeeSystemMenu = computed(() => roleId.value === 1)

const userAvatar = computed(() => userStore.user.avatar || '')

const activeMenu = computed(() => route.path)

const breadcrumbList = computed(() => {
  return route.matched
    .filter(item => item.meta && item.meta.title && item.name !== 'Layout')
})

const groupedProjects = computed(() => {
  const map = {}
  allProjects.value.forEach(p => {
    const basin = p.riverBasin || '其他流域'
    if (!map[basin]) map[basin] = []
    map[basin].push(p)
  })
  return Object.keys(map).map(name => ({ name, projects: map[name] }))
})

function statusTagType(status) {
  const types = { '在建': 'primary', '已竣工': 'success', '规划中': 'warning', '运维中': 'info' }
  return types[status] || 'info'
}

function selectProject(project) {
  userStore.setCurrentProject(project)
  router.push(`/project/detail/${project.id}`)
}

function goToProjectDetail() {
  if (currentProject.value) {
    router.push(`/project/detail/${currentProject.value.id}`)
  }
}

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

function handleDropdownCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

async function loadProjects() {
  try {
    const res = await getAllProjects()
    if (res.code === 200) {
      allProjects.value = res.data || []
    }
  } catch (e) {
    console.error('加载工程列表失败:', e)
  }
}

onMounted(() => {
  if (userStore.token && !userStore.user.id) {
    userStore.loadUserInfo()
  }
  loadProjects()
})
</script>

<style lang="scss" scoped>
.layout-container {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* 左侧侧边栏 */
.layout-sidebar {
  background: linear-gradient(180deg, #1B3A5C 0%, #15304d 100%);
  overflow: hidden;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.15);
}

.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background-color: #152e4a;
  flex-shrink: 0;
  &.is-collapse { padding: 0; }
}

.logo-title {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  letter-spacing: 1px;
}

.logo-title-short {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
}

.sidebar-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* 工程列表 */
.project-list {
  padding: 8px 0;
}

.basin-group {
  margin-bottom: 4px;
}

.basin-title {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px 6px;
  font-size: 12px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.45);
  text-transform: uppercase;
  letter-spacing: 1px;
  .el-icon { font-size: 13px; }
}

.project-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px 10px 28px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.75);
  font-size: 13px;
  transition: all 0.2s ease;
  border-left: 3px solid transparent;

  &:hover {
    background-color: rgba(42, 157, 143, 0.12);
    color: #fff;
  }

  &.is-active {
    background-color: rgba(42, 157, 143, 0.22);
    color: #2A9D8F;
    border-left-color: #2A9D8F;
  }
}

.project-icon {
  font-size: 15px;
  flex-shrink: 0;
}

.project-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.project-status {
  flex-shrink: 0;
  transform: scale(0.85);
}

/* 折叠时的工程列表 */
.project-list-collapsed {
  padding: 8px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.project-item-mini {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.6);
  transition: all 0.2s ease;

  &:hover {
    background-color: rgba(42, 157, 143, 0.15);
    color: #fff;
  }

  &.is-active {
    background-color: rgba(42, 157, 143, 0.25);
    color: #2A9D8F;
  }
}

/* 右侧主体 */
.layout-main-wrapper {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #f0f2f5;
}

/* 顶部导航 */
.layout-header {
  height: 56px;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  z-index: 10;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  overflow: hidden;
}

.collapse-btn {
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 6px;
  transition: all 0.2s ease;
  color: #555;
  flex-shrink: 0;
  &:hover {
    background-color: #f0f2f5;
    color: #1B3A5C;
  }
}

/* 顶部水平菜单 */
.top-nav-menu {
  border-bottom: none !important;
  height: 56px;
  flex: 1;
  overflow: hidden;

  :deep(.el-menu-item) {
    height: 56px;
    line-height: 56px;
    font-size: 14px;
    border-bottom: 2px solid transparent !important;
    &.is-active {
      border-bottom-color: #2A9D8F !important;
      color: #2A9D8F !important;
    }
  }

  :deep(.el-sub-menu .el-sub-menu__title) {
    height: 56px;
    line-height: 56px;
    font-size: 14px;
    border-bottom: 2px solid transparent !important;
  }

  :deep(.el-sub-menu.is-active .el-sub-menu__title) {
    border-bottom-color: #2A9D8F !important;
    color: #2A9D8F !important;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.role-tag {
  font-size: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 8px;
  transition: background-color 0.2s ease;
  &:hover { background-color: #f5f7fa; }
}

.user-avatar {
  background-color: #2A9D8F;
  color: #fff;
  font-weight: 600;
  font-size: 13px;
}

.username {
  margin-left: 8px;
  font-size: 14px;
  color: #333;
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  margin-left: 4px;
  color: #999;
  font-size: 12px;
}

/* 面包屑 */
.breadcrumb-bar {
  padding: 10px 20px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
  flex-shrink: 0;
}

.breadcrumb-clickable {
  cursor: pointer;
  :deep(.el-breadcrumb__inner) {
    color: #2A9D8F;
    cursor: pointer;
    &:hover { color: #1B8A7D; }
  }
}

/* 主内容区域 */
.layout-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background-color: #f0f2f5;
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(12px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-12px);
}
</style>
