<template>
  <!-- 注册页面 -->
  <div class="register-page">
    <div class="login-bg"><div class="bg-pattern"></div></div>
    <div class="register-container">
      <div class="brand-section">
        <div class="brand-content">
          <h1>加入藏毯销售平台</h1>
          <p class="brand-subtitle">注册账号，开启藏毯文化之旅</p>
          <div class="brand-stats">
            <div class="stat-item"><strong>20+</strong><span>优质藏毯品类</span></div>
            <div class="stat-item"><strong>5+</strong><span>核心产区直供</span></div>
            <div class="stat-item"><strong>1000+</strong><span>甄选精品藏毯</span></div>
          </div>
        </div>
      </div>
      <div class="form-section">
        <div class="form-wrapper">
          <h2>创建账号</h2>
          <p class="form-desc">填写以下信息完成注册</p>
          <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleRegister">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码(至少6位)"
                        prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码"
                        prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="role">
              <el-radio-group v-model="form.role" class="role-group">
                <el-radio :label="2">我是消费者</el-radio>
                <el-radio :label="1">我是商家</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">
                注 册
              </el-button>
            </el-form-item>
          </el-form>
          <div class="form-footer">
            已有账号？<router-link to="/login" class="link">立即登录</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '', confirmPassword: '', role: 2 })

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次输入密码不一致'))
  else callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await request.post('/user/register', {
      username: form.username,
      password: form.password,
      role: form.role
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #1a365d 100%);
  position: relative; overflow: hidden;
}
.login-bg { position: absolute; inset: 0; }
.bg-pattern {
  position: absolute; inset: 0;
  background-image: radial-gradient(rgba(255,255,255,0.05) 1px, transparent 1px);
  background-size: 40px 40px;
}
.register-container {
  display: flex; width: 960px; min-height: 600px;
  background: #fff; border-radius: 16px; overflow: hidden;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3); position: relative; z-index: 1;
}
.brand-section {
  flex: 1; background: linear-gradient(135deg, #1a365d 0%, #234876 100%);
  padding: 48px 40px; display: flex; flex-direction: column; justify-content: center; color: #fff;
}
.brand-content h1 { font-size: 28px; font-weight: 700; margin-bottom: 8px; }
.brand-subtitle { color: #a0c4e8; font-size: 14px; margin-bottom: 48px; }
.brand-stats { display: flex; flex-direction: column; gap: 24px; }
.stat-item {
  display: flex; flex-direction: column; gap: 4px;
  padding: 16px 20px; border-radius: 10px; background: rgba(255,255,255,0.08);
}
.stat-item strong { font-size: 28px; color: #d4a853; }
.stat-item span { font-size: 13px; color: #a0c4e8; }
.form-section {
  flex: 1; display: flex; align-items: center; justify-content: center; padding: 48px 40px;
}
.form-wrapper { width: 100%; max-width: 380px; }
.form-wrapper h2 { font-size: 26px; color: #1a365d; margin-bottom: 4px; }
.form-desc { color: #94a3b8; font-size: 14px; margin-bottom: 28px; }
.role-group { width: 100%; }
.register-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }
.form-footer { text-align: center; color: #94a3b8; font-size: 14px; margin-top: 16px; }
.link { color: #1a56db; font-weight: 500; }
.link:hover { text-decoration: underline; }
</style>
