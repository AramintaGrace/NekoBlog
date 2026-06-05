import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useUserStore = defineStore('user', () => {
  // 从localStorage恢复用户信息
  const savedUser = localStorage.getItem('user')
  const user = ref(savedUser ? JSON.parse(savedUser) : null)
  const token = ref(localStorage.getItem('token') || null)

  const isLoggedIn = computed(() => !!token.value)

  function setUser(userData) {
    user.value = userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }

  function setToken(tokenValue) {
    token.value = tokenValue
    if (tokenValue) {
      localStorage.setItem('token', tokenValue)
    } else {
      localStorage.removeItem('token')
    }
  }

  async function login(email, password) {
    const response = await api.post('/auth/login', { email, password })
    if (response.data.code === 200 && response.data.data) {
      setToken(response.data.data.token)
      setUser(response.data.data.user)
      console.log('登录成功，用户信息:', response.data.data.user)
      // 登录后刷新用户信息，确保获取最新的头像和昵称
      await refreshUserInfo()
      return response.data
    } else {
      throw new Error(response.data.message || '登录失败')
    }
  }

  async function refreshUserInfo() {
    if (!token.value) {
      return
    }
    try {
      const response = await api.get('/profile/user')
      if (response.data && response.data.code === 200 && response.data.data) {
        const updatedUser = response.data.data
        // 保留token，只更新用户信息
        setUser(updatedUser)
        console.log('用户信息已刷新:', updatedUser)
      }
    } catch (error) {
      console.error('刷新用户信息失败:', error)
      // 刷新失败不影响登录状态
    }
  }

  async function register(userData) {
    const response = await api.post('/auth/register', userData)
    return response.data
  }

  function logout() {
    user.value = null
    token.value = null
    localStorage.removeItem('user')
    localStorage.removeItem('token')
  }

  return {
    user,
    token,
    isLoggedIn,
    setUser,
    setToken,
    login,
    register,
    logout,
    refreshUserInfo
  }
})

