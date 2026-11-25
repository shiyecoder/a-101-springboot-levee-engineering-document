<!--
  文档管理页面 - 堤防工程文档管理系统
  功能：工程文档的搜索、列表展示、上传、编辑、查看详情、下载、删除操作
  包含多条件搜索栏、数据表格、分页、上传/编辑弹窗、查看详情弹窗
-->
<template>
  <div class="document-container">
    <!-- ==================== 智能检索栏 ==================== -->
    <el-card class="smart-search-card" shadow="hover">
      <div class="smart-search-bar">
        <div class="smart-search-icon">
          <el-icon :size="22"><MagicStick /></el-icon>
        </div>
        <div class="smart-search-input-wrap">
          <div class="smart-search-title">
            智能检索
            <span class="smart-search-tip">基于嵌入模型的语义检索，理解词义关联（如"大坝渗水治理"可召回"堤防防渗加固"），按相似度从高到低排序</span>
          </div>
          <div class="smart-search-input-row">
            <el-input
              v-model="smartKeyword"
              placeholder="请描述要查找的内容，例如：大坝渗水治理方案 / 河堤抢险应急预案..."
              clearable
              size="large"
              @keyup.enter="handleSmartSearch"
              @clear="exitSmartMode"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" size="large" :icon="Search" @click="handleSmartSearch">
              检索
            </el-button>
            <el-button v-if="smartMode" size="large" :icon="Close" @click="exitSmartMode">
              退出智能检索
            </el-button>
          </div>
        </div>
      </div>
      <div v-if="smartMode" class="smart-search-status">
        <el-tag type="success" effect="plain">语义检索模式</el-tag>
        共找到
        <span class="smart-search-count">{{ pagination.total }}</span>
        条与「<strong>{{ activeKeyword }}</strong>」语义相关的文档，已按相似度从高到低排序
      </div>
    </el-card>

    <!-- ==================== 搜索栏区域 ==================== -->
    <el-card v-show="!smartMode" class="search-card" shadow="hover">
      <el-form :model="searchForm" inline class="search-form">
        <!-- 文档标题搜索 -->
        <el-form-item label="文档标题">
          <el-input
            v-model="searchForm.docTitle"
            placeholder="请输入文档标题"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 文档分类：使用级联选择器加载分类树 -->
        <el-form-item label="文档分类">
          <el-cascader
            v-model="searchForm.categoryId"
            :options="categoryTree"
            :props="{ value: 'id', label: 'categoryName', children: 'children', checkStrictly: true, emitPath: false }"
            placeholder="请选择分类"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <!-- 关联工程：从工程列表接口获取选项 -->
        <el-form-item label="关联工程">
          <el-select
            v-model="searchForm.projectId"
            placeholder="请选择工程"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="item in projectList"
              :key="item.id"
              :label="item.projectName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 审核状态选择（普通用户只能看到已通过文档，故隐藏此筛选项） -->
        <el-form-item v-if="showAuditStatus" label="审核状态">
          <el-select
            v-model="searchForm.auditStatus"
            placeholder="请选择状态"
            clearable
            style="width: 200px"
          >
            <el-option label="全部" value="" />
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>

        <!-- 所在流域选择 -->
        <el-form-item label="所在流域">
          <el-select
            v-model="searchForm.riverBasin"
            placeholder="请选择流域"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="item in riverBasinOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <!-- 上传时间范围选择 -->
        <el-form-item label="上传时间">
          <el-date-picker
            v-model="searchForm.uploadTimeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            unlink-panels
            style="width: 260px"
          />
        </el-form-item>

        <!-- 搜索和重置按钮 -->
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- ==================== 工具栏与数据表格 ==================== -->
    <el-card class="table-card" shadow="hover">
      <!-- 上传文档按钮 -->
      <div class="table-toolbar">
        <el-button v-if="canUpload" type="primary" :icon="Upload" @click="handleAdd">上传文档</el-button>
      </div>

      <!-- 文档数据表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <!-- 智能检索：序号/匹配度列 -->
        <el-table-column v-if="smartMode" label="排名" width="70" align="center">
          <template #default="{ $index }">
            <el-tag
              :type="getRankTagType($index + (pagination.pageNum - 1) * pagination.pageSize)"
              effect="dark"
              size="small"
            >
              {{ $index + 1 + (pagination.pageNum - 1) * pagination.pageSize }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="smartMode" label="匹配度" width="200">
          <template #default="{ row }">
            <div class="relevance-cell">
              <el-progress
                :percentage="row.relevanceScore || 0"
                :color="getScoreColor(row.relevanceScore)"
                :stroke-width="10"
                style="flex: 1"
              />
              <span class="relevance-fields" v-if="row.matchFields">
                {{ row.matchFields }}
              </span>
            </div>
          </template>
        </el-table-column>

        <!-- 文档标题列 -->
        <el-table-column prop="docTitle" label="文档标题" show-overflow-tooltip />
        <!-- 文档分类列 -->
        <el-table-column prop="categoryName" label="文档分类" show-overflow-tooltip />
        <!-- 关联工程列 -->
        <el-table-column prop="projectName" label="关联工程" show-overflow-tooltip />
        <!-- 所在流域列 -->
        <el-table-column prop="riverBasin" label="所在流域" show-overflow-tooltip />
        <!-- 文件类型列 -->
        <el-table-column prop="fileType" label="文件类型" show-overflow-tooltip />
        <!-- 文件大小列：格式化为 KB/MB -->
        <el-table-column label="文件大小" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <!-- 审核状态列：普通用户不展示 -->
        <el-table-column v-if="showAuditStatus" label="审核状态" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag :type="getAuditTagType(row.auditStatus)" effect="light">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 上传人列 -->
        <el-table-column prop="uploadByName" label="上传人" show-overflow-tooltip />
        <!-- 上传时间列：使用 formatDate 格式化 -->
        <el-table-column label="上传时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.createTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <!-- 下载次数列 -->
        <el-table-column prop="downloadCount" label="下载次数" show-overflow-tooltip />
        <!-- 操作列：查看、编辑、删除、下载 -->
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" text bg size="small" :icon="View" @click="handleView(row)">查看</el-button>
            <el-button v-if="canUpload" type="primary" text bg size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="canUpload" type="danger" text bg size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            <el-button type="success" text bg size="small" :icon="Download" @click="handleDownload(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- ==================== 分页组件 ==================== -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- ==================== 上传/编辑文档弹窗 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      destroy-on-close
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        class="doc-form"
      >
        <!-- 文档标题 -->
        <el-form-item label="文档标题" prop="docTitle">
          <el-input v-model="form.docTitle" placeholder="请输入文档标题" />
        </el-form-item>

        <!-- 文档分类：级联选择分类树 -->
        <el-form-item label="文档分类" prop="categoryId">
          <el-cascader
            v-model="form.categoryId"
            :options="categoryTree"
            :props="{ value: 'id', label: 'categoryName', children: 'children', checkStrictly: true, emitPath: false }"
            placeholder="请选择文档分类"
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <!-- 关联工程 -->
        <el-form-item label="关联工程" prop="projectId">
          <el-select
            v-model="form.projectId"
            placeholder="请选择关联工程"
            filterable
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="item in projectList"
              :key="item.id"
              :label="item.projectName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 所在流域 -->
        <el-form-item label="所在流域" prop="riverBasin">
          <el-select v-model="form.riverBasin" placeholder="请选择流域" clearable style="width: 100%">
            <el-option
              v-for="item in riverBasinOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <!-- 关键词 -->
        <el-form-item label="关键词" prop="keywords">
          <el-input v-model="form.keywords" placeholder="请输入关键词，多个用逗号分隔" />
        </el-form-item>

        <!-- 文档描述 -->
        <el-form-item label="文档描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入文档描述信息"
          />
        </el-form-item>

        <!-- 文件上传 -->
        <el-form-item label="上传文件" prop="filePath">
          <el-upload
            class="file-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :on-success="handleFileUploadSuccess"
            :before-upload="beforeFileUpload"
            :limit="1"
            :on-exceed="handleFileExceed"
            :file-list="fileList"
            drag
          >
            <el-icon :size="40" class="upload-icon"><UploadFilled /></el-icon>
            <div class="el-upload__text">拖拽文件到此处，或 <em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持常见文档格式，单文件不超过 50MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- ==================== 查看详情弹窗（含预览） ==================== -->
    <el-dialog
      v-model="detailVisible"
      title="文档详情"
      width="1100px"
      top="5vh"
      destroy-on-close
    >
      <el-row :gutter="16" class="detail-row">
        <el-col :span="14">
          <div class="audit-section-title">
            <el-icon><View /></el-icon>
            <span>文档预览</span>
          </div>
          <div class="detail-preview-host">
            <doc-preview
              :file-path="detailData.filePath"
              :file-name="detailData.fileName"
              :file-size="detailData.fileSize"
              :doc-id="detailData.id"
              :metadata="detailData"
              @download="handleDownload(detailData)"
            />
          </div>
        </el-col>
        <el-col :span="10" class="detail-info-col">
          <div class="audit-section-title">
            <el-icon><Document /></el-icon>
            <span>详细信息</span>
          </div>
      <el-descriptions :column="1" border size="small" class="doc-detail">
        <el-descriptions-item label="文档标题">
          {{ detailData.docTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="文档分类">
          {{ detailData.categoryName }}
        </el-descriptions-item>
        <el-descriptions-item label="关联工程">
          {{ detailData.projectName }}
        </el-descriptions-item>
        <el-descriptions-item label="所在流域">
          {{ detailData.riverBasin }}
        </el-descriptions-item>
        <el-descriptions-item label="文件类型">
          {{ detailData.fileType }}
        </el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ formatFileSize(detailData.fileSize) }}
        </el-descriptions-item>
        <el-descriptions-item v-if="showAuditStatus" label="审核状态">
          <el-tag :type="getAuditTagType(detailData.auditStatus)" effect="light">
            {{ getAuditStatusText(detailData.auditStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关键词">
          {{ detailData.keywords || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="上传人">
          {{ detailData.uploadByName }}
        </el-descriptions-item>
        <el-descriptions-item label="上传时间">
          {{ formatDate(detailData.createTime, 'YYYY-MM-DD HH:mm:ss') }}
        </el-descriptions-item>
        <el-descriptions-item label="下载次数">
          {{ detailData.downloadCount || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="文件名称">
          {{ detailData.fileName }}
        </el-descriptions-item>
        <el-descriptions-item label="文档描述">
          {{ detailData.description || '无' }}
        </el-descriptions-item>
      </el-descriptions>
        </el-col>
      </el-row>

      <!-- 详情弹窗底部按钮 -->
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
        <el-button type="success" :icon="Download" @click="handleDownload(detailData)">下载文档</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 文档管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 实现文档的多条件搜索、分页列表、上传、编辑、查看详情、下载、删除功能
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Upload, Edit, Delete, View, Download, UploadFilled, Plus,
  MagicStick, Close, Document
} from '@element-plus/icons-vue'
import DocPreview from '@/components/DocPreview.vue'
import { getDocList, addDoc, updateDoc, deleteDoc, getDocById, smartSearchDoc } from '@/api/document'
import { getCategoryTree } from '@/api/category'
import { getAllProjects } from '@/api/project'
import { formatDate } from '@/utils/date'
import { useUserStore } from '@/store/index'

const userStore = useUserStore()
const canUpload = computed(() => [1, 4].includes(userStore.user.roleId))
// 普通用户(3)：只能看已审核通过的文档，无需展示/筛选审核状态
const isNormalUser = computed(() => userStore.user.roleId === 3)
const showAuditStatus = computed(() => !isNormalUser.value)

/* ============ 流域选项列表 ============ */
const riverBasinOptions = [
  '长江流域',
  '黄河流域',
  '淮河流域',
  '海河流域',
  '珠江流域',
  '松花江流域',
  '太湖流域'
]

/* ============ 搜索表单数据 ============ */
const searchForm = reactive({
  docTitle: '',            // 文档标题关键词
  categoryId: null,        // 文档分类ID
  projectId: null,         // 关联工程ID
  auditStatus: '',         // 审核状态
  riverBasin: '',          // 所在流域
  uploadTimeRange: null    // 上传时间范围 [开始日期, 结束日期]
})

/* ============ 智能检索状态 ============ */
const smartKeyword = ref('')       // 智能检索输入框
const activeKeyword = ref('')      // 当前生效的检索关键词
const smartMode = ref(false)       // 是否处于智能检索模式

/* ============ 表格数据与加载状态 ============ */
const tableData = ref([])       // 表格列表数据
const loading = ref(false)       // 表格加载状态

/* ============ 分页参数 ============ */
const pagination = reactive({
  pageNum: 1,       // 当前页码
  pageSize: 10,     // 每页显示条数
  total: 0          // 总记录数
})

/* ============ 下拉数据源 ============ */
const categoryTree = ref([])    // 分类树数据（用于级联选择器）
const projectList = ref([])     // 工程列表数据（用于下拉选择）

/* ============ 上传/编辑弹窗相关状态 ============ */
const dialogVisible = ref(false)     // 弹窗是否显示
const dialogTitle = ref('上传文档')   // 弹窗标题
const formRef = ref(null)             // 表单引用
const submitLoading = ref(false)      // 提交按钮加载状态
const isEdit = ref(false)             // 标识当前操作是编辑还是新增
const fileList = ref([])              // 上传文件列表（用于回显）

/* ============ 查看详情弹窗相关状态 ============ */
const detailVisible = ref(false)     // 详情弹窗是否显示
const detailData = reactive({})      // 详情数据

/* ============ 表单数据 ============ */
const form = reactive({
  id: null,
  docTitle: '',         // 文档标题
  categoryId: null,     // 分类ID
  projectId: null,      // 关联工程ID
  riverBasin: '',       // 所在流域
  keywords: '',         // 关键词
  description: '',      // 文档描述
  filePath: '',         // 文件存储路径
  fileName: '',         // 原始文件名
  fileSize: null,       // 文件大小（字节）
  fileType: ''          // 文件类型（后缀名）
})

/* ============ 表单校验规则 ============ */
const formRules = reactive({
  docTitle: [
    { required: true, message: '请输入文档标题', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择文档分类', trigger: 'change' }
  ]
})

/* ============ 文件上传请求头（携带认证令牌） ============ */
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

/**
 * 文件大小格式化工具函数
 * 将字节数转换为人类可读的 KB/MB/GB 格式
 * @param {number} bytes - 文件大小（字节）
 * @returns {string} 格式化后的文件大小字符串
 */
function formatFileSize(bytes) {
  if (!bytes || bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const k = 1024
  /* 计算合适的单位级别 */
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  const size = (bytes / Math.pow(k, i)).toFixed(2)
  return `${size} ${units[i]}`
}

/**
 * 根据审核状态返回对应的 el-tag 类型
 * 待审核 -> warning（黄色）
 * 已通过 -> success（绿色）
 * 已驳回 -> danger（红色）
 * @param {string} status - 审核状态文本
 * @returns {string} el-tag 的 type 值
 */
function getAuditTagType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

function getAuditStatusText(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

/**
 * 加载分类树数据
 * 用于搜索栏和弹窗中的级联选择器
 */
async function loadCategoryTree() {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data || []
  } catch (error) {
    console.error('获取分类树失败:', error)
  }
}

/**
 * 加载工程列表数据
 * 用于搜索栏和弹窗中的工程下拉选择
 */
async function loadProjectList() {
  try {
    const res = await getAllProjects()
    projectList.value = res.data || []
  } catch (error) {
    console.error('获取工程列表失败:', error)
  }
}

/**
 * 加载文档列表数据
 * 智能检索模式下走 /api/document/search，否则走常规列表接口
 */
async function loadData() {
  loading.value = true
  try {
    let res
    if (smartMode.value && activeKeyword.value) {
      res = await smartSearchDoc({
        keyword: activeKeyword.value,
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      })
    } else {
      const params = {
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize,
        docTitle: searchForm.docTitle || undefined,
        categoryId: searchForm.categoryId || undefined,
        projectId: searchForm.projectId || undefined,
        auditStatus: (searchForm.auditStatus === '' || searchForm.auditStatus === null || searchForm.auditStatus === undefined) ? undefined : searchForm.auditStatus,
        riverBasin: searchForm.riverBasin || undefined
      }
      if (searchForm.uploadTimeRange && searchForm.uploadTimeRange.length === 2) {
        params.startTime = searchForm.uploadTimeRange[0]
        params.endTime = searchForm.uploadTimeRange[1]
      }
      res = await getDocList(params)
    }
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('获取文档列表失败:', error)
  } finally {
    loading.value = false
  }
}

/* ============ 智能检索操作 ============ */
function handleSmartSearch() {
  const kw = (smartKeyword.value || '').trim()
  if (!kw) {
    ElMessage.warning('请输入检索关键词')
    return
  }
  activeKeyword.value = kw
  smartMode.value = true
  pagination.pageNum = 1
  loadData()
}

function exitSmartMode() {
  smartMode.value = false
  activeKeyword.value = ''
  smartKeyword.value = ''
  pagination.pageNum = 1
  loadData()
}

/** 根据相关度评分返回进度条颜色 */
function getScoreColor(score) {
  const s = score || 0
  if (s >= 80) return '#67C23A'
  if (s >= 60) return '#409EFF'
  if (s >= 40) return '#E6A23C'
  return '#F56C6C'
}

/** 根据排名给"排名"标签上不同颜色 */
function getRankTagType(rankIdx) {
  const r = rankIdx + 1
  if (r === 1) return 'danger'
  if (r === 2) return 'warning'
  if (r === 3) return 'success'
  return 'info'
}

/**
 * 搜索按钮点击事件
 * 重置到第一页并重新加载数据
 */
function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

/**
 * 重置按钮点击事件
 * 清空所有搜索条件并重新加载数据
 */
function handleReset() {
  searchForm.docTitle = ''
  searchForm.categoryId = null
  searchForm.projectId = null
  searchForm.auditStatus = ''
  searchForm.riverBasin = ''
  searchForm.uploadTimeRange = null
  pagination.pageNum = 1
  loadData()
}

/**
 * 每页条数变化事件
 * @param {number} val - 新的每页条数
 */
function handleSizeChange(val) {
  pagination.pageSize = val
  pagination.pageNum = 1
  loadData()
}

/**
 * 页码变化事件
 * @param {number} val - 新的页码
 */
function handleCurrentChange(val) {
  pagination.pageNum = val
  loadData()
}

/**
 * 重置表单数据到初始状态
 */
function resetForm() {
  form.id = null
  form.docTitle = ''
  form.categoryId = null
  form.projectId = null
  form.riverBasin = ''
  form.keywords = ''
  form.description = ''
  form.filePath = ''
  form.fileName = ''
  form.fileSize = null
  form.fileType = ''
  fileList.value = []
}

/**
 * 上传文档按钮点击事件
 * 打开空白表单弹窗
 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '上传文档'
  dialogVisible.value = true
}

/**
 * 编辑文档按钮点击事件
 * 将选中行数据填充到表单中
 * @param {Object} row - 当前行数据
 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑文档'
  /* 将行数据赋值到表单 */
  Object.keys(form).forEach(key => {
    if (row[key] !== undefined) {
      form[key] = row[key]
    }
  })
  /* 如果已有文件，在上传组件中回显文件名 */
  if (row.fileName) {
    fileList.value = [{ name: row.fileName, url: row.filePath }]
  }
  dialogVisible.value = true
}

/**
 * 查看文档详情
 * 调用后端接口获取完整文档信息并展示
 * @param {Object} row - 当前行数据
 */
async function handleView(row) {
  try {
    const res = await getDocById(row.id)
    const data = res.data || row
    /* 清空旧数据后赋值新数据 */
    Object.keys(detailData).forEach(key => delete detailData[key])
    Object.assign(detailData, data)
    detailVisible.value = true
  } catch (error) {
    console.error('获取文档详情失败:', error)
    /* 接口调用失败时，使用表格行数据作为降级展示 */
    Object.keys(detailData).forEach(key => delete detailData[key])
    Object.assign(detailData, row)
    detailVisible.value = true
  }
}

/**
 * 删除文档按钮点击事件
 * 弹出确认对话框，确认后调用删除接口
 * @param {Object} row - 当前行数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除文档「${row.docTitle}」吗？删除后将无法恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteDoc(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除文档失败:', error)
    }
  }).catch(() => {
    /* 用户取消删除，无需处理 */
  })
}

/**
 * 下载文档操作
 * 在新窗口打开下载链接
 * @param {Object} row - 当前行数据
 */
function handleDownload(row) {
  const token = localStorage.getItem('token')
  const link = document.createElement('a')
  link.href = `/api/document/download/${row.id}`
  const xhr = new XMLHttpRequest()
  xhr.open('GET', `/api/document/download/${row.id}`, true)
  xhr.setRequestHeader('Authorization', `Bearer ${token}`)
  xhr.responseType = 'blob'
  xhr.onload = function () {
    if (xhr.status === 200) {
      const disposition = xhr.getResponseHeader('Content-Disposition')
      let fileName = row.fileName || 'download'
      if (disposition) {
        const match = disposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
        if (match && match[1]) fileName = decodeURIComponent(match[1].replace(/['"]/g, ''))
      }
      const url = window.URL.createObjectURL(new Blob([xhr.response]))
      const a = document.createElement('a')
      a.href = url
      a.download = fileName
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } else {
      ElMessage.error('文件下载失败')
    }
  }
  xhr.onerror = function () {
    ElMessage.error('文件下载失败')
  }
  xhr.send()
}

/**
 * 弹窗关闭时清除表单校验状态
 */
function handleDialogClose() {
  formRef.value?.resetFields()
  fileList.value = []
}

/**
 * 文件上传前校验
 * 限制文件大小不超过 50MB
 * @param {File} file - 待上传的文件
 * @returns {boolean} 是否通过校验
 */
function beforeFileUpload(file) {
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB！')
    return false
  }
  return true
}

/**
 * 文件数量超限提示
 */
function handleFileExceed() {
  ElMessage.warning('只能上传一个文件，请先删除已有文件')
}

/**
 * 文件上传成功回调
 * 将后端返回的文件信息保存到表单
 * @param {Object} response - 后端返回的响应数据
 * @param {Object} uploadFile - 上传组件的文件对象
 */
function handleFileUploadSuccess(response, uploadFile) {
  if (response.code === 200) {
    form.filePath = response.data || response.url || ''
    form.fileName = uploadFile.name
    form.fileSize = uploadFile.size
    /* 提取文件后缀作为文件类型 */
    const dotIndex = uploadFile.name.lastIndexOf('.')
    form.fileType = dotIndex > -1 ? uploadFile.name.substring(dotIndex + 1).toUpperCase() : ''
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.message || response.msg || '文件上传失败')
  }
}

/**
 * 表单提交事件
 * 校验通过后调用新增或更新接口
 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const data = { ...form }
      if (isEdit.value) {
        await updateDoc(data)
        ElMessage.success('更新成功')
      } else {
        await addDoc(data)
        ElMessage.success('上传成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交文档数据失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

/* ============ 页面挂载时加载初始数据 ============ */
onMounted(() => {
  loadData()
  loadCategoryTree()
  loadProjectList()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.document-container {
  padding: 16px;
  background-color: #f0f2f5;
  min-height: 100%;
}

/* ============ 智能检索卡片 ============ */
.smart-search-card {
  margin-bottom: 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #f0f7ff 0%, #ffffff 60%);
  border: 1px solid #d4e3fb;

  .smart-search-bar {
    display: flex;
    align-items: flex-start;
    gap: 14px;
  }
  .smart-search-icon {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #1B3A5C;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    margin-top: 4px;
  }
  .smart-search-input-wrap { flex: 1; min-width: 0; }
  .smart-search-title {
    font-size: 15px;
    font-weight: 600;
    color: #1B3A5C;
    margin-bottom: 8px;

    .smart-search-tip {
      font-weight: normal;
      font-size: 12px;
      color: #909399;
      margin-left: 12px;
    }
  }
  .smart-search-input-row {
    display: flex;
    gap: 10px;
    align-items: center;
  }
  .smart-search-status {
    margin-top: 12px;
    padding: 8px 12px;
    border-left: 3px solid #2A9D8F;
    background: #f5fbf9;
    font-size: 13px;
    color: #1B3A5C;
    border-radius: 0 4px 4px 0;

    .smart-search-count {
      color: #2A9D8F;
      font-weight: 700;
      margin: 0 4px;
    }
  }
}

/* 匹配度单元格 */
.relevance-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .relevance-fields {
    font-size: 11px;
    color: #909399;
    white-space: nowrap;
    flex-shrink: 0;
  }
}

/* ============ 搜索卡片 ============ */
.search-card {
  margin-bottom: 16px;
  border-radius: 8px;

  .search-form {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 0;
  }
}

/* ============ 表格卡片 ============ */
.table-card {
  border-radius: 8px;
}

/* ============ 工具栏：上传按钮区域 ============ */
.table-toolbar {
  margin-bottom: 16px;
  display: flex;
  justify-content: flex-start;
}

/* ============ 分页容器 ============ */
.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

/* ============ 文件上传组件样式 ============ */
.file-uploader {
  width: 100%;

  :deep(.el-upload) {
    width: 100%;
  }

  :deep(.el-upload-dragger) {
    width: 100%;
    padding: 20px;
  }
}

/* 上传图标颜色 */
.upload-icon {
  color: #1B3A5C;
}

/* ============ 表单弹窗内部间距 ============ */
.doc-form {
  padding: 0 20px;
}

/* ============ 详情弹窗描述列表样式 ============ */
.doc-detail {
  :deep(.el-descriptions__label) {
    font-weight: 600;
    color: #1B3A5C;
    min-width: 90px;
  }
}

/* ============ 详情弹窗双栏布局 ============ */
.detail-row { height: 70vh; }
.detail-info-col {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow-y: auto;
}
.detail-preview-host {
  height: calc(70vh - 36px);
  overflow: hidden;
}
.audit-section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #1B3A5C;
  padding: 4px 0 10px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
}

/* ============ 主色按钮覆盖 ============ */
:deep(.el-button--primary) {
  --el-button-bg-color: #1B3A5C;
  --el-button-border-color: #1B3A5C;
  --el-button-hover-bg-color: #244d78;
  --el-button-hover-border-color: #244d78;
  --el-button-active-bg-color: #152e4a;
  --el-button-active-border-color: #152e4a;
}

/* ============ 成功按钮使用青色调 ============ */
:deep(.el-button--success) {
  --el-button-bg-color: #2A9D8F;
  --el-button-border-color: #2A9D8F;
  --el-button-hover-bg-color: #35b8a8;
  --el-button-hover-border-color: #35b8a8;
  --el-button-active-bg-color: #228276;
  --el-button-active-border-color: #228276;
}
</style>
