<!--
  审核记录页面 - 堤防工程文档管理系统
  功能说明：
    1. 展示已完成审核的历史记录列表
    2. 支持按文档标题和审核状态进行搜索筛选
    3. 审核状态以彩色标签区分（通过=绿色，驳回=红色）
    4. 仅供查看，不提供编辑操作
-->
<template>
  <div class="record-container">
    <el-card shadow="never" class="record-card">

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
        <!-- 审核状态下拉选择 -->
        <el-select
          v-model="queryParams.auditStatus"
          placeholder="审核状态"
          clearable
          style="width: 200px"
        >
          <el-option label="全部" value="" />
          <el-option label="通过" :value="1" />
          <el-option label="驳回" :value="2" />
        </el-select>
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
        class="record-table"
      >
        <!-- 文档标题列 -->
        <el-table-column prop="docTitle" label="文档标题" min-width="180" show-overflow-tooltip />
        <!-- 审核状态列，使用不同颜色的标签区分 -->
        <el-table-column label="审核状态" min-width="100">
          <template #default="{ row }">
            <!-- 通过显示绿色标签，驳回显示红色标签 -->
            <el-tag v-if="row.auditStatus === 1" type="success">通过</el-tag>
            <el-tag v-else-if="row.auditStatus === 2" type="danger">驳回</el-tag>
          </template>
        </el-table-column>
        <!-- 审核意见列 -->
        <el-table-column prop="auditRemark" label="审核意见" min-width="200" show-overflow-tooltip />
        <!-- 审核人列 -->
        <el-table-column prop="auditByName" label="审核人" min-width="100" />
        <!-- 审核时间列（使用 formatDate 格式化） -->
        <el-table-column label="审核时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无审核记录" />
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
  </div>
</template>

<script setup>
/**
 * 审核记录页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 展示审核历史记录，支持搜索筛选和分页浏览
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getAuditRecords } from '@/api/audit'
import { formatDate } from '@/utils/date'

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
  pageNum: 1,          // 当前页码
  pageSize: 10,        // 每页条数
  docTitle: '',        // 搜索关键词：文档标题
  auditStatus: ''      // 筛选条件：审核状态（空=全部，1=通过，2=驳回）
})

/* ==================== 数据加载 ==================== */

/**
 * 获取审核记录列表
 * 调用后端分页接口，更新表格数据和总条数
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getAuditRecords(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取审核记录失败:', error)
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
 * 清空所有搜索条件，恢复默认分页参数后重新查询
 */
function handleReset() {
  queryParams.docTitle = ''
  queryParams.auditStatus = ''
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

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.record-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.record-card {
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
.record-table {
  width: 100%;
}

/* ============ 分页器容器 ============ */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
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
