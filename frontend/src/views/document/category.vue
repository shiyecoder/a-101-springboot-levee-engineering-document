<!--
  文档分类管理页面 - 堤防工程文档管理系统
  功能：文档分类的树形展示、新增分类、新增子分类、编辑、删除操作
  使用 el-table 的树形结构展示分类层级关系
-->
<template>
  <div class="category-container">
    <!-- ==================== 工具栏与树形表格 ==================== -->
    <el-card class="table-card" shadow="hover">
      <div class="table-toolbar" v-if="isAdmin">
        <el-button type="primary" :icon="Plus" @click="handleAdd(0)">新增分类</el-button>
      </div>

      <!-- 分类树形表格 -->
      <el-table
        :data="treeData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        border
        default-expand-all
        style="width: 100%"
      >
        <!-- 分类名称列 -->
        <el-table-column prop="categoryName" label="分类名称" show-overflow-tooltip />
        <!-- 排序号列 -->
        <el-table-column prop="orderNum" label="排序号" show-overflow-tooltip />
        <!-- 描述列 -->
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <!-- 创建时间列：使用 formatDate 格式化 -->
        <el-table-column label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.createTime, 'YYYY-MM-DD HH:mm:ss') }}
          </template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" text bg size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" text bg size="small" :icon="Plus" @click="handleAdd(row.id)">新增子分类</el-button>
            <el-button type="danger" text bg size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- ==================== 新增/编辑弹窗 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      destroy-on-close
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
        class="category-form"
      >
        <!-- 分类名称 -->
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>

        <!-- 上级分类：从扁平列表中选择，0 表示顶级分类 -->
        <el-form-item label="上级分类" prop="parentId">
          <el-select
            v-model="form.parentId"
            placeholder="请选择上级分类"
            clearable
            style="width: 100%"
          >
            <!-- 顶级分类选项：parentId 为 0 表示没有上级 -->
            <el-option :label="'顶级分类'" :value="0" />
            <el-option
              v-for="item in flatCategoryList"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 排序号 -->
        <el-form-item label="排序号" prop="orderNum">
          <el-input-number
            v-model="form.orderNum"
            :min="0"
            :max="9999"
            placeholder="请输入排序号"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 分类描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述信息"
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
 * 文档分类管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 实现文档分类的树形展示、新增（含子分类）、编辑、删除功能
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getCategoryTree, getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/category'
import { formatDate } from '@/utils/date'
import { useUserStore } from '@/store/index'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user.roleId === 1)

/* ============ 树形表格数据与加载状态 ============ */
const treeData = ref([])         // 树形结构数据
const flatCategoryList = ref([]) // 扁平列表数据（用于上级分类下拉选择）
const loading = ref(false)        // 表格加载状态

/* ============ 弹窗相关状态 ============ */
const dialogVisible = ref(false)      // 弹窗是否显示
const dialogTitle = ref('新增分类')    // 弹窗标题
const formRef = ref(null)              // 表单引用
const submitLoading = ref(false)       // 提交按钮加载状态
const isEdit = ref(false)              // 标识当前操作是编辑还是新增

/* ============ 表单数据 ============ */
const form = reactive({
  id: null,
  categoryName: '',   // 分类名称
  parentId: 0,        // 上级分类ID（0 表示顶级分类）
  orderNum: 0,        // 排序号
  description: ''     // 分类描述
})

/* ============ 表单校验规则 ============ */
const formRules = reactive({
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
})

/**
 * 加载分类树形数据
 * 用于表格展示
 */
async function loadTreeData() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    treeData.value = res.data || []
  } catch (error) {
    console.error('获取分类树数据失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 加载扁平分类列表
 * 用于上级分类下拉选择框
 */
async function loadFlatList() {
  try {
    const res = await getCategoryList()
    flatCategoryList.value = res.data || []
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

/**
 * 重置表单数据到初始状态
 */
function resetForm() {
  form.id = null
  form.categoryName = ''
  form.parentId = 0
  form.orderNum = 0
  form.description = ''
}

/**
 * 新增分类按钮点击事件
 * 可新增顶级分类（parentId=0）或子分类（parentId=父级ID）
 * @param {number} parentId - 上级分类ID，0 表示顶级分类
 */
function handleAdd(parentId) {
  resetForm()
  isEdit.value = false
  form.parentId = parentId
  dialogTitle.value = parentId === 0 ? '新增分类' : '新增子分类'
  dialogVisible.value = true
}

/**
 * 编辑分类按钮点击事件
 * 将选中行数据填充到表单中
 * @param {Object} row - 当前行数据
 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑分类'
  form.id = row.id
  form.categoryName = row.categoryName
  form.parentId = row.parentId || 0
  form.orderNum = row.orderNum || 0
  form.description = row.description || ''
  dialogVisible.value = true
}

/**
 * 删除分类按钮点击事件
 * 弹出确认对话框，提醒用户含有子分类或关联文档的分类可能无法删除
 * @param {Object} row - 当前行数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除分类「${row.categoryName}」吗？若该分类下存在子分类或已关联文档，将无法删除。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteCategory(row.id)
      ElMessage.success('删除成功')
      /* 删除后同时刷新树形数据和扁平列表 */
      loadTreeData()
      loadFlatList()
    } catch (error) {
      console.error('删除分类失败:', error)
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
        await updateCategory(data)
        ElMessage.success('更新成功')
      } else {
        await addCategory(data)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      /* 提交后同时刷新树形数据和扁平列表 */
      loadTreeData()
      loadFlatList()
    } catch (error) {
      console.error('提交分类数据失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

/* ============ 页面挂载时加载初始数据 ============ */
onMounted(() => {
  loadTreeData()
  loadFlatList()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.category-container {
  padding: 16px;
  background-color: #f0f2f5;
  min-height: 100%;
}

/* ============ 表格卡片 ============ */
.table-card {
  border-radius: 8px;
}

/* ============ 工具栏：新增分类按钮区域 ============ */
.table-toolbar {
  margin-bottom: 16px;
  display: flex;
  justify-content: flex-start;
}

/* ============ 表单弹窗内部间距 ============ */
.category-form {
  padding: 0 20px;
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

/* ============ 成功按钮（新增子分类）使用青色调 ============ */
:deep(.el-button--success) {
  --el-button-bg-color: #2A9D8F;
  --el-button-border-color: #2A9D8F;
  --el-button-hover-bg-color: #35b8a8;
  --el-button-hover-border-color: #35b8a8;
  --el-button-active-bg-color: #228276;
  --el-button-active-border-color: #228276;
}
</style>
