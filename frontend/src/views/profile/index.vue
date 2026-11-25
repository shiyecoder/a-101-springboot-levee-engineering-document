<!--
  个人中心页面 - 堤防工程文档管理系统
  三个选项卡：
    1. 基本信息 - 查看和编辑真实姓名、手机号、邮箱
    2. 修改密码 - 旧密码、新密码、确认密码
    3. 头像设置 - 展示当前头像、上传新头像并实时同步到顶部导航栏
-->
<template>
  <div class="profile-container">
    <el-card shadow="never" class="profile-card">
      <!-- ==================== 选项卡导航 ==================== -->
      <el-tabs v-model="activeTab">

        <!-- ========== Tab 1: 基本信息 ========== -->
        <el-tab-pane label="基本信息" name="info">
          <el-form
            ref="infoFormRef"
            :model="infoForm"
            :rules="infoRules"
            label-width="100px"
            class="profile-form"
          >
            <!-- 用户名（只读，不可修改） -->
            <el-form-item label="用户名">
              <el-input :value="userStore.user.username" disabled />
            </el-form-item>
            <!-- 角色名称（只读） -->
            <el-form-item label="角色">
              <el-input :value="userStore.user.roleName" disabled />
            </el-form-item>
            <!-- 真实姓名（可编辑） -->
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" maxlength="20" />
            </el-form-item>
            <!-- 手机号码（可编辑） -->
            <el-form-item label="手机号码" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号码" maxlength="11" />
            </el-form-item>
            <!-- 邮箱地址（可编辑） -->
            <el-form-item label="邮箱地址" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱地址" maxlength="50" />
            </el-form-item>
            <!-- 保存按钮 -->
            <el-form-item>
              <el-button type="primary" :loading="infoLoading" @click="handleSaveInfo">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- ========== Tab 2: 修改密码 ========== -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            ref="pwdFormRef"
            :model="pwdForm"
            :rules="pwdRules"
            label-width="100px"
            class="profile-form"
          >
            <!-- 原密码 -->
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="pwdForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            <!-- 新密码 -->
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="pwdForm.newPassword"
                type="password"
                placeholder="请输入新密码（至少6位）"
                show-password
              />
            </el-form-item>
            <!-- 确认新密码 -->
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="pwdForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <!-- 保存按钮 -->
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword">
                确认修改
              </el-button>
              <el-button @click="resetPwdForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- ========== Tab 3: 头像设置 ========== -->
        <el-tab-pane label="头像设置" name="avatar">
          <div class="avatar-section">
            <!-- 当前头像展示区域 -->
            <div class="avatar-display">
              <div class="avatar-circle">
                <!-- 有头像时显示图片，无头像时显示默认用户图标 -->
                <img
                  v-if="currentAvatar"
                  :src="currentAvatar"
                  alt="用户头像"
                  class="avatar-image"
                />
                <el-icon v-else :size="64" class="avatar-default-icon"><User /></el-icon>
              </div>
              <div class="avatar-tip">点击下方按钮上传新头像</div>
            </div>

            <!-- 头像上传组件 -->
            <el-upload
              class="avatar-uploader"
              action="/api/file/uploadAvatar"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :on-success="handleAvatarSuccess"
              :on-error="handleAvatarError"
              accept="image/jpeg,image/png,image/gif"
            >
              <el-button type="primary">
                <el-icon class="el-icon--left"><Upload /></el-icon>
                选择头像
              </el-button>
              <template #tip>
                <div class="upload-tip">支持 JPG、PNG、GIF 格式，文件大小不超过 2MB</div>
              </template>
            </el-upload>

            <!-- 上传预览区域（选择新图片后显示） -->
            <div v-if="previewUrl" class="avatar-preview">
              <div class="avatar-preview__title">上传预览</div>
              <div class="avatar-preview__circle">
                <img :src="previewUrl" alt="头像预览" class="avatar-image" />
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 个人中心脚本
 * 使用 Vue3 Composition API + <script setup> 语法
 * 包含基本信息编辑、密码修改、头像上传三大功能模块
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Upload } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import { getProfile, updateProfile, changePassword, updateAvatar } from '@/api/profile'

/* ============ Pinia 用户状态仓库 ============ */
const userStore = useUserStore()

/* ============ 当前激活的选项卡 ============ */
const activeTab = ref('info')

/* ============ 上传请求头（携带认证令牌） ============ */
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

/**
 * 计算当前头像的完整 URL
 * 如果头像路径以 http 开头则直接使用，否则不额外拼接（由 Vite 代理处理）
 */
const currentAvatar = computed(() => {
  const avatar = userStore.user.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return avatar
})

/* ==================== 基本信息模块 ==================== */

/** 基本信息表单引用 */
const infoFormRef = ref(null)
/** 基本信息保存中状态 */
const infoLoading = ref(false)
/** 基本信息表单数据 */
const infoForm = reactive({
  realName: '',   // 真实姓名
  phone: '',      // 手机号码
  email: ''       // 邮箱地址
})

/**
 * 基本信息表单校验规则
 * 真实姓名为必填，手机和邮箱格式校验
 */
const infoRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

/**
 * 保存基本信息
 * 先校验表单，通过后调用更新接口并刷新 store 中的用户信息
 */
async function handleSaveInfo() {
  try {
    /* 表单校验 */
    await infoFormRef.value.validate()
    infoLoading.value = true
    /* 调用更新个人资料接口 */
    const res = await updateProfile({
      realName: infoForm.realName,
      phone: infoForm.phone,
      email: infoForm.email
    })
    if (res.code === 200) {
      ElMessage.success('个人信息修改成功')
      /* 重新加载用户信息，确保 store 和顶部导航数据同步 */
      await userStore.loadUserInfo()
    }
  } catch (error) {
    /* 校验失败或接口异常，不需额外处理（request.js 已做全局提示） */
    console.error('保存个人信息失败:', error)
  } finally {
    infoLoading.value = false
  }
}

/* ==================== 修改密码模块 ==================== */

/** 密码表单引用 */
const pwdFormRef = ref(null)
/** 修改密码提交中状态 */
const pwdLoading = ref(false)
/** 密码表单数据 */
const pwdForm = reactive({
  oldPassword: '',       // 原密码
  newPassword: '',       // 新密码
  confirmPassword: ''    // 确认新密码
})

/**
 * 自定义校验：确认密码必须与新密码一致
 */
const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

/**
 * 密码表单校验规则
 * 三个字段均为必填，新密码至少6位，确认密码需与新密码一致
 */
const pwdRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

/**
 * 提交密码修改
 * 校验通过后调用修改密码接口，成功后清空表单
 */
async function handleChangePassword() {
  try {
    /* 表单校验 */
    await pwdFormRef.value.validate()
    pwdLoading.value = true
    /* 调用修改密码接口 */
    const res = await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
      confirmPassword: pwdForm.confirmPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      /* 清空密码表单 */
      resetPwdForm()
    }
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    pwdLoading.value = false
  }
}

/**
 * 重置密码表单
 * 清空所有输入并移除校验状态
 */
function resetPwdForm() {
  pwdFormRef.value?.resetFields()
}

/* ==================== 头像上传模块 ==================== */

/** 上传后的预览图片 URL */
const previewUrl = ref('')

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
 * 1. 从后端响应中获取新头像路径
 * 2. 调用 updateAvatar 接口将路径保存到用户记录
 * 3. 重新加载用户信息以更新 Pinia store（头像会响应式同步到 Layout 顶部导航）
 * @param {Object} response - 后端返回的上传结果
 */
async function handleAvatarSuccess(response) {
  if (response.code === 200) {
    /* 后端返回的头像文件路径 */
    const avatarPath = response.data
    /* 设置预览图片 */
    previewUrl.value = avatarPath

    try {
      /* 调用更新头像接口，将新路径保存到数据库 */
      const res = await updateAvatar({ avatar: avatarPath })
      if (res.code === 200) {
        ElMessage.success('头像更新成功')
        /* 重新加载用户信息，Pinia store 更新后 Layout 头像自动同步 */
        await userStore.loadUserInfo()
      }
    } catch (error) {
      console.error('更新头像失败:', error)
    }
  } else {
    ElMessage.error(response.message || response.msg || '头像上传失败')
  }
}

/**
 * 头像上传失败回调
 */
function handleAvatarError() {
  ElMessage.error('头像上传失败，请稍后重试')
}

/* ==================== 页面初始化 ==================== */

/**
 * 组件挂载后加载用户个人资料
 * 从后端获取最新的个人信息并填充到表单中
 */
onMounted(async () => {
  try {
    const res = await getProfile()
    if (res.code === 200) {
      const profile = res.data
      /* 将后端返回的数据填充到基本信息表单 */
      infoForm.realName = profile.realName || ''
      infoForm.phone = profile.phone || ''
      infoForm.email = profile.email || ''
    }
  } catch (error) {
    console.error('获取个人资料失败:', error)
  }
})
</script>

<style lang="scss" scoped>
/* ============ 页面容器 ============ */
.profile-container {
  padding: 20px;
}

/* ============ 卡片样式 ============ */
.profile-card {
  max-width: 700px;
  margin: 0 auto;
  border-radius: 8px;

  /* 选项卡标题使用主题蓝色 */
  :deep(.el-tabs__item.is-active) {
    color: #1B3A5C;
  }
  :deep(.el-tabs__active-bar) {
    background-color: #1B3A5C;
  }
}

/* ============ 表单区域 ============ */
.profile-form {
  max-width: 480px;
  padding-top: 10px;
}

/* ============ 头像设置区域 ============ */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

/* 头像展示区域 */
.avatar-display {
  text-align: center;
  margin-bottom: 24px;
}

/* 头像圆形容器 */
.avatar-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #e4e7ed;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
}

/* 头像图片填满圆形 */
.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 无头像时的默认图标颜色 */
.avatar-default-icon {
  color: #c0c4cc;
}

/* 头像下方提示文字 */
.avatar-tip {
  font-size: 13px;
  color: #909399;
}

/* 上传按钮区域 */
.avatar-uploader {
  text-align: center;
}

/* 上传格式提示 */
.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

/* 上传预览区域 */
.avatar-preview {
  margin-top: 24px;
  text-align: center;

  &__title {
    font-size: 14px;
    color: #606266;
    margin-bottom: 12px;
  }

  /* 预览头像圆形容器 */
  &__circle {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    overflow: hidden;
    border: 2px solid #2A9D8F;
    margin: 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
  }
}

/* ============ Element Plus 按钮主题色覆盖 ============ */
:deep(.el-button--primary) {
  background-color: #1B3A5C;
  border-color: #1B3A5C;

  &:hover,
  &:focus {
    background-color: #244b73;
    border-color: #244b73;
  }
}
</style>
