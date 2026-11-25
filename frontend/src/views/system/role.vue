<!--
  角色管理页面 - 堤防工程文档管理系统
  功能说明：
    1. 展示系统角色列表，支持按角色名称搜索
    2. 支持新增、编辑、删除角色操作
    3. 支持为角色分配菜单权限（树形勾选）
    4. 分配菜单时过滤掉"菜单管理"（id=13）节点
    5. 提交时同时包含选中节点和半选节点的 ID
-->
<template>
  <div class="role-container">
    <el-card shadow="never" class="role-card">

      <!-- ==================== 搜索区域 ==================== -->
      <div class="search-bar">
        <!-- 角色名称搜索框 -->
        <el-input
          v-model="queryParams.roleName"
          placeholder="请输入角色名称"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 搜索按钮 -->
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <!-- 重置按钮 -->
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <!-- ==================== 操作按钮栏 ==================== -->
      <div class="action-bar">
        <!-- 新增角色按钮 -->
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增角色</el-button>
      </div>

      <!-- ==================== 数据表格 ==================== -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        class="role-table"
      >
        <!-- 角色名称列 -->
        <el-table-column prop="roleName" label="角色名称" min-width="120" show-overflow-tooltip />
        <!-- 角色标识列 -->
        <el-table-column prop="roleKey" label="角色标识" min-width="120" show-overflow-tooltip />
        <!-- 描述列 -->
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列（使用 formatDate 格式化） -->
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <!-- 编辑按钮 -->
            <el-button type="primary" text bg size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 删除按钮 -->
            <el-button type="danger" text bg size="small" @click="handleDelete(row)">删除</el-button>
            <!-- 分配菜单按钮 -->
            <el-button type="primary" text bg size="small" @click="handleAssignMenu(row)">分配菜单</el-button>
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无角色数据" />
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

    <!-- ==================== 新增/编辑角色弹窗 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="90px"
      >
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" maxlength="30" />
        </el-form-item>
        <!-- 角色标识 -->
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识（如 admin）" maxlength="50" />
        </el-form-item>
        <!-- 角色描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
            maxlength="200"
          />
        </el-form-item>
        <!-- 角色状态（单选按钮） -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- ==================== 分配菜单弹窗 ==================== -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单权限"
      width="480px"
      :close-on-click-modal="false"
      @closed="resetMenuDialog"
    >
      <!-- 菜单权限树形控件 -->
      <el-tree
        ref="menuTreeRef"
        :data="filteredMenuTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :props="{ children: 'children', label: 'menuName' }"
        default-expand-all
        class="menu-tree"
      />

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="menuSubmitLoading" @click="handleMenuSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 包含角色 CRUD 及菜单权限分配功能
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getMenuIds } from '@/api/role'
import { getMenuTree } from '@/api/menu'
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
  pageNum: 1,        // 当前页码
  pageSize: 10,      // 每页条数
  roleName: ''       // 搜索关键词：角色名称
})

/* ============ 新增/编辑弹窗相关 ============ */
/** 弹窗是否可见 */
const dialogVisible = ref(false)
/** 是否为编辑模式 */
const isEdit = ref(false)
/** 提交中状态 */
const submitLoading = ref(false)
/** 表单引用 */
const formRef = ref(null)

/** 角色表单数据 */
const form = reactive({
  id: null,            // 角色ID（编辑时使用）
  roleName: '',        // 角色名称
  roleKey: '',         // 角色标识
  description: '',     // 角色描述
  status: 1            // 状态：1=启用，0=禁用
})

/** 表单校验规则 */
const formRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ],
  roleKey: [
    { required: true, message: '请输入角色标识', trigger: 'blur' }
  ]
}

/* ============ 分配菜单弹窗相关 ============ */
/** 分配菜单弹窗是否可见 */
const menuDialogVisible = ref(false)
/** 菜单提交中状态 */
const menuSubmitLoading = ref(false)
/** 菜单树引用 */
const menuTreeRef = ref(null)
/** 完整的菜单树数据 */
const menuTreeData = ref([])
/** 当前角色已选中的菜单ID列表 */
const checkedMenuIds = ref([])
/** 当前正在分配菜单的角色ID */
const currentRoleId = ref(null)

/**
 * 过滤后的菜单树（移除"菜单管理"节点，id=13）
 * 递归过滤树形数据，排除指定节点及其子节点
 */
const filteredMenuTree = computed(() => {
  return filterMenuTree(menuTreeData.value, 13)
})

/**
 * 递归过滤树形数据
 * 排除指定 ID 的节点
 * @param {Array} tree - 树形数据
 * @param {number} excludeId - 需要排除的节点 ID
 * @returns {Array} 过滤后的树形数据
 */
function filterMenuTree(tree, excludeId) {
  if (!tree || !tree.length) return []
  return tree
    .filter(node => node.id !== excludeId)
    .map(node => ({
      ...node,
      children: node.children ? filterMenuTree(node.children, excludeId) : []
    }))
}

/* ==================== 数据加载 ==================== */

/**
 * 获取角色列表
 * 调用后端分页接口，更新表格数据和总条数
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
  } finally {
    loading.value = false
  }
}

/* ==================== 搜索与重置 ==================== */

/**
 * 搜索按钮点击处理
 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/**
 * 重置按钮点击处理
 */
function handleReset() {
  queryParams.roleName = ''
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

/* ==================== 新增/编辑操作 ==================== */

/**
 * 点击新增按钮
 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/**
 * 点击编辑按钮
 * @param {Object} row - 当前行的角色数据
 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description || '',
    status: row.status
  })
  dialogVisible.value = true
}

/**
 * 提交表单（新增或编辑）
 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      /* 编辑模式：调用更新接口 */
      const res = await updateRole({
        id: form.id,
        roleName: form.roleName,
        roleKey: form.roleKey,
        description: form.description,
        status: form.status
      })
      if (res.code === 200) {
        ElMessage.success('角色更新成功')
        dialogVisible.value = false
        loadData()
      }
    } else {
      /* 新增模式：调用新增接口 */
      const res = await addRole({
        roleName: form.roleName,
        roleKey: form.roleKey,
        description: form.description,
        status: form.status
      })
      if (res.code === 200) {
        ElMessage.success('角色新增成功')
        dialogVisible.value = false
        loadData()
      }
    }
  } catch (error) {
    console.error('提交角色信息失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 重置表单
 * 弹窗关闭时调用
 */
function resetForm() {
  Object.assign(form, {
    id: null,
    roleName: '',
    roleKey: '',
    description: '',
    status: 1
  })
  formRef.value?.resetFields()
}

/* ==================== 删除操作 ==================== */

/**
 * 删除角色
 * 弹出确认框，确认后调用删除接口
 * @param {Object} row - 当前行的角色数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除角色「${row.roleName}」吗？删除后不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await deleteRole(row.id)
      if (res.code === 200) {
        ElMessage.success('角色删除成功')
        loadData()
      }
    } catch (error) {
      console.error('删除角色失败:', error)
    }
  }).catch(() => {
    /* 用户取消删除操作 */
  })
}

/* ==================== 分配菜单操作 ==================== */

/**
 * 点击分配菜单按钮
 * 1. 加载菜单树数据
 * 2. 加载该角色已拥有的菜单ID
 * 3. 打开分配菜单弹窗
 * @param {Object} row - 当前行的角色数据
 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  try {
    /* 并行请求菜单树和角色已有菜单ID */
    const [treeRes, idsRes] = await Promise.all([
      getMenuTree(),
      getMenuIds(row.id)
    ])

    if (treeRes.code === 200) {
      menuTreeData.value = treeRes.data || []
    }

    if (idsRes.code === 200) {
      /**
       * 设置默认选中的菜单ID
       * 注意：el-tree 的 default-checked-keys 只应包含叶子节点的 ID
       * 如果包含父节点 ID，会导致其所有子节点也被勾选
       * 因此需要过滤出叶子节点
       */
      const allIds = idsRes.data || []
      checkedMenuIds.value = filterLeafIds(filteredMenuTree.value, allIds)
    }

    menuDialogVisible.value = true
  } catch (error) {
    console.error('加载菜单数据失败:', error)
  }
}

/**
 * 从给定 ID 列表中过滤出叶子节点的 ID
 * 避免 el-tree 因父节点被选中而自动勾选所有子节点
 * @param {Array} tree - 树形数据
 * @param {Array} ids - 后端返回的菜单 ID 列表
 * @returns {Array} 仅包含叶子节点的 ID 列表
 */
function filterLeafIds(tree, ids) {
  const leafIds = []
  function traverse(nodes) {
    if (!nodes || !nodes.length) return
    for (const node of nodes) {
      if (!node.children || node.children.length === 0) {
        /* 当前节点是叶子节点，且在后端返回的 ID 列表中 */
        if (ids.includes(node.id)) {
          leafIds.push(node.id)
        }
      } else {
        /* 非叶子节点，继续递归遍历子节点 */
        traverse(node.children)
      }
    }
  }
  traverse(tree)
  return leafIds
}

/**
 * 提交菜单分配
 * 获取所有选中节点（全选 + 半选）的 ID，调用分配接口
 */
async function handleMenuSubmit() {
  try {
    menuSubmitLoading.value = true
    /* 获取完全选中的节点 ID */
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    /* 获取半选中的节点 ID（父节点部分子节点被选中的情况） */
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    /* 合并为完整的菜单 ID 列表 */
    const menuIds = [...checkedKeys, ...halfCheckedKeys]

    const res = await assignMenus({
      roleId: currentRoleId.value,
      menuIds
    })
    if (res.code === 200) {
      ElMessage.success('菜单权限分配成功')
      menuDialogVisible.value = false
    }
  } catch (error) {
    console.error('分配菜单失败:', error)
  } finally {
    menuSubmitLoading.value = false
  }
}

/**
 * 重置分配菜单弹窗状态
 */
function resetMenuDialog() {
  checkedMenuIds.value = []
  currentRoleId.value = null
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.role-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.role-card {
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

/* ============ 操作按钮栏 ============ */
.action-bar {
  margin-bottom: 16px;
}

/* ============ 表格样式 ============ */
.role-table {
  width: 100%;
}

/* ============ 分页器容器 ============ */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ============ 菜单权限树样式 ============ */
.menu-tree {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 10px;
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

/* 树形控件选中节点的复选框颜色 */
:deep(.el-tree) {
  .el-checkbox__input.is-checked .el-checkbox__inner {
    background-color: #2A9D8F;
    border-color: #2A9D8F;
  }

  .el-checkbox__input.is-indeterminate .el-checkbox__inner {
    background-color: #2A9D8F;
    border-color: #2A9D8F;
  }
}
</style>
