<template>
  <div class="project-detail" v-loading="loading">
    <!-- 工程基本信息卡片 -->
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <el-icon :size="20"><OfficeBuilding /></el-icon>
            <span>工程基本信息</span>
          </div>
          <el-tag :type="statusType" size="large" effect="dark">{{ project.status || '--' }}</el-tag>
        </div>
      </template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="工程名称" :span="3">
          <span class="info-highlight">{{ project.projectName || '--' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="所属流域">{{ project.riverBasin || '--' }}</el-descriptions-item>
        <el-descriptions-item label="工程等级">
          <el-tag type="info" size="small">{{ project.projectGrade || '--' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工程长度">
          {{ project.projectLength ? project.projectLength + ' km' : '--' }}
        </el-descriptions-item>
        <el-descriptions-item label="建设单位" :span="3">{{ project.buildUnit || '--' }}</el-descriptions-item>
        <el-descriptions-item label="开工日期">{{ project.startDate || '--' }}</el-descriptions-item>
        <el-descriptions-item label="竣工日期">{{ project.endDate || '未定' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ project.createTime || '--' }}</el-descriptions-item>
        <el-descriptions-item label="工程描述" :span="3">
          {{ project.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 流域图和工程图 -->
    <el-row :gutter="16" class="map-row">
      <el-col :span="12">
        <el-card class="map-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon :size="18"><MapLocation /></el-icon>
                <span>流域图</span>
              </div>
              <el-upload
                v-if="canEdit"
                :action="uploadAction"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="(res) => handleMapUpload(res, 'basinMap')"
                :before-upload="beforeImageUpload"
                accept="image/*"
              >
                <el-button type="primary" size="small" :icon="Upload">
                  {{ project.basinMap ? '更换流域图' : '上传流域图' }}
                </el-button>
              </el-upload>
            </div>
          </template>
          <div class="map-container">
            <el-image
              v-if="project.basinMap"
              :src="project.basinMap"
              fit="contain"
              :preview-src-list="[project.basinMap]"
              class="map-image"
            >
              <template #error>
                <div class="map-placeholder">
                  <el-icon :size="48" color="#c0c4cc"><Picture /></el-icon>
                  <p>图片加载失败</p>
                </div>
              </template>
            </el-image>
            <div v-else class="map-placeholder">
              <el-icon :size="48" color="#c0c4cc"><Picture /></el-icon>
              <p>暂未上传流域图</p>
              <p class="placeholder-sub">{{ project.riverBasin || '' }} 流域示意图</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="map-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon :size="18"><PictureFilled /></el-icon>
                <span>工程图</span>
              </div>
              <el-upload
                v-if="canEdit"
                :action="uploadAction"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="(res) => handleMapUpload(res, 'engineeringMap')"
                :before-upload="beforeImageUpload"
                accept="image/*"
              >
                <el-button type="primary" size="small" :icon="Upload">
                  {{ project.engineeringMap ? '更换工程图' : '上传工程图' }}
                </el-button>
              </el-upload>
            </div>
          </template>
          <div class="map-container">
            <el-image
              v-if="project.engineeringMap"
              :src="project.engineeringMap"
              fit="contain"
              :preview-src-list="[project.engineeringMap]"
              class="map-image"
            >
              <template #error>
                <div class="map-placeholder">
                  <el-icon :size="48" color="#c0c4cc"><PictureFilled /></el-icon>
                  <p>图片加载失败</p>
                </div>
              </template>
            </el-image>
            <div v-else class="map-placeholder">
              <el-icon :size="48" color="#c0c4cc"><PictureFilled /></el-icon>
              <p>暂未上传工程图</p>
              <p class="placeholder-sub">{{ project.projectName || '' }} 工程示意图</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 工程统计概览 -->
    <!-- 普通用户只看到「文档总数」+「最新一份资料」，不看待审核 / 已驳回这些与权限无关的数据 -->
    <el-row v-if="showAuditStatus" :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card stat-card--primary" shadow="hover">
          <div class="stat-icon"><el-icon :size="28"><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ docStats.total }}</div>
            <div class="stat-label">文档总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card--success" shadow="hover">
          <div class="stat-icon"><el-icon :size="28"><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ docStats.approved }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card--warning" shadow="hover">
          <div class="stat-icon"><el-icon :size="28"><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ docStats.pending }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card--danger" shadow="hover">
          <div class="stat-icon"><el-icon :size="28"><CircleClose /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ docStats.rejected }}</div>
            <div class="stat-label">已驳回</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 工程文档列表 -->
    <el-card class="doc-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <el-icon :size="18"><Folder /></el-icon>
            <span>工程文档列表</span>
            <el-tag type="info" size="small" class="doc-count">共 {{ docTotal }} 份</el-tag>
          </div>
          <el-input
            v-model="docSearch"
            placeholder="搜索文档标题..."
            clearable
            style="width: 240px"
            @clear="loadDocs"
            @keyup.enter="loadDocs"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
      </template>

      <el-table :data="docList" stripe style="width: 100%" v-loading="docLoading">
        <el-table-column prop="docTitle" label="文档标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" show-overflow-tooltip />
        <el-table-column prop="fileType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.fileType || '--' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="showAuditStatus" label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="auditTagType(row.auditStatus)" size="small">
              {{ auditLabel(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="90" align="center" />
        <el-table-column prop="createTime" label="上传时间" width="170" />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDownload(row)">
              下载
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="docPage"
          v-model:page-size="docSize"
          :total="docTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadDocs"
          @current-change="loadDocs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/index'
import { getProjectById, updateProject } from '@/api/project'
import { getDocList, downloadDoc } from '@/api/document'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const project = ref({})

const docList = ref([])
const docTotal = ref(0)
const docPage = ref(1)
const docSize = ref(10)
const docSearch = ref('')
const docLoading = ref(false)

const docStats = ref({ total: 0, approved: 0, pending: 0, rejected: 0 })

const uploadAction = '/api/file/upload'

const canEdit = computed(() => [1, 4].includes(userStore.user.roleId))
const showAuditStatus = computed(() => userStore.user.roleId !== 3)

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const statusType = computed(() => {
  const map = { '在建': 'primary', '已竣工': 'success', '规划中': 'warning', '运维中': 'info' }
  return map[project.value.status] || 'info'
})

function auditTagType(status) {
  return { 0: 'warning', 1: 'success', 2: 'danger' }[status] || 'info'
}

function auditLabel(status) {
  return { 0: '待审核', 1: '已通过', 2: '已驳回' }[status] || '未知'
}

function beforeImageUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }
  return true
}

async function handleMapUpload(response, field) {
  if (response.code === 200 && response.data) {
    const filePath = response.data
    try {
      await updateProject({
        id: project.value.id,
        [field]: filePath
      })
      project.value[field] = filePath
      ElMessage.success('上传成功')
    } catch (e) {
      ElMessage.error('保存失败，请重试')
    }
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

async function loadProject(id) {
  loading.value = true
  try {
    const res = await getProjectById(id)
    if (res.code === 200) {
      project.value = res.data || {}
      userStore.setCurrentProject(res.data)
    }
  } catch (e) {
    ElMessage.error('加载工程信息失败')
  } finally {
    loading.value = false
  }
}

async function loadDocs() {
  const projectId = route.params.id
  if (!projectId) return
  docLoading.value = true
  try {
    const res = await getDocList({
      projectId,
      docTitle: docSearch.value || undefined,
      pageNum: docPage.value,
      pageSize: docSize.value
    })
    if (res.code === 200) {
      docList.value = res.data.list || []
      docTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载文档列表失败:', e)
  } finally {
    docLoading.value = false
  }
}

async function loadDocStats() {
  const projectId = route.params.id
  if (!projectId) return
  try {
    const [all, approved, pending, rejected] = await Promise.all([
      getDocList({ projectId, pageNum: 1, pageSize: 1 }),
      getDocList({ projectId, auditStatus: 1, pageNum: 1, pageSize: 1 }),
      getDocList({ projectId, auditStatus: 0, pageNum: 1, pageSize: 1 }),
      getDocList({ projectId, auditStatus: 2, pageNum: 1, pageSize: 1 })
    ])
    docStats.value = {
      total: all.code === 200 ? all.data.total : 0,
      approved: approved.code === 200 ? approved.data.total : 0,
      pending: pending.code === 200 ? pending.data.total : 0,
      rejected: rejected.code === 200 ? rejected.data.total : 0
    }
  } catch (e) {
    console.error('加载文档统计失败:', e)
  }
}

async function handleDownload(row) {
  try {
    const res = await downloadDoc(row.id)
    const blob = new Blob([res])
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = row.fileName || '文档'
    link.click()
    URL.revokeObjectURL(link.href)
    ElMessage.success('下载成功')
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

watch(
  () => route.params.id,
  (newId) => {
    if (newId && route.name === 'ProjectDetail') {
      loadProject(newId)
      docPage.value = 1
      loadDocs()
      loadDocStats()
    }
  }
)

onMounted(() => {
  const id = route.params.id
  if (id) {
    loadProject(id)
    loadDocs()
    loadDocStats()
  }
})
</script>

<style lang="scss" scoped>
.project-detail {
  max-width: 1400px;
}

.info-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1B3A5C;
}

.info-highlight {
  font-weight: 600;
  font-size: 15px;
  color: #1B3A5C;
}

.map-row {
  margin-bottom: 16px;
}

.map-card {
  height: 100%;
}

.map-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  border-radius: 4px;
}

.map-image {
  max-width: 100%;
  max-height: 300px;
  width: 100%;
  height: 100%;
}

.map-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  gap: 8px;
  height: 100%;

  p {
    margin: 0;
    font-size: 14px;
    color: #909399;
  }

  .placeholder-sub {
    font-size: 12px;
    color: #c0c4cc;
  }
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;

  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    width: 100%;
  }
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.stat-card--primary {
  .stat-icon { background-color: rgba(64, 158, 255, 0.1); color: #409EFF; }
  .stat-value { color: #409EFF; }
}

.stat-card--success {
  .stat-icon { background-color: rgba(103, 194, 58, 0.1); color: #67C23A; }
  .stat-value { color: #67C23A; }
}

.stat-card--warning {
  .stat-icon { background-color: rgba(230, 162, 60, 0.1); color: #E6A23C; }
  .stat-value { color: #E6A23C; }
}

.stat-card--danger {
  .stat-icon { background-color: rgba(245, 108, 108, 0.1); color: #F56C6C; }
  .stat-value { color: #F56C6C; }
}

.doc-card {
  margin-bottom: 16px;
}

.doc-count {
  margin-left: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

:deep(.el-button--primary) {
  --el-button-bg-color: #1B3A5C;
  --el-button-border-color: #1B3A5C;
  --el-button-hover-bg-color: #244d78;
  --el-button-hover-border-color: #244d78;
  --el-button-active-bg-color: #152e4a;
  --el-button-active-border-color: #152e4a;
}
</style>
