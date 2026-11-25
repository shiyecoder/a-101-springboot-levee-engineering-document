<!--
  用户管理页面 - 堤防工程文档管理系统
  功能说明：
    1. 展示系统用户列表，支持按用户名、真实姓名、角色进行搜索
    2. 支持新增、编辑、删除用户操作
    3. 支持重置用户密码
    4. 新增时可设置头像（el-upload 图片上传）
    5. 用户状态以标签形式展示（启用/禁用）
-->
<template>
  <div class="user-container">
    <el-card shadow="never" class="user-card">

      <!-- ==================== 搜索区域 ==================== -->
      <div class="search-bar">
        <!-- 用户名搜索框 -->
        <el-input
          v-model="queryParams.username"
          placeholder="请输入用户名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 真实姓名搜索框 -->
        <el-input
          v-model="queryParams.realName"
          placeholder="请输入真实姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 角色筛选下拉框（从后端获取角色列表） -->
        <el-select
          v-model="queryParams.roleId"
          placeholder="请选择角色"
          clearable
          style="width: 200px"
        >
          <el-option
            v-for="role in roleOptions"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          />
        </el-select>
        <!-- 搜索按钮 -->
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        <!-- 重置按钮 -->
        <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      </div>

      <!-- ==================== 操作按钮栏 ==================== -->
      <div class="action-bar">
        <!-- 新增用户按钮 -->
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
      </div>

      <!-- ==================== 数据表格 ==================== -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        class="user-table"
      >
        <!-- 用户名列 -->
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <!-- 真实姓名列 -->
        <el-table-column prop="realName" label="真实姓名" min-width="120" show-overflow-tooltip />
        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <!-- 邮箱列 -->
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <!-- 角色列 -->
        <el-table-column prop="roleName" label="角色" min-width="120" />
        <!-- 状态列，使用标签颜色区分启用/禁用 -->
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
            <!-- 重置密码按钮 -->
            <el-button type="warning" text bg size="small" @click="handleResetPassword(row)">重置密码</el-button>
          </template>
        </el-table-column>
        <!-- 空数据提示 -->
        <template #empty>
          <el-empty description="暂无用户数据" />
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

    <!-- ==================== 新增/编辑用户弹窗 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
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
        <!-- 用户名：新增时可编辑，编辑时禁用 -->
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :disabled="isEdit"
            maxlength="30"
          />
        </el-form-item>
        <!-- 密码：仅新增时显示 -->
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
            maxlength="30"
          />
        </el-form-item>
        <!-- 真实姓名 -->
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" maxlength="20" />
        </el-form-item>
        <!-- 手机号码 -->
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号码" maxlength="11" />
        </el-form-item>
        <!-- 邮箱地址 -->
        <el-form-item label="邮箱地址" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱地址" maxlength="50" />
        </el-form-item>
        <!-- 角色选择下拉框 -->
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleOptions"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <!-- 用户状态（单选按钮） -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 头像上传组件 -->
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="/api/file/uploadAvatar"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
            :on-success="handleAvatarSuccess"
            accept="image/jpeg,image/png,image/gif"
          >
            <!-- 已上传的头像预览 -->
            <img v-if="form.avatar" :src="form.avatar" class="avatar-preview" />
            <!-- 未上传时显示加号图标 -->
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 JPG、PNG、GIF，不超过 2MB</div>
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
 * 用户管理页面脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 包含用户列表查询、新增、编辑、删除、重置密码等完整 CRUD 功能
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getUserList, addUser, updateUser, deleteUser, resetPassword } from '@/api/user'
import { getAllRoles } from '@/api/role'
import { useUserStore } from '@/store'
import { formatDate } from '@/utils/date'

/* ============ Pinia 用户状态仓库 ============ */
const userStore = useUserStore()

/* ============ 上传请求头（携带认证令牌） ============ */
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

/* ============ 表格数据与加载状态 ============ */
/** 表格数据列表 */
const tableData = ref([])
/** 数据总条数（用于分页） */
const total = ref(0)
/** 表格加载状态 */
const loading = ref(false)

/* ============ 角色选项列表（用于下拉选择） ============ */
const roleOptions = ref([])

/* ============ 查询参数 ============ */
/** 搜索与分页参数 */
const queryParams = reactive({
  pageNum: 1,        // 当前页码
  pageSize: 10,      // 每页条数
  username: '',      // 搜索关键词：用户名
  realName: '',      // 搜索关键词：真实姓名
  roleId: ''         // 筛选条件：角色ID
})

/* ============ 弹窗相关 ============ */
/** 弹窗是否可见 */
const dialogVisible = ref(false)
/** 是否为编辑模式（false=新增，true=编辑） */
const isEdit = ref(false)
/** 提交中状态 */
const submitLoading = ref(false)
/** 表单引用（用于表单校验） */
const formRef = ref(null)

/** 表单数据 */
const form = reactive({
  id: null,          // 用户ID（编辑时使用）
  username: '',      // 用户名
  password: '',      // 密码（仅新增时需要）
  realName: '',      // 真实姓名
  phone: '',         // 手机号码
  email: '',         // 邮箱地址
  roleId: '',        // 角色ID
  status: 1,         // 状态：1=启用，0=禁用
  avatar: ''         // 头像路径
})

/**
 * 表单校验规则
 * 用户名、真实姓名必填，新增时密码必填
 */
const formRules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: isEdit.value ? [] : [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}))

/* ==================== 数据加载 ==================== */

/**
 * 获取用户列表
 * 调用后端分页接口，更新表格数据和总条数
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 加载角色选项列表
 * 用于搜索栏和表单中的角色下拉选择框
 */
async function loadRoles() {
  try {
    const res = await getAllRoles()
    if (res.code === 200) {
      roleOptions.value = res.data || []
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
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
  queryParams.username = ''
  queryParams.realName = ''
  queryParams.roleId = ''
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
 * 设置为新增模式并打开弹窗
 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/**
 * 点击编辑按钮
 * 将当前行数据填入表单，设置为编辑模式并打开弹窗
 * @param {Object} row - 当前行的用户数据
 */
function handleEdit(row) {
  isEdit.value = true
  /* 将行数据赋值到表单 */
  Object.assign(form, {
    id: row.id,
    username: row.username,
    password: '',
    realName: row.realName,
    phone: row.phone || '',
    email: row.email || '',
    roleId: row.roleId,
    status: row.status,
    avatar: row.avatar || ''
  })
  dialogVisible.value = true
}

/**
 * 提交表单（新增或编辑）
 * 先校验表单，通过后根据模式调用对应接口
 */
async function handleSubmit() {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      /* 编辑模式：调用更新接口 */
      const res = await updateUser({
        id: form.id,
        realName: form.realName,
        phone: form.phone,
        email: form.email,
        roleId: form.roleId,
        status: form.status,
        avatar: form.avatar
      })
      if (res.code === 200) {
        ElMessage.success('用户信息更新成功')
        dialogVisible.value = false
        loadData()
      }
    } else {
      /* 新增模式：调用新增接口 */
      const res = await addUser({
        username: form.username,
        password: form.password,
        realName: form.realName,
        phone: form.phone,
        email: form.email,
        roleId: form.roleId,
        status: form.status,
        avatar: form.avatar
      })
      if (res.code === 200) {
        ElMessage.success('用户新增成功')
        dialogVisible.value = false
        loadData()
      }
    }
  } catch (error) {
    console.error('提交用户信息失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 重置表单
 * 弹窗关闭时调用，清空所有字段并移除校验状态
 */
function resetForm() {
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    roleId: '',
    status: 1,
    avatar: ''
  })
  formRef.value?.resetFields()
}

/* ==================== 删除操作 ==================== */

/**
 * 删除用户
 * 弹出确认框，确认后调用删除接口
 * @param {Object} row - 当前行的用户数据
 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除用户「${row.username}」吗？删除后不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await deleteUser(row.id)
      if (res.code === 200) {
        ElMessage.success('用户删除成功')
        loadData()
      }
    } catch (error) {
      console.error('删除用户失败:', error)
    }
  }).catch(() => {
    /* 用户取消删除操作 */
  })
}

/* ==================== 重置密码操作 ==================== */

/**
 * 重置用户密码
 * 弹出确认框，确认后调用重置密码接口
 * @param {Object} row - 当前行的用户数据
 */
function handleResetPassword(row) {
  ElMessageBox.confirm(
    `确定要重置用户「${row.username}」的密码吗？密码将被重置为默认密码。`,
    '重置密码确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await resetPassword(row.id)
      if (res.code === 200) {
        ElMessage.success('密码重置成功')
      }
    } catch (error) {
      console.error('重置密码失败:', error)
    }
  }).catch(() => {
    /* 用户取消重置操作 */
  })
}

/* ==================== 头像上传 ==================== */

/**
 * 头像上传前校验
 * 限制文件类型（JPG/PNG/GIF）和大小（不超过 2MB）
 * @param {File} file - 用户选择的文件
 * @returns {boolean} 是否允许上传
 */
function beforeAvatarUpload(file) {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif']
  const isValidType = allowedTypes.includes(file.type)
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isValidType) {
    ElMessage.error('头像仅支持 JPG、PNG、GIF 格式')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB')
    return false
  }
  return true
}

/**
 * 头像上传成功回调
 * 将后端返回的头像路径写入表单
 * @param {Object} response - 后端返回的上传结果
 */
function handleAvatarSuccess(response) {
  if (response.code === 200) {
    form.avatar = response.data
  } else {
    ElMessage.error(response.message || response.msg || '头像上传失败')
  }
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.user-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.user-card {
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
.user-table {
  width: 100%;
}

/* ============ 分页器容器 ============ */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* ============ 头像上传组件样式 ============ */
.avatar-uploader {
  :deep(.el-upload) {
    width: 80px;
    height: 80px;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    transition: border-color 0.3s;

    &:hover {
      border-color: #2A9D8F;
    }
  }
}

/* 头像预览图片 */
.avatar-preview {
  width: 80px;
  height: 80px;
  object-fit: cover;
}

/* 头像上传加号图标 */
.avatar-uploader-icon {
  font-size: 24px;
  color: #c0c4cc;
}

/* 上传格式提示文字 */
.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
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
