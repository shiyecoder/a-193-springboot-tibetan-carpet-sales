<template>
  <!-- 后台管理布局 -->
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-logo">
        <span>🏔</span>
        <span v-if="!collapsed">藏毯管理后台</span>
      </div>
      <el-menu
        :default-active="currentRoute"
        :collapse="collapsed"
        router
        background-color="#1a365d"
        text-color="#a0aec0"
        active-text-color="#fff"
        class="sidebar-menu"
      >
        <el-menu-item index="/admin">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/admin/users" v-if="userStore.isAdmin">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories" v-if="userStore.isAdmin">
          <el-icon><Menu /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatDotSquare /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/cultures" v-if="userStore.isAdmin">
          <el-icon><Reading /></el-icon>
          <span>文化管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements" v-if="userStore.isAdmin">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/messages">
          <el-icon><ChatDotRound /></el-icon>
          <span>
            我的消息
            <el-badge v-if="unreadCount > 0" :value="unreadCount" :max="99" class="msg-badge" />
          </span>
        </el-menu-item>
        <el-menu-item index="/admin/profile">
          <el-icon><UserFilled /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <!-- 主内容 -->
    <div class="admin-main-wrapper">
      <header class="admin-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" /><Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <!-- 仅管理员可返回前台（管理员可在前台购物，商家不显示） -->
          <el-button v-if="userStore.isAdmin" text @click="$router.push('/')">
            <el-icon><HomeFilled /></el-icon> 返回前台
          </el-button>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="28" :src="userStore.user?.avatar || ''" />
              <span>{{ userStore.nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="messages">我的消息</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)
const currentRoute = computed(() => route.path)
const unreadCount = ref(0)

async function loadUnread() {
  try {
    const res = await request.get('/message/unread/count')
    unreadCount.value = res.data || 0
  } catch (e) { unreadCount.value = 0 }
}

onMounted(() => { loadUnread() })

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/admin/profile')
  } else if (command === 'messages') {
    router.push('/admin/messages')
  }
}
</script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.admin-sidebar {
  width: 220px; background: #1a365d; color: #fff;
  transition: width 0.3s; flex-shrink: 0;
  display: flex; flex-direction: column;
}
.admin-sidebar:has(.el-menu--collapse) { width: 64px; }
.sidebar-logo {
  height: 64px; display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700; gap: 8px; border-bottom: 1px solid rgba(255,255,255,0.1);
}
.sidebar-menu { border-right: none; flex: 1; }
.sidebar-menu:not(.el-menu--collapse) { width: 220px; }
.admin-main-wrapper { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.admin-header {
  height: 64px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px;
}
.header-left { display: flex; align-items: center; }
.collapse-btn { font-size: 20px; cursor: pointer; color: #666; }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-info {
  display: flex; align-items: center; gap: 8px; cursor: pointer; color: #4a5568;
}
.admin-main { flex: 1; padding: 20px; overflow-y: auto; background: #f0f2f5; }
.msg-badge { margin-left: 8px; }
</style>
