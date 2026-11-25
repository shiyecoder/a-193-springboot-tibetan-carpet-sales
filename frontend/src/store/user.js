/**
 * Pinia用户状态管理
 * 使用 sessionStorage 存储登录信息：浏览器关闭后自动失效，需重新登录
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const STORAGE_KEY = 'user'

// 从 sessionStorage 读取（关闭浏览器即失效）
function loadUser() {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  // 从sessionStorage读取用户信息
  const user = ref(loadUser())

  // 计算属性
  const isLoggedIn = computed(() => !!user.value)
  const userId = computed(() => user.value?.id)
  const username = computed(() => user.value?.username)
  const nickname = computed(() => user.value?.nickname || user.value?.username)
  const role = computed(() => user.value?.role)
  const isAdmin = computed(() => user.value?.role === 0)
  const isMerchant = computed(() => user.value?.role === 1)
  const isConsumer = computed(() => user.value?.role === 2)

  // 登录 - 保存用户信息
  function login(userData) {
    user.value = userData
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(userData))
  }

  // 退出登录
  function logout() {
    user.value = null
    sessionStorage.removeItem(STORAGE_KEY)
    localStorage.removeItem(STORAGE_KEY) // 清理历史残留
  }

  // 更新用户信息（保留原有 token，避免被 /user/info 返回的 null 覆盖）
  function updateInfo(info) {
    const safeInfo = { ...(info || {}) }
    if (safeInfo.token === null || safeInfo.token === undefined || safeInfo.token === '') {
      delete safeInfo.token
    }
    user.value = { ...user.value, ...safeInfo }
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(user.value))
  }

  return {
    user, isLoggedIn, userId, username, nickname, role,
    isAdmin, isMerchant, isConsumer,
    login, logout, updateInfo
  }
})
