<template>
  <div class="register-page">
    <div class="register-panel">
      <div class="panel-header">
        <img src="/login-bg.jpg" alt="" class="panel-logo-bg" />
        <div class="panel-header-mask"></div>
        <div class="panel-header-text">
          <h1>堤防工程文档管理系统</h1>
          <p>用户注册</p>
        </div>
      </div>
      <div class="panel-body">
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          label-width="0"
          @keyup.enter="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="用户名"
              :prefix-icon="User"
              size="large"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
              size="large"
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="确认密码"
              :prefix-icon="Lock"
              show-password
              size="large"
            />
          </el-form-item>
          <el-row :gutter="12">
            <el-col :span="12">
              <el-form-item prop="realName">
                <el-input
                  v-model="registerForm.realName"
                  placeholder="真实姓名"
                  :prefix-icon="UserFilled"
                  size="large"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="phone">
                <el-input
                  v-model="registerForm.phone"
                  placeholder="手机号"
                  :prefix-icon="Phone"
                  size="large"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="邮箱地址"
              :prefix-icon="Message"
              size="large"
            />
          </el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form>
        <div class="panel-footer-link">
          已有账号？<router-link to="/login">返回登录</router-link>
        </div>
      </div>
    </div>
    <div class="page-copyright">© 2026 堤防工程文档管理系统</div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Phone, Message } from '@element-plus/icons-vue'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  if (!value) { callback(new Error('请输入手机号')); return }
  if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) { callback(new Error('请输入邮箱')); return }
  if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
    callback(new Error('请输入正确的邮箱格式'))
  } else {
    callback()
  }
}

const registerRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度 2-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 5, max: 20, message: '长度 5-20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ]
})

async function handleRegister() {
  if (!registerFormRef.value) return
  try {
    await registerFormRef.value.validate()
    loading.value = true
    const res = await register({
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      phone: registerForm.phone,
      email: registerForm.email
    })
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    }
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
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
    background: rgba(15, 30, 50, 0.55);
  }
}

.register-panel {
  position: relative;
  width: 420px;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.18);
  overflow: hidden;
  max-height: 92vh;
  display: flex;
  flex-direction: column;
}

.panel-header {
  position: relative;
  height: 120px;
  overflow: hidden;
  flex-shrink: 0;
}

.panel-logo-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.panel-header-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(20, 45, 75, 0.5) 0%,
    rgba(20, 45, 75, 0.75) 100%
  );
}

.panel-header-text {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;

  h1 {
    color: #fff;
    font-size: 20px;
    font-weight: 600;
    letter-spacing: 3px;
    text-shadow: 0 1px 4px rgba(0, 0, 0, 0.3);
    margin: 0;
  }

  p {
    color: rgba(255, 255, 255, 0.8);
    font-size: 13px;
    margin: 0;
    letter-spacing: 2px;
  }
}

.panel-body {
  padding: 24px 28px 20px;
  overflow-y: auto;
}

.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 6px;
  border-radius: 4px;
  background: #1B3A5C;
  border-color: #1B3A5C;
  margin-top: 4px;

  &:hover,
  &:focus {
    background: #24506e;
    border-color: #24506e;
  }
}

.panel-footer-link {
  text-align: center;
  margin-top: 16px;
  font-size: 13px;
  color: #999;

  a {
    color: #1B3A5C;
    text-decoration: none;
    font-weight: 500;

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
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
}

:deep(.el-input__wrapper) {
  border-radius: 4px;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1B3A5C inset !important;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}
</style>
