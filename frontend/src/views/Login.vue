<template>
  <!-- 登录页面 - 专业商务风格 -->
  <div class="login-page" :style="{ backgroundImage: `url(${bgImage})` }">
    <div class="login-bg">
      <div class="bg-pattern"></div>
    </div>
    <div class="login-container">
      <!-- 左侧品牌区 -->
      <div class="brand-section">
        <div class="brand-content">
          <h1>藏毯销售平台</h1>
          <p class="brand-subtitle">传承千年手工技艺 · 品鉴高原文化之美</p>
          <div class="brand-features">
            <div class="feature-item">
              <div class="feature-icon">🏔</div>
              <div>
                <h4>正品保障</h4>
                <p>核心产区直供，每件藏毯附带产地认证</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">🎨</div>
              <div>
                <h4>工艺精湛</h4>
                <p>传统手工编织，千年技艺代代传承</p>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">📦</div>
              <div>
                <h4>品质服务</h4>
                <p>专业包装配送，售后无忧保障</p>
              </div>
            </div>
          </div>
        </div>
      </div>
      <!-- 右侧登录表单 -->
      <div class="form-section">
        <div class="form-wrapper">
          <h2>欢迎登录</h2>
          <p class="form-desc">请输入您的账号信息</p>
          <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码"
                        prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
                登 录
              </el-button>
            </el-form-item>
          </el-form>
          <div class="form-footer">
            <router-link to="/forgot-password" class="link forgot-link">忘记密码？</router-link>
            <span class="footer-divider">还没有账号？<router-link to="/register" class="link">立即注册</router-link></span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import bgImage from '../assets/tibetan-carpet-bg.png'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await request.post('/user/login', form)
    userStore.login(res.data)
    ElMessage.success('登录成功')
    // 根据角色跳转
    if (res.data.role === 0 || res.data.role === 1) {
      router.push('/admin')
    } else {
      router.push('/')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background-color: #0f172a;
  background-size: cover; background-position: center; background-repeat: no-repeat;
  position: relative; overflow: hidden;
}
.login-bg { position: absolute; inset: 0; background: linear-gradient(135deg, rgba(15,23,42,0.78) 0%, rgba(30,58,95,0.65) 50%, rgba(26,54,93,0.78) 100%); }
.bg-pattern {
  position: absolute; inset: 0;
  background-image: radial-gradient(rgba(255,255,255,0.05) 1px, transparent 1px);
  background-size: 40px 40px;
}
.login-container {
  display: flex; width: 960px; min-height: 560px;
  background: #fff; border-radius: 16px; overflow: hidden;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3); position: relative; z-index: 1;
}
.brand-section {
  flex: 1; background: linear-gradient(135deg, #1a365d 0%, #234876 100%);
  padding: 48px 40px; display: flex; flex-direction: column; justify-content: center;
  color: #fff;
}
.brand-content h1 { font-size: 32px; font-weight: 700; margin-bottom: 8px; }
.brand-subtitle { color: #a0c4e8; font-size: 14px; margin-bottom: 40px; }
.brand-features { display: flex; flex-direction: column; gap: 24px; }
.feature-item {
  display: flex; gap: 16px; align-items: flex-start;
  padding: 16px; border-radius: 10px; background: rgba(255,255,255,0.08);
}
.feature-icon { font-size: 28px; flex-shrink: 0; }
.feature-item h4 { font-size: 15px; margin-bottom: 4px; }
.feature-item p { font-size: 12px; color: #a0c4e8; line-height: 1.5; }
.form-section {
  flex: 1; display: flex; align-items: center; justify-content: center;
  padding: 48px 40px;
}
.form-wrapper { width: 100%; max-width: 360px; }
.form-wrapper h2 { font-size: 26px; color: #1a365d; margin-bottom: 4px; }
.form-desc { color: #94a3b8; font-size: 14px; margin-bottom: 32px; }
.login-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }
.form-footer { text-align: center; color: #94a3b8; font-size: 14px; margin-top: 16px; display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.forgot-link { font-size: 13px; }
.footer-divider { flex: 1; text-align: right; }
.link { color: #1a56db; font-weight: 500; }
.link:hover { text-decoration: underline; }
</style>
