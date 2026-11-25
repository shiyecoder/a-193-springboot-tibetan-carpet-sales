<template>
  <div class="profile-page">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="profile">
        <div class="profile-card">
          <div class="avatar-area">
            <el-avatar :size="88" :src="user.avatar">{{ user.nickname?.charAt(0) || user.username?.charAt(0) }}</el-avatar>
            <ImageUpload :model-value="user.avatar" style="margin-top: 10px;" @update:model-value="handleAvatarChange" />
          </div>
          <el-form :model="user" label-width="86px" style="max-width: 520px;">
            <el-form-item label="用户名"><el-input v-model="user.username" disabled /></el-form-item>
            <el-form-item label="昵称"><el-input v-model="user.nickname" placeholder="请输入昵称" /></el-form-item>
            <el-form-item label="手机号"><el-input v-model="user.phone" placeholder="请输入手机号" /></el-form-item>
            <el-form-item label="邮箱"><el-input v-model="user.email" placeholder="请输入邮箱" /></el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存资料</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="修改密码" name="password">
        <div class="password-card">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 420px;">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword">确认修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../../store/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import ImageUpload from '../../components/ImageUpload.vue'

const userStore = useUserStore()
const router = useRouter()
const activeTab = ref('profile')
const user = reactive({
  id: null, username: '', nickname: '', avatar: '', phone: '', email: '',
  ...(userStore.user || {})
})
const avatarSaving = ref(false)
const pwdFormRef = ref(null)

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (r, v, cb) => {
  if (v !== pwdForm.newPassword) cb(new Error('两次输入不一致'))
  else cb()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }]
}

async function loadUserInfo() {
  try {
    const res = await request.get('/user/info')
    Object.assign(user, res.data || {})
    userStore.updateInfo(res.data || {})
  } catch (e) {
    if (userStore.user) Object.assign(user, userStore.user)
  }
}

async function saveProfile() {
  await request.put('/user/update', {
    id: user.id,
    nickname: user.nickname,
    phone: user.phone,
    email: user.email,
    avatar: user.avatar
  })
  userStore.updateInfo({
    nickname: user.nickname,
    phone: user.phone,
    email: user.email,
    avatar: user.avatar
  })
  ElMessage.success('资料保存成功')
}

async function handleAvatarChange(url) {
  user.avatar = url || ''
  if (avatarSaving.value || !user.id) return
  avatarSaving.value = true
  try {
    await request.put('/user/update', { id: user.id, avatar: user.avatar })
    userStore.updateInfo({ avatar: user.avatar })
    ElMessage.success('头像已更新')
  } finally {
    avatarSaving.value = false
  }
}

async function changePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  if (pwdForm.oldPassword === pwdForm.newPassword) {
    ElMessage.warning('新密码不能与原密码相同')
    return
  }
  await request.put('/user/password', pwdForm)
  ElMessage.success('密码修改成功，请重新登录')
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  await loadUserInfo()
})
</script>

<style scoped>
.profile-page { background: #fff; border-radius: 12px; padding: 24px; }
.page-header { margin-bottom: 16px; }
.page-header h2 { font-size: 20px; color: #1a365d; }
.profile-card { display: flex; gap: 40px; padding: 12px 4px; }
.avatar-area { display: flex; flex-direction: column; align-items: center; }
.password-card { padding: 12px 4px; }
</style>
