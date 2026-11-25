<!--
  堤防工程管理页面 - 堤防工程文档管理系统
  功能：堤防工程项目的搜索、列表展示、新增、编辑、删除操作
  包含搜索栏（工程名称、所在流域、工程状态）、数据表格、分页和新增/编辑弹窗
-->
<template>
  <div class="project-container">
    <!-- ==================== 搜索栏区域 ==================== -->
    <el-card class="search-card" shadow="hover">
      <el-form :model="searchForm" inline class="search-form">
        <!-- 工程名称搜索输入框 -->
        <el-form-item label="工程名称">
          <el-input
            v-model="searchForm.projectName"
            placeholder="请输入工程名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <!-- 所在流域下拉选择 -->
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

        <!-- 工程状态下拉选择 -->
        <el-form-item label="工程状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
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
      <div class="table-toolbar" v-if="isAdmin">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增工程</el-button>
      </div>

      <!-- 工程数据表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <!-- 工程名称列 -->
        <el-table-column prop="projectName" label="工程名称" show-overflow-tooltip />
        <!-- 所在流域列 -->
        <el-table-column prop="riverBasin" label="所在流域" show-overflow-tooltip />
        <!-- 工程等级列 -->
        <el-table-column prop="projectGrade" label="工程等级" show-overflow-tooltip />
        <!-- 工程长度列 -->
        <el-table-column prop="projectLength" label="工程长度(km)" show-overflow-tooltip />
        <!-- 建设单位列 -->
        <el-table-column prop="buildUnit" label="建设单位" show-overflow-tooltip />
        <!-- 开工日期列：使用 formatDate 格式化 -->
        <el-table-column label="开工日期" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.startDate, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <!-- 竣工日期列：使用 formatDate 格式化 -->
        <el-table-column label="竣工日期" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.endDate, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <!-- 工程状态列：根据不同状态显示不同颜色的标签 -->
        <el-table-column label="工程状态" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="light">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" min-width="120">
          <template #default="{ row }">
            <el-button type="primary" text bg size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" text bg size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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

    <!-- ==================== 新增/编辑弹窗 ==================== -->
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
        class="project-form"
      >
        <!-- 工程名称 -->
        <el-form-item label="工程名称" prop="projectName">
          <el-input v-model="form.projectName" placeholder="请输入工程名称" />
        </el-form-item>

        <!-- 所在流域 -->
        <el-form-item label="所在流域" prop="riverBasin">
          <el-select v-model="form.riverBasin" placeholder="请选择流域" style="width: 100%">
            <el-option
              v-for="item in riverBasinOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <!-- 工程等级 -->
        <el-form-item label="工程等级" prop="projectGrade">
          <el-select v-model="form.projectGrade" placeholder="请选择工程等级" style="width: 100%">
            <el-option
              v-for="item in gradeOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>

        <!-- 工程长度 -->
        <el-form-item label="工程长度(km)" prop="projectLength">
          <el-input-number
            v-model="form.projectLength"
            :min="0"
            :precision="2"
            placeholder="请输入工程长度"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 建设单位 -->
        <el-form-item label="建设单位" prop="buildUnit">
          <el-input v-model="form.buildUnit" placeholder="请输入建设单位" />
        </el-form-item>

        <!-- 开工日期 -->
        <el-form-item label="开工日期" prop="startDate">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="请选择开工日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 竣工日期 -->
        <el-form-item label="竣工日期" prop="endDate">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            placeholder="请选择竣工日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 工程状态 -->
        <el-form-item label="工程状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择工程状态" style="width: 100%">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <!-- 工程描述 -->
        <el-form-item label="工程描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入工程描述信息"
          />
        </el-form-item>

      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 堤防工程管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 实现堤防工程的搜索、分页列表、新增、编辑、删除功能
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getProjectList, addProject, updateProject, deleteProject } from '@/api/project'
import { formatDate } from '@/utils/date'
import { useUserStore } from '@/store/index'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user.roleId === 1)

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

/* ============ 工程状态选项 ============ */
const statusOptions = [
  { label: '规划中', value: '规划中' },
  { label: '在建', value: '在建' },
  { label: '已竣工', value: '已竣工' },
  { label: '运维中', value: '运维中' }
]

/* ============ 工程等级选项 ============ */
const gradeOptions = ['一级', '二级', '三级']

/* ============ 搜索表单数据 ============ */
const searchForm = reactive({
  projectName: '',    // 工程名称关键词
  riverBasin: '',     // 所在流域
  status: ''          // 工程状态
})

/* ============ 表格数据与加载状态 ============ */
const tableData = ref([])       // 表格列表数据
const loading = ref(false)       // 表格加载状态

/* ============ 分页参数 ============ */
const pagination = reactive({
  pageNum: 1,       // 当前页码
  pageSize: 10,     // 每页显示条数
  total: 0          // 总记录数
})

/* ============ 弹窗相关状态 ============ */
const dialogVisible = ref(false)     // 弹窗是否显示
const dialogTitle = ref('新增工程')   // 弹窗标题
const formRef = ref(null)             // 表单引用
const submitLoading = ref(false)      // 提交按钮加载状态
const isEdit = ref(false)             // 标识当前操作是编辑还是新增

/* ============ 表单数据 ============ */
const form = reactive({
  id: null,
  projectName: '',      // 工程名称
  riverBasin: '',       // 所在流域
  projectGrade: '',     // 工程等级
  projectLength: null,  // 工程长度（km）
  buildUnit: '',        // 建设单位
  startDate: '',        // 开工日期
  endDate: '',          // 竣工日期
  status: '',           // 工程状态
  description: ''       // 工程描述
})

/* ============ 表单校验规则 ============ */
const formRules = reactive({
  projectName: [
    { required: true, message: '请输入工程名称', trigger: 'blur' }
  ]
})

/**
 * 根据工程状态返回对应的 el-tag 类型
 * 规划中 -> info（灰色）
 * 在建 -> primary（蓝色）
 * 已竣工 -> success（绿色）
 * 运维中 -> warning（青色系，配合自定义样式）
 * @param {string} status - 工程状态文本
 * @returns {string} el-tag 的 type 值
 */
function getStatusTagType(status) {
  const map = {
    '规划中': 'info',
    '在建': '',
    '已竣工': 'success',
    '运维中': 'warning'
  }
  return map[status] || 'info'
}

/**
 * 加载工程列表数据
 * 将搜索条件和分页参数传给后端接口
 */
async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      projectName: searchForm.projectName || undefined,
      riverBasin: searchForm.riverBasin || undefined,
      status: searchForm.status || undefined
    }
    const res = await getProjectList(params)
    /* 后端返回数据格式：{ data: { records: [], total: 0 } } 或 { data: { list: [], total: 0 } } */
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('获取工程列表失败:', error)
  } finally {
    loading.value = false
  }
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
 * 清空搜索条件并重新加载数据
 */
function handleReset() {
  searchForm.projectName = ''
  searchForm.riverBasin = ''
  searchForm.status = ''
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
  form.projectName = ''
  form.riverBasin = ''
  form.projectGrade = ''
  form.projectLength = null
  form.buildUnit = ''
  form.startDate = ''
  form.endDate = ''
  form.status = ''
  form.description = ''
}

/**
 * 新增工程按钮点击事件
 * 打开空白表单弹窗
 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增工程'
  dialogVisible.value = true
}

/**
 * 编辑工程按钮点击事件
 * 将选中行数据填充到表单中
 * @param {Object} row - 当前行数据
 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑工程'
  /* 将行数据赋值到表单 */
  Object.keys(form).forEach(key => {
    if (row[key] !== undefined) {
      form[key] = row[key]
    }
  })
  dialogVisible.value = true
}

/**
 * 删除工程按钮点击事件
 * 弹出确认对话框，确认后调用删除接口
 * @param {Object} row - 当前行数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除工程「${row.projectName}」吗？删除后将无法恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteProject(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除工程失败:', error)
    }
  }).catch(() => {
    /* 用户取消删除，无需处理 */
  })
}

/**
 * 弹窗关闭时清除表单校验状态
 */
function handleDialogClose() {
  formRef.value?.resetFields()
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
        /* 编辑模式：调用更新接口 */
        await updateProject(data)
        ElMessage.success('更新成功')
      } else {
        /* 新增模式：调用新增接口 */
        await addProject(data)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交工程数据失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

/* ============ 页面挂载时加载初始数据 ============ */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.project-container {
  padding: 16px;
  background-color: #f0f2f5;
  min-height: 100%;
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

/* ============ 工具栏：新增按钮区域 ============ */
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

/* ============ 表单弹窗内部间距 ============ */
.project-form {
  padding: 0 20px;
}

/* ============ 在建状态标签使用主色蓝色 ============ */
:deep(.el-tag--primary) {
  --el-tag-bg-color: rgba(27, 58, 92, 0.1);
  --el-tag-border-color: rgba(27, 58, 92, 0.2);
  --el-tag-text-color: #1B3A5C;
}

/* ============ 运维中状态标签使用青色 ============ */
:deep(.el-tag--warning) {
  --el-tag-bg-color: rgba(42, 157, 143, 0.1);
  --el-tag-border-color: rgba(42, 157, 143, 0.2);
  --el-tag-text-color: #2A9D8F;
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
</style>
