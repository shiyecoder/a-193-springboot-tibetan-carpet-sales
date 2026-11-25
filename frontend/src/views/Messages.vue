<template>
  <div class="messages-container">
    <div class="msg-card">
      <!-- 左侧会话列表 -->
      <div class="conv-list">
        <div class="conv-header">
          <h3>消息</h3>
          <el-button link type="primary" @click="loadConversations">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>
        <el-empty v-if="!conversations.length && !loadingList" description="暂无对话" />
        <div
          v-for="c in conversations"
          :key="c.otherUserId"
          class="conv-item"
          :class="{ active: activeUserId === c.otherUserId }"
          @click="selectConversation(c.otherUserId, c.otherNickname || c.otherUsername)"
        >
          <el-avatar :src="c.otherAvatar" :size="44">
            {{ (c.otherNickname || c.otherUsername || '?').charAt(0) }}
          </el-avatar>
          <div class="conv-meta">
            <div class="conv-title">
              <span class="name">{{ c.otherNickname || c.otherUsername }}</span>
              <el-tag v-if="c.otherRole === 1" size="small" type="warning">商家</el-tag>
              <el-tag v-else-if="c.otherRole === 0" size="small" type="info">管理员</el-tag>
            </div>
            <div class="conv-last">{{ c.lastContent }}</div>
          </div>
          <div class="conv-side">
            <span class="conv-time">{{ formatTime(c.lastTime) }}</span>
            <el-badge v-if="c.unreadCount > 0" :value="c.unreadCount" class="badge" />
          </div>
        </div>
      </div>

      <!-- 右侧聊天面板 -->
      <div class="chat-panel">
        <div v-if="!activeUserId" class="empty-state">
          <el-icon :size="60" color="#cbd5e1"><ChatDotRound /></el-icon>
          <p>选择一个会话开始聊天</p>
        </div>
        <template v-else>
          <div class="chat-header">
            <span class="chat-title">{{ activeName || '对话' }}</span>
            <span v-if="contextProductName" class="ctx-product">关于商品：{{ contextProductName }}</span>
          </div>
          <div class="chat-body" ref="chatBodyRef">
            <div
              v-for="m in messages"
              :key="m.id"
              class="msg-row"
              :class="{ mine: m.fromUserId === userStore.userId }"
            >
              <el-avatar :size="36" :src="m.fromUserId === userStore.userId ? null : m.fromAvatar">
                {{ ((m.fromUserId === userStore.userId ? userStore.nickname : m.fromNickname) || '?').charAt(0) }}
              </el-avatar>
              <div class="msg-bubble">
                <div class="msg-text">{{ m.content }}</div>
                <div v-if="m.productName" class="msg-product">
                  <img v-if="m.productImage" :src="m.productImage" />
                  <span>{{ m.productName }}</span>
                </div>
                <div class="msg-time">{{ formatTime(m.createTime) }}</div>
              </div>
            </div>
            <el-empty v-if="!messages.length" description="还没有消息，发送第一条吧" />
          </div>
          <div class="chat-input">
            <el-input
              v-model="inputContent"
              type="textarea"
              :rows="3"
              :maxlength="500"
              show-word-limit
              placeholder="输入消息（Enter 发送，Shift+Enter 换行）"
              @keydown.enter.exact.prevent="sendMessage"
            />
            <div class="input-actions">
              <el-button type="primary" :loading="sending" @click="sendMessage">发送</el-button>
            </div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const conversations = ref([])
const loadingList = ref(false)
const messages = ref([])
const activeUserId = ref(null)
const activeName = ref('')
const inputContent = ref('')
const sending = ref(false)
const chatBodyRef = ref(null)
const contextProductId = ref(null)
const contextProductName = ref('')

let pollTimer = null

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return d.toTimeString().slice(0, 5)
  }
  return (d.getMonth() + 1) + '/' + d.getDate() + ' ' + d.toTimeString().slice(0, 5)
}

async function loadConversations() {
  loadingList.value = true
  try {
    const res = await request.get('/message/conversations')
    conversations.value = res.data || []
  } finally {
    loadingList.value = false
  }
}

async function selectConversation(otherId, name) {
  activeUserId.value = otherId
  activeName.value = name
  await loadMessages()
  // 重新加载会话列表以更新未读数
  await loadConversations()
}

async function loadMessages() {
  if (!activeUserId.value) return
  const res = await request.get('/message/conversation/' + activeUserId.value)
  messages.value = res.data || []
  await nextTick()
  if (chatBodyRef.value) {
    chatBodyRef.value.scrollTop = chatBodyRef.value.scrollHeight
  }
}

async function sendMessage() {
  const content = inputContent.value.trim()
  if (!content) return
  if (!activeUserId.value) {
    ElMessage.warning('请先选择联系人')
    return
  }
  sending.value = true
  try {
    await request.post('/message/send', {
      toUserId: activeUserId.value,
      productId: contextProductId.value,
      content
    })
    inputContent.value = ''
    contextProductId.value = null
    contextProductName.value = ''
    await loadMessages()
    await loadConversations()
  } finally {
    sending.value = false
  }
}

async function initFromQuery() {
  const to = route.query.to
  const productId = route.query.productId
  if (to) {
    activeUserId.value = Number(to)
    if (productId) {
      contextProductId.value = Number(productId)
      // 拉取商品名称作为上下文
      try {
        const res = await request.get('/product/' + productId)
        contextProductName.value = res.data?.name || ''
        activeName.value = res.data?.merchantName || '商家'
      } catch (e) { /* ignore */ }
    }
    await loadMessages()
  }
}

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  await loadConversations()
  await initFromQuery()
  // 简单轮询：每 15 秒刷新当前会话
  pollTimer = setInterval(() => {
    if (activeUserId.value) loadMessages()
    loadConversations()
  }, 15000)
})

watch(() => route.query, async () => {
  await initFromQuery()
})

import { onBeforeUnmount } from 'vue'
onBeforeUnmount(() => { if (pollTimer) clearInterval(pollTimer) })
</script>

<style scoped>
.messages-container { max-width: 1200px; margin: 24px auto; padding: 0 16px; }
.msg-card { display: flex; height: calc(100vh - 160px); min-height: 500px; background: #fff; border-radius: 12px; box-shadow: 0 1px 6px rgba(0,0,0,0.05); overflow: hidden; }

.conv-list { width: 320px; border-right: 1px solid #e2e8f0; display: flex; flex-direction: column; background: #fafbfc; }
.conv-header { display: flex; align-items: center; justify-content: space-between; padding: 16px; border-bottom: 1px solid #e2e8f0; }
.conv-header h3 { margin: 0; font-size: 16px; color: #1e293b; }
.conv-item { display: flex; align-items: center; gap: 12px; padding: 12px 16px; cursor: pointer; border-bottom: 1px solid #f1f5f9; transition: background .2s; }
.conv-item:hover { background: #f1f5f9; }
.conv-item.active { background: #eff6ff; }
.conv-meta { flex: 1; min-width: 0; }
.conv-title { display: flex; align-items: center; gap: 6px; }
.conv-title .name { font-weight: 500; color: #1e293b; font-size: 14px; }
.conv-last { font-size: 12px; color: #64748b; margin-top: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.conv-side { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.conv-time { font-size: 11px; color: #94a3b8; }

.chat-panel { flex: 1; display: flex; flex-direction: column; }
.empty-state { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #94a3b8; gap: 12px; }
.chat-header { padding: 14px 20px; border-bottom: 1px solid #e2e8f0; display: flex; align-items: center; gap: 16px; }
.chat-title { font-size: 16px; font-weight: 500; color: #1e293b; }
.ctx-product { font-size: 12px; color: #64748b; }

.chat-body { flex: 1; overflow-y: auto; padding: 20px; background: #f8fafc; }
.msg-row { display: flex; gap: 10px; margin-bottom: 16px; align-items: flex-start; }
.msg-row.mine { flex-direction: row-reverse; }
.msg-bubble { max-width: 60%; background: #fff; padding: 10px 14px; border-radius: 8px; box-shadow: 0 1px 2px rgba(0,0,0,0.04); }
.msg-row.mine .msg-bubble { background: #1a56db; color: #fff; }
.msg-text { white-space: pre-wrap; word-break: break-word; line-height: 1.5; }
.msg-product { display: flex; align-items: center; gap: 6px; margin-top: 8px; padding: 6px; background: rgba(0,0,0,0.04); border-radius: 4px; font-size: 12px; }
.msg-row.mine .msg-product { background: rgba(255,255,255,0.15); }
.msg-product img { width: 24px; height: 24px; object-fit: cover; border-radius: 2px; }
.msg-time { font-size: 11px; color: #94a3b8; margin-top: 6px; text-align: right; }
.msg-row.mine .msg-time { color: #cbd5e1; }

.chat-input { border-top: 1px solid #e2e8f0; padding: 12px 16px; background: #fff; }
.input-actions { display: flex; justify-content: flex-end; margin-top: 8px; }
</style>
