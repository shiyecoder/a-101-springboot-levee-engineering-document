<template>
  <div class="login-page">
    <div class="login-box">
      <h1 class="sys-name">堤防工程文档管理系统</h1>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            size="large"
          />
        </el-form-item>
        <div class="form-extra">
          <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
        </div>
        <el-button
          type="primary"
          class="submit-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登 录
        </el-button>
      </el-form>
      <div class="footer-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
    <div class="page-copyright">© 2026 堤防工程文档管理系统</div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/index'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 5, max: 20, message: '密码长度为 5-20 个字符', trigger: 'blur' }
  ]
})

async function handleLogin() {
  if (!loginFormRef.value) return
  try {
    await loginFormRef.value.validate()
    loading.value = true
    const res = await login({
      username: loginForm.username,
      password: loginForm.password
    })
    if (res.code === 200) {
      userStore.setToken(res.data.token)
      await userStore.loadUserInfo()
      if (loginForm.rememberMe) {
        localStorage.setItem('remembered_username', loginForm.username)
      } else {
        localStorage.removeItem('remembered_username')
      }
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/dashboard'
      router.push(redirect)
    }
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const saved = localStorage.getItem('remembered_username')
  if (saved) {
    loginForm.username = saved
    loginForm.rememberMe = true
  }
})
</script>

<style lang="scss" scoped>
.login-page {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('/login-bg.jpg') no-repeat center center / cover;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
  }
}

.login-box {
  position: relative;
  width: 400px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  border-radius: 8px;
  padding: 40px 36px 32px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.15);
}

.sys-name {
  text-align: center;
  font-size: 21px;
  font-weight: 600;
  color: #1f2d3d;
  margin: 0 0 32px;
  letter-spacing: 2px;
}

.form-extra {
  display: flex;
  align-items: center;
  margin-bottom: 20px;

  :deep(.el-checkbox__label) {
    font-size: 13px;
    color: #777;
  }
}

.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 14px;
  letter-spacing: 4px;
  border-radius: 6px;
  background: #2b5a84;
  border-color: #2b5a84;

  &:hover,
  &:focus {
    background: #35699a;
    border-color: #35699a;
  }
}

.footer-link {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: #999;

  a {
    color: #2b5a84;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}

.page-copyright {
  position: absolute;
  bottom: 16px;
  width: 100%;
  text-align: center;
  color: rgba(255, 255, 255, 0.45);
  font-size: 12px;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.7);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2b5a84 inset !important;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #2b5a84;
  border-color: #2b5a84;
}

:deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #2b5a84;
}
</style>
