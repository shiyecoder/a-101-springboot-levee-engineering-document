<!--
  菜单管理页面 - 堤防工程文档管理系统
  功能说明：
    1. 以树形表格展示系统菜单结构（目录/菜单/按钮三级）
    2. 支持新增顶级菜单、新增子菜单、编辑、删除操作
    3. 菜单类型：M=目录、C=菜单、F=按钮
    4. 组件路径仅在菜单类型为"菜单(C)"时显示
    5. 无需分页，树形结构一次性加载
-->
<template>
  <div class="menu-container">
    <el-card shadow="never" class="menu-card">

      <!-- ==================== 操作按钮栏 ==================== -->
      <div class="action-bar">
        <!-- 新增菜单按钮 -->
        <el-button type="primary" :icon="Plus" @click="handleAdd(0)">新增菜单</el-button>
      </div>

      <!-- ==================== 树形表格 ==================== -->
      <el-table
        v-loading="loading"
        :data="menuTree"
        row-key="id"
        border
        default-expand-all
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        class="menu-table"
      >
        <!-- 菜单名称列 -->
        <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip />
        <!-- 图标列：显示实际图标 -->
        <el-table-column label="图标" min-width="80">
          <template #default="{ row }">
            <el-icon v-if="row.icon" :size="18">
              <component :is="row.icon" />
            </el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <!-- 路由地址列 -->
        <el-table-column prop="path" label="路由地址" min-width="150" show-overflow-tooltip />
        <!-- 组件路径列 -->
        <el-table-column prop="component" label="组件路径" min-width="180" show-overflow-tooltip />
        <!-- 菜单类型列 -->
        <el-table-column label="菜单类型" min-width="100">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'" type="primary">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="success">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 'F'" type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <!-- 排序号列 -->
        <el-table-column prop="orderNum" label="排序号" min-width="80" />
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">显示</el-tag>
            <el-tag v-else type="danger">隐藏</el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <!-- 编辑按钮 -->
            <el-button type="primary" text bg size="small" @click="handleEdit(row)">编辑</el-button>
            <!-- 新增子菜单按钮（仅目录和菜单类型可新增子级） -->
            <el-button
              v-if="row.menuType !== 'F'"
              type="primary"
              link
              @click="handleAdd(row.id)"
            >
              新增子菜单
            </el-button>
            <!-- 删除按钮 -->
            <el-button type="danger" text bg size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无菜单数据" />
        </template>
      </el-table>
    </el-card>

    <!-- ==================== 新增/编辑菜单弹窗 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="90px"
      >
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" maxlength="30" />
        </el-form-item>
        <!-- 上级菜单选择（0=顶级菜单） -->
        <el-form-item label="上级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择上级菜单" style="width: 100%">
            <el-option label="顶级菜单" :value="0" />
            <el-option
              v-for="menu in flatMenuList"
              :key="menu.id"
              :label="menu.menuName"
              :value="menu.id"
            />
          </el-select>
        </el-form-item>
        <!-- 菜单类型（单选按钮） -->
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 排序号 -->
        <el-form-item label="排序号" prop="orderNum">
          <el-input-number v-model="form.orderNum" :min="0" :max="999" controls-position="right" />
        </el-form-item>
        <!-- 路由地址 -->
        <el-form-item label="路由地址" prop="path">
          <el-input v-model="form.path" placeholder="请输入路由地址" maxlength="100" />
        </el-form-item>
        <!-- 组件路径：仅菜单类型为 C（菜单）时显示 -->
        <el-form-item v-if="form.menuType === 'C'" label="组件路径" prop="component">
          <el-input v-model="form.component" placeholder="请输入组件路径（如 system/user）" maxlength="200" />
        </el-form-item>
        <!-- 图标 -->
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="请输入图标名称" maxlength="50" />
        </el-form-item>
        <!-- 菜单状态（单选按钮） -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 菜单管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 包含树形菜单展示、新增、编辑、删除等功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMenuTree, getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'

/* ============ 树形表格数据与加载状态 ============ */
/** 树形菜单数据 */
const menuTree = ref([])
/** 扁平化菜单列表（用于上级菜单下拉选择） */
const flatMenuList = ref([])
/** 表格加载状态 */
const loading = ref(false)

/* ============ 弹窗相关 ============ */
/** 弹窗是否可见 */
const dialogVisible = ref(false)
/** 是否为编辑模式 */
const isEdit = ref(false)
/** 提交中状态 */
const submitLoading = ref(false)
/** 表单引用 */
const formRef = ref(null)

/** 菜单表单数据 */
const form = reactive({
  id: null,            // 菜单ID（编辑时使用）
  menuName: '',        // 菜单名称
  parentId: 0,         // 上级菜单ID，0=顶级菜单
  menuType: 'M',       // 菜单类型：M=目录，C=菜单，F=按钮
  orderNum: 0,         // 排序号
  path: '',            // 路由地址
  component: '',       // 组件路径（仅菜单类型为 C 时使用）
  icon: '',            // 图标
  status: 1            // 状态：1=显示，0=隐藏
})

/** 表单校验规则 */
const formRules = {
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' }
  ]
}

/* ==================== 数据加载 ==================== */

/**
 * 加载菜单树形数据
 * 同时获取树形数据（用于表格展示）和扁平列表（用于下拉选择）
 */
function filterHiddenMenu(menus) {
  return menus.filter(m => m.id !== 13).map(m => ({
    ...m,
    children: m.children ? filterHiddenMenu(m.children) : []
  }))
}

async function loadData() {
  loading.value = true
  try {
    /* 并行请求树形数据和扁平列表 */
    const [treeRes, listRes] = await Promise.all([
      getMenuTree(),
      getMenuList()
    ])

    if (treeRes.code === 200) {
      menuTree.value = filterHiddenMenu(treeRes.data || [])
    }

    if (listRes.code === 200) {
      flatMenuList.value = (listRes.data || []).filter(m => m.id !== 13)
    }
  } catch (error) {
    console.error('获取菜单数据失败:', error)
  } finally {
    loading.value = false
  }
}

/* ==================== 新增/编辑操作 ==================== */

/**
 * 新增菜单
 * @param {number} parentId - 上级菜单ID，0=顶级菜单
 */
function handleAdd(parentId) {
  isEdit.value = false
  form.parentId = parentId
  dialogVisible.value = true
}

/**
 * 编辑菜单
 * @param {Object} row - 当前行的菜单数据
 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId,
    menuType: row.menuType,
    orderNum: row.orderNum,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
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

    /* 构建提交数据 */
    const submitData = {
      menuName: form.menuName,
      parentId: form.parentId,
      menuType: form.menuType,
      orderNum: form.orderNum,
      path: form.path,
      component: form.menuType === 'C' ? form.component : '',
      icon: form.icon,
      status: form.status
    }

    if (isEdit.value) {
      /* 编辑模式：调用更新接口 */
      submitData.id = form.id
      const res = await updateMenu(submitData)
      if (res.code === 200) {
        ElMessage.success('菜单更新成功')
        dialogVisible.value = false
        loadData()
      }
    } else {
      /* 新增模式：调用新增接口 */
      const res = await addMenu(submitData)
      if (res.code === 200) {
        ElMessage.success('菜单新增成功')
        dialogVisible.value = false
        loadData()
      }
    }
  } catch (error) {
    console.error('提交菜单信息失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 重置表单
 * 弹窗关闭时调用，清空所有字段
 */
function resetForm() {
  Object.assign(form, {
    id: null,
    menuName: '',
    parentId: 0,
    menuType: 'M',
    orderNum: 0,
    path: '',
    component: '',
    icon: '',
    status: 1
  })
  formRef.value?.resetFields()
}

/* ==================== 删除操作 ==================== */

/**
 * 删除菜单
 * 弹出确认框，确认后调用删除接口
 * @param {Object} row - 当前行的菜单数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除菜单「${row.menuName}」吗？如果该菜单下有子菜单，将无法删除。`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await deleteMenu(row.id)
      if (res.code === 200) {
        ElMessage.success('菜单删除成功')
        loadData()
      }
    } catch (error) {
      console.error('删除菜单失败:', error)
    }
  }).catch(() => {
    /* 用户取消删除操作 */
  })
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.menu-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.menu-card {
  border-radius: 8px;
}

/* ============ 操作按钮栏 ============ */
.action-bar {
  margin-bottom: 16px;
}

/* ============ 表格样式 ============ */
.menu-table {
  width: 100%;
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

/* 菜单类型标签使用自定义颜色 */
:deep(.el-tag--primary) {
  background-color: rgba(27, 58, 92, 0.1);
  color: #1B3A5C;
  border-color: rgba(27, 58, 92, 0.2);
}
</style>
