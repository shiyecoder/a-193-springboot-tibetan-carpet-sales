<template>
  <!-- 找回密码 -->
  <div class="forgot-page">
    <div class="forgot-container">
      <h2 class="title">找回密码</h2>
      <p class="desc">通过注册时填写的手机号或邮箱重置密码</p>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入您的用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="注册时使用的手机号" prefix-icon="Iphone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="注册时使用的邮箱（与手机号任填一项即可）" prefix-icon="Message" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="新密码（至少6位）" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">重置密码</el-button>
        </el-form-item>
      </el-form>
      <div class="footer-links">
        <router-link to="/login" class="link">返回登录</router-link>
        <span>·</span>
        <router-link to="/register" class="link">注册新账号</router-link>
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

const form = reactive({
  username: '', phone: '', email: '', newPassword: '', confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.newPassword) callback(new Error('两次输入不一致'))
  else callback()
}
const validateContact = (rule, value, callback) => {
  if (!form.phone && !form.email) callback(new Error('请填写手机号或邮箱中的至少一项'))
  else callback()
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ validator: validateContact, trigger: 'blur' }],
  email: [{ validator: validateContact, trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await request.post('/user/resetPassword', {
      username: form.username,
      phone: form.phone,
      email: form.email,
      newPassword: form.newPassword
    })
    ElMessage.success('密码已重置，请使用新密码登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.forgot-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #1a365d 100%);
  padding: 24px;
}
.forgot-container {
  width: 460px; background: #fff; border-radius: 16px; padding: 40px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.title { font-size: 24px; color: #1a365d; margin-bottom: 6px; text-align: center; }
.desc { color: #94a3b8; font-size: 13px; margin-bottom: 24px; text-align: center; }
.submit-btn { width: 100%; height: 44px; font-size: 16px; border-radius: 8px; }
.footer-links { text-align: center; margin-top: 12px; color: #94a3b8; font-size: 13px; display: flex; gap: 8px; justify-content: center; }
.link { color: #1a56db; }
.link:hover { text-decoration: underline; }
</style>
