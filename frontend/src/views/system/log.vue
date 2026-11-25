<!--
  操作日志页面 - 堤防工程文档管理系统
  功能说明：
    1. 展示系统操作日志列表，支持按操作人、操作内容、时间范围搜索
    2. 请求参数列过长时截断显示，点击可查看完整内容
    3. 仅供查看，不提供增删改操作
-->
<template>
  <div class="log-container">
    <el-card shadow="never" class="log-card">

      <!-- ==================== 搜索区域 ==================== -->
      <div class="search-bar">
        <!-- 操作人搜索框 -->
        <el-input
          v-model="queryParams.username"
          placeholder="请输入操作人"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 操作内容搜索框 -->
        <el-input
          v-model="queryParams.operation"
          placeholder="请输入操作内容"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 操作时间范围选择器 -->
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          unlink-panels
          style="width: 260px"
          @change="handleDateChange"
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
        class="log-table"
      >
        <!-- 操作人列 -->
        <el-table-column prop="username" label="操作人" min-width="100" />
        <!-- 操作内容列 -->
        <el-table-column prop="operation" label="操作内容" min-width="180" show-overflow-tooltip />
        <!-- 请求方法列 -->
        <el-table-column prop="method" label="请求方法" min-width="200" show-overflow-tooltip />
        <!-- 请求参数列（超长截断，点击查看完整内容） -->
        <el-table-column label="请求参数" min-width="200">
          <template #default="{ row }">
            <div v-if="row.params" class="params-cell">
              <!-- 截断显示的参数文本 -->
              <span class="params-text">{{ truncateText(row.params, 50) }}</span>
              <!-- 当参数超过截断长度时显示查看按钮 -->
              <el-button
                v-if="row.params && row.params.length > 50"
                type="primary"
                link
                size="small"
                @click="showFullParams(row.params)"
              >
                查看
              </el-button>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <!-- IP 地址列 -->
        <el-table-column prop="ip" label="IP地址" min-width="140" />
        <!-- 操作时间列（使用 formatDate 格式化） -->
        <el-table-column label="操作时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无操作日志" />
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

    <!-- ==================== 请求参数详情弹窗 ==================== -->
    <el-dialog
      v-model="paramsDialogVisible"
      title="请求参数详情"
      width="600px"
    >
      <!-- 以代码块形式展示完整的请求参数 -->
      <pre class="params-detail">{{ fullParams }}</pre>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 操作日志页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 纯展示型页面，支持搜索筛选和分页浏览操作日志
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getLogList } from '@/api/log'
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
  username: '',        // 搜索关键词：操作人
  operation: '',       // 搜索关键词：操作内容
  startTime: '',       // 时间范围：开始时间
  endTime: ''          // 时间范围：结束时间
})

/** 日期范围选择器绑定值（由 el-date-picker 管理） */
const dateRange = ref(null)

/* ============ 请求参数详情弹窗 ============ */
/** 弹窗是否可见 */
const paramsDialogVisible = ref(false)
/** 当前查看的完整参数内容 */
const fullParams = ref('')

/* ==================== 数据加载 ==================== */

/**
 * 获取操作日志列表
 * 调用后端分页接口，更新表格数据和总条数
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getLogList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取操作日志失败:', error)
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
 * 清空所有搜索条件和日期范围，恢复默认分页参数后重新查询
 */
function handleReset() {
  queryParams.username = ''
  queryParams.operation = ''
  queryParams.startTime = ''
  queryParams.endTime = ''
  dateRange.value = null
  queryParams.pageNum = 1
  loadData()
}

/**
 * 日期范围变化处理
 * 将选择的日期范围同步到查询参数中
 * @param {Array|null} val - 日期范围数组 [开始日期, 结束日期] 或 null
 */
function handleDateChange(val) {
  if (val && val.length === 2) {
    queryParams.startTime = val[0]
    queryParams.endTime = val[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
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

/* ==================== 工具函数 ==================== */

/**
 * 文本截断
 * 当文本超过指定长度时截断并添加省略号
 * @param {string} text - 原始文本
 * @param {number} maxLen - 最大显示字符数
 * @returns {string} 截断后的文本
 */
function truncateText(text, maxLen) {
  if (!text) return ''
  return text.length > maxLen ? text.substring(0, maxLen) + '...' : text
}

/**
 * 显示完整的请求参数
 * 打开弹窗展示参数详情
 * @param {string} params - 完整的请求参数字符串
 */
function showFullParams(params) {
  /* 尝试格式化 JSON 字符串，便于阅读 */
  try {
    fullParams.value = JSON.stringify(JSON.parse(params), null, 2)
  } catch {
    fullParams.value = params
  }
  paramsDialogVisible.value = true
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.log-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.log-card {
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
.log-table {
  width: 100%;
}

/* ============ 分页器容器 ============ */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ============ 请求参数单元格布局 ============ */
.params-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 参数文本截断样式 */
.params-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

/* ============ 参数详情弹窗中的代码块样式 ============ */
.params-detail {
  background-color: #f5f7fa;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 400px;
  overflow-y: auto;
  color: #303133;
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
