<template>
  <!-- 个人中心 -->
  <div class="user-center-page">
    <div class="container">
      <h2 class="page-title">个人中心</h2>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="profile">
          <div class="profile-card">
            <div class="avatar-area">
              <el-avatar :size="80" :src="user.avatar">{{ user.nickname?.charAt(0) || user.username?.charAt(0) }}</el-avatar>
              <ImageUpload v-model="user.avatar" style="margin-top: 8px;" />
            </div>
            <el-form :model="user" label-width="80px" style="max-width: 500px;">
              <el-form-item label="用户名"><el-input v-model="user.username" disabled /></el-form-item>
              <el-form-item label="昵称"><el-input v-model="user.nickname" placeholder="请输入昵称" /></el-form-item>
              <el-form-item label="手机号"><el-input v-model="user.phone" placeholder="请输入手机号" /></el-form-item>
              <el-form-item label="邮箱"><el-input v-model="user.email" placeholder="请输入邮箱" /></el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile">保存修改</el-button>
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
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="收货地址" name="address">
          <div class="address-section">
            <el-button type="primary" @click="openAddressDialog()" style="margin-bottom: 16px;">添加地址</el-button>
            <div class="address-grid">
              <div class="address-card" v-for="a in addressList" :key="a.id">
                <div class="addr-header">
                  <span class="addr-name">{{ a.name }}</span>
                  <span class="addr-phone">{{ a.phone }}</span>
                  <el-tag v-if="a.isDefault === 1" size="small" type="success">默认</el-tag>
                </div>
                <p class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</p>
                <div class="addr-actions">
                  <el-button link type="primary" @click="openAddressDialog(a)">编辑</el-button>
                  <el-button link @click="setDefault(a)" v-if="a.isDefault !== 1">设为默认</el-button>
                  <el-button link type="danger" @click="deleteAddress(a.id)">删除</el-button>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 地址编辑对话框 -->
    <el-dialog v-model="addrDialogVisible" :title="addrForm.id ? '编辑地址' : '添加地址'" width="500px">
      <el-form ref="addrFormRef" :model="addrForm" :rules="addrRules" label-width="80px">
        <el-form-item label="姓名" prop="name"><el-input v-model="addrForm.name" /></el-form-item>
        <el-form-item label="电话" prop="phone"><el-input v-model="addrForm.phone" /></el-form-item>
        <el-form-item label="省份" prop="province"><el-input v-model="addrForm.province" /></el-form-item>
        <el-form-item label="城市" prop="city"><el-input v-model="addrForm.city" /></el-form-item>
        <el-form-item label="区县"><el-input v-model="addrForm.district" /></el-form-item>
        <el-form-item label="详细地址" prop="detail"><el-input v-model="addrForm.detail" type="textarea" /></el-form-item>
        <el-form-item label="设为默认"><el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addrDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'
import ImageUpload from '../components/ImageUpload.vue'

const userStore = useUserStore()
const activeTab = ref('profile')
const user = reactive({ ...userStore.user })
const pwdFormRef = ref(null)
const addrFormRef = ref(null)
const addressList = ref([])
const addrDialogVisible = ref(false)

// 密码表单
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

// 地址表单
const addrForm = reactive({ id: null, name: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
const addrRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

async function saveProfile() {
  await request.put('/user/update', user)
  userStore.updateInfo(user)
  ElMessage.success('保存成功')
}

async function changePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  await request.put('/user/password', pwdForm)
  ElMessage.success('密码修改成功，请重新登录')
  userStore.logout()
}

async function loadAddresses() {
  const res = await request.get('/address/list')
  addressList.value = res.data || []
}

function openAddressDialog(addr) {
  if (addr) {
    Object.assign(addrForm, addr)
  } else {
    Object.assign(addrForm, { id: null, name: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
  }
  addrDialogVisible.value = true
}

async function saveAddress() {
  const valid = await addrFormRef.value.validate().catch(() => false)
  if (!valid) return
  if (addrForm.id) {
    await request.put('/address/update', addrForm)
  } else {
    await request.post('/address/add', addrForm)
  }
  ElMessage.success('保存成功')
  addrDialogVisible.value = false
  loadAddresses()
}

async function setDefault(a) {
  await request.put('/address/update', { ...a, isDefault: 1 })
  ElMessage.success('已设为默认')
  loadAddresses()
}

async function deleteAddress(id) {
  await ElMessageBox.confirm('确定删除该地址？', '提示', { type: 'warning' })
  await request.delete('/address/' + id)
  ElMessage.success('已删除')
  loadAddresses()
}

onMounted(() => loadAddresses())
</script>

<style scoped>
.container { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-title { font-size: 22px; color: #1a365d; margin-bottom: 20px; }
.profile-card { display: flex; gap: 40px; padding: 24px; }
.avatar-area { display: flex; flex-direction: column; align-items: center; }
.password-card { padding: 24px; }
.address-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.address-card { padding: 16px; border: 1px solid #e2e8f0; border-radius: 8px; }
.addr-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.addr-name { font-weight: 600; color: #1e293b; }
.addr-phone { color: #64748b; font-size: 13px; }
.addr-detail { font-size: 13px; color: #64748b; margin-bottom: 8px; }
.addr-actions { display: flex; gap: 8px; }
</style>
