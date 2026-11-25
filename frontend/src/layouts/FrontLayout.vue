<template>
  <!-- 前台布局 -->
  <div class="front-layout">
    <!-- 顶部导航栏 -->
    <header class="front-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-icon">🏔</span>
          <span class="logo-text">藏毯销售平台</span>
        </div>
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/products" class="nav-item">全部藏毯</router-link>
          <router-link to="/culture" class="nav-item">文化知识</router-link>
        </nav>
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <!-- 商家不显示购物车（商家不能购物） -->
            <router-link v-if="!userStore.isMerchant" to="/cart" class="nav-item cart-link">
              <el-icon><ShoppingCart /></el-icon> 购物车
            </router-link>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="28" :src="userStore.user?.avatar || ''" />
                <span>{{ userStore.nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="user">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="!userStore.isMerchant" command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isLoggedIn" command="messages">
                    我的消息
                    <el-badge v-if="unreadCount > 0" :value="unreadCount" :max="99" class="msg-badge" />
                  </el-dropdown-item>
                  <el-dropdown-item v-if="!userStore.isConsumer" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-item">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>
        </div>
      </div>
    </header>
    <!-- 主内容区 -->
    <main class="front-main">
      <router-view />
    </main>
    <!-- 底部 -->
    <footer class="front-footer">
      <p>© 2025 藏毯销售平台 · 基于SpringBoot的藏毯销售平台的设计与实现</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)
let pollTimer = null

async function fetchUnread() {
  if (!userStore.isLoggedIn) { unreadCount.value = 0; return }
  try {
    const res = await request.get('/message/unread/count')
    unreadCount.value = Number(res.data || 0)
  } catch (e) { /* ignore */ }
}

onMounted(() => {
  fetchUnread()
  pollTimer = setInterval(fetchUnread, 30000)
})
onBeforeUnmount(() => { if (pollTimer) clearInterval(pollTimer) })
watch(() => userStore.isLoggedIn, fetchUnread)

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'user') {
    router.push('/user')
  } else if (command === 'orders') {
    router.push('/orders')
  } else if (command === 'messages') {
    router.push('/messages')
  } else if (command === 'admin') {
    router.push('/admin')
  }
}
</script>

<style scoped>
.front-layout { min-height: 100vh; display: flex; flex-direction: column; }
.front-header {
  background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  position: sticky; top: 0; z-index: 100;
}
.header-inner {
  max-width: 1280px; margin: 0 auto; padding: 0 24px;
  height: 64px; display: flex; align-items: center;
}
.logo { display: flex; align-items: center; cursor: pointer; margin-right: 48px; }
.logo-icon { font-size: 28px; margin-right: 8px; }
.logo-text { font-size: 20px; font-weight: 700; color: #1a365d; }
.nav-menu { display: flex; gap: 32px; flex: 1; }
.nav-item {
  color: #4a5568; font-size: 15px; padding: 8px 0; transition: color 0.2s;
  display: flex; align-items: center; gap: 4px;
}
.nav-item:hover, .nav-item.router-link-active { color: #1a56db; }
.header-right { display: flex; align-items: center; gap: 20px; }
.user-info {
  display: flex; align-items: center; gap: 8px; cursor: pointer;
  color: #4a5568; font-size: 14px;
}
.btn-register {
  background: #1a56db; color: #fff; padding: 6px 20px;
  border-radius: 6px; font-size: 14px; transition: background 0.2s;
}
.btn-register:hover { background: #1348b8; }
.cart-link .el-icon { font-size: 18px; }
.msg-badge { margin-left: 8px; }
.front-main { flex: 1; max-width: 1280px; width: 100%; margin: 0 auto; padding: 24px; }
.front-footer {
  background: #1a365d; color: #a0aec0; text-align: center;
  padding: 20px; font-size: 13px; margin-top: 40px;
}
</style>
