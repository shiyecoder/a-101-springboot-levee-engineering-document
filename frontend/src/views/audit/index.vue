<!--
  待审核文档页面 - 堤防工程文档管理系统
  功能说明：
    1. 展示所有待审核的文档列表，支持按文档标题搜索
    2. 提供审核操作弹窗，管理员可选择通过或驳回
    3. 审核通过/驳回后自动刷新列表
-->
<template>
  <div class="audit-container">
    <el-card shadow="never" class="audit-card">

      <!-- ==================== 搜索区域 ==================== -->
      <div class="search-bar">
        <!-- 文档标题搜索框 -->
        <el-input
          v-model="queryParams.docTitle"
          placeholder="请输入文档标题"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 搜索按钮 -->
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <!-- 重置按钮 -->
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <!-- ==================== 数据表格 ==================== -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        class="audit-table"
      >
        <!-- 文档标题列 -->
        <el-table-column prop="docTitle" label="文档标题" min-width="180" show-overflow-tooltip />
        <!-- 文档分类列 -->
        <el-table-column prop="categoryName" label="文档分类" min-width="120" show-overflow-tooltip />
        <!-- 关联工程列 -->
        <el-table-column prop="projectName" label="关联工程" min-width="150" show-overflow-tooltip />
        <!-- 所在流域列 -->
        <el-table-column prop="riverBasin" label="所在流域" min-width="120" show-overflow-tooltip />
        <!-- 文件类型列 -->
        <el-table-column prop="fileType" label="文件类型" min-width="100" />
        <!-- 上传人列 -->
        <el-table-column prop="uploadByName" label="上传人" min-width="100" />
        <!-- 上传时间列（使用 formatDate 格式化） -->
        <el-table-column label="上传时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="160" fixed="right">
          <template #default="{ row }">
            <!-- 预览按钮：先看清文档内容再决定是否通过 -->
            <el-button type="info" text bg size="small" :icon="View" @click="handlePreview(row)">预览</el-button>
            <!-- 审核按钮，点击后打开审核弹窗 -->
            <el-button type="primary" text bg size="small" @click="handleAudit(row)">审核</el-button>
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无待审核文档" />
        </template>
      </el-table>

      <!-- ==================== 分页器 ==================== -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- ==================== 文档预览弹窗（仅查看，不审核） ==================== -->
    <el-dialog
      v-model="previewDialogVisible"
      title="文档预览"
      width="900px"
      top="5vh"
      destroy-on-close
    >
      <div class="preview-host">
        <doc-preview
          :file-path="currentDoc.filePath"
          :file-name="currentDoc.fileName"
          :file-size="currentDoc.fileSize"
          :doc-id="currentDoc.id"
          :metadata="currentDoc"
          @download="downloadCurrent"
        />
      </div>
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="goAuditFromPreview">前往审核</el-button>
      </template>
    </el-dialog>

    <!-- ==================== 审核弹窗（左侧预览 + 右侧审核） ==================== -->
    <el-dialog
      v-model="auditDialogVisible"
      title="文档审核"
      width="1100px"
      top="5vh"
      :close-on-click-modal="false"
      @closed="resetAuditForm"
    >
      <el-row :gutter="16" class="audit-row">
        <!-- 左：预览 -->
        <el-col :span="14" class="audit-row__col">
          <div class="audit-section-title">
            <el-icon><View /></el-icon>
            <span>文档内容预览</span>
            <span class="audit-section-tip">请先查看文档内容，再决定是否通过审核</span>
          </div>
          <div class="audit-preview-host">
            <doc-preview
              :file-path="currentDoc.filePath"
              :file-name="currentDoc.fileName"
              :file-size="currentDoc.fileSize"
              :doc-id="currentDoc.id"
              :metadata="currentDoc"
              @download="downloadCurrent"
            />
          </div>
        </el-col>

        <!-- 右：基本信息 + 审核表单 -->
        <el-col :span="10" class="audit-row__col">
          <div class="audit-section-title">
            <el-icon><Document /></el-icon>
            <span>文档信息 & 审核</span>
          </div>

          <div class="audit-doc-info">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="文档标题">{{ currentDoc.docTitle }}</el-descriptions-item>
              <el-descriptions-item label="文档分类">{{ currentDoc.categoryName || '--' }}</el-descriptions-item>
              <el-descriptions-item label="关联工程">{{ currentDoc.projectName || '--' }}</el-descriptions-item>
              <el-descriptions-item label="所在流域">{{ currentDoc.riverBasin || '--' }}</el-descriptions-item>
              <el-descriptions-item label="文件类型">{{ currentDoc.fileType || '--' }}</el-descriptions-item>
              <el-descriptions-item label="上传人">{{ currentDoc.uploadByName || '--' }}</el-descriptions-item>
              <el-descriptions-item label="上传时间">{{ formatDate(currentDoc.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="关键词">{{ currentDoc.keywords || '无' }}</el-descriptions-item>
              <el-descriptions-item label="文档描述">{{ currentDoc.description || '无' }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <el-form
            ref="auditFormRef"
            :model="auditForm"
            :rules="auditRules"
            label-width="90px"
            class="audit-form"
          >
            <el-form-item label="审核结果" prop="auditStatus">
              <el-radio-group v-model="auditForm.auditStatus">
                <el-radio :value="1">通过</el-radio>
                <el-radio :value="2">驳回</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="审核意见" prop="auditRemark">
              <el-input
                v-model="auditForm.auditRemark"
                type="textarea"
                :rows="4"
                placeholder="请基于文档内容填写审核意见"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>

      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditLoading" @click="handleConfirmAudit">确认审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 待审核文档页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 包含列表查询、搜索筛选、分页、审核操作等功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, View, Document } from '@element-plus/icons-vue'
import { getPendingList, auditDoc } from '@/api/audit'
import { formatDate } from '@/utils/date'
import DocPreview from '@/components/DocPreview.vue'

/* ============ 表格数据与加载状态 ============ */
/** 表格数据列表 */
const tableData = ref([])
/** 数据总条数（用于分页） */
const total = ref(0)
/** 表格加载状态 */
const loading = ref(false)

/* ============ 查询参数 ============ */
/** 搜索与分页参数 */
const queryParams = reactive({
  pageNum: 1,      // 当前页码
  pageSize: 10,    // 每页条数
  docTitle: ''     // 搜索关键词：文档标题
})

/* ============ 预览弹窗相关 ============ */
const previewDialogVisible = ref(false)

/* ============ 审核弹窗相关 ============ */
/** 审核弹窗是否可见 */
const auditDialogVisible = ref(false)
/** 审核提交中状态 */
const auditLoading = ref(false)
/** 审核表单引用（用于表单校验） */
const auditFormRef = ref(null)
/** 当前正在审核的文档对象 */
const currentDoc = ref({})

/** 审核表单数据 */
const auditForm = reactive({
  auditStatus: 1,    // 审核结果：1=通过，2=驳回，默认通过
  auditRemark: ''    // 审核意见
})

/** 审核表单校验规则 */
const auditRules = {
  auditStatus: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ]
}

/* ==================== 数据加载 ==================== */

/**
 * 获取待审核文档列表
 * 调用后端分页接口，更新表格数据和总条数
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getPendingList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取待审核列表失败:', error)
  } finally {
    loading.value = false
  }
}

/* ==================== 搜索与重置 ==================== */

/**
 * 搜索按钮点击处理
 * 将页码重置为第一页后重新查询
 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置按钮点击处理
 * 清空搜索条件，恢复默认分页参数后重新查询
 */
function handleReset() {
  queryParams.docTitle = ''
  queryParams.pageNum = 1
  loadData()
}

/* ==================== 分页处理 ==================== */

/**
 * 每页条数变化时触发
 * @param {number} val - 新的每页条数
 */
function handleSizeChange(val) {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  loadData()
}

/**
 * 当前页码变化时触发
 * @param {number} val - 新的页码
 */
function handleCurrentChange(val) {
  queryParams.pageNum = val
  loadData()
}

/* ==================== 预览操作 ==================== */
function handlePreview(row) {
  currentDoc.value = { ...row }
  previewDialogVisible.value = true
}

function goAuditFromPreview() {
  previewDialogVisible.value = false
  auditDialogVisible.value = true
}

/** 下载当前预览中的文档（带 token） */
function downloadCurrent() {
  const id = currentDoc.value?.id
  if (!id) return
  const token = localStorage.getItem('token')
  const xhr = new XMLHttpRequest()
  xhr.open('GET', `/api/document/download/${id}`, true)
  xhr.setRequestHeader('Authorization', `Bearer ${token}`)
  xhr.responseType = 'blob'
  xhr.onload = function () {
    if (xhr.status === 200) {
      const url = window.URL.createObjectURL(new Blob([xhr.response]))
      const a = document.createElement('a')
      a.href = url
      a.download = currentDoc.value.fileName || 'download'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } else {
      ElMessage.error('文件下载失败')
    }
  }
  xhr.onerror = () => ElMessage.error('文件下载失败')
  xhr.send()
}

/* ==================== 审核操作 ==================== */

/**
 * 点击审核按钮，打开审核弹窗
 * @param {Object} row - 当前行的文档数据
 */
function handleAudit(row) {
  currentDoc.value = { ...row }
  auditDialogVisible.value = true
}

/**
 * 确认审核
 * 校验表单后调用审核接口，成功后关闭弹窗并刷新列表
 */
async function handleConfirmAudit() {
  try {
    await auditFormRef.value.validate()
    auditLoading.value = true
    const res = await auditDoc({
      docId: currentDoc.value.id,
      auditStatus: auditForm.auditStatus,
      auditRemark: auditForm.auditRemark
    })
    if (res.code === 200) {
      ElMessage.success('审核操作成功')
      auditDialogVisible.value = false
      /* 刷新列表数据 */
      loadData()
    }
  } catch (error) {
    console.error('审核操作失败:', error)
  } finally {
    auditLoading.value = false
  }
}

/**
 * 重置审核表单
 * 弹窗关闭时调用，恢复默认值并清除校验状态
 */
function resetAuditForm() {
  auditForm.auditStatus = 1
  auditForm.auditRemark = ''
  auditFormRef.value?.resetFields()
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.audit-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.audit-card {
  border-radius: 8px;
}

/* ============ 搜索栏 ============ */
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

/* ============ 表格样式 ============ */
.audit-table {
  width: 100%;
}

/* ============ 分页器容器 ============ */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ============ 审核弹窗中的文档信息区域 ============ */
.audit-doc-info {
  margin-bottom: 14px;
}

/* ============ 审核表单间距 ============ */
.audit-form {
  padding-top: 6px;
}

/* ============ 审核弹窗双栏布局 ============ */
.audit-row { height: 70vh; }
.audit-row__col {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;

  &:last-child {
    overflow-y: auto;
  }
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

  .audit-section-tip {
    font-weight: normal;
    font-size: 12px;
    color: #909399;
    margin-left: 8px;
  }
}

.audit-preview-host {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

/* 纯预览弹窗 */
.preview-host {
  height: 70vh;
  overflow: hidden;
}

/* ============ Element Plus 主题色覆盖 ============ */
:deep(.el-button--primary) {
  background-color: #1B3A5C;
  border-color: #1B3A5C;

  &:hover,
  &:focus {
    background-color: #244b73;
    border-color: #244b73;
  }
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #1B3A5C;
}
</style>
