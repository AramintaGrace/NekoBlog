<template>
  <div class="flex items-center space-x-4" style="position: relative; z-index: 10;">
    <!-- 调试信息 -->
    <div v-if="false" class="text-xs text-gray-400">
      登录: {{ isLoggedIn }}, 角色: {{ userRole }}, 用户: {{ JSON.stringify(user) }}
    </div>
    
    <!-- 已登录且是管理员 - 显示管理后台按钮 -->
    <template v-if="isLoggedIn">
      <router-link 
        v-if="isAdmin" 
        to="/admin" 
        class="inline-flex items-center space-x-2 text-blue-500 hover:underline cursor-pointer px-3 py-2 rounded hover:bg-blue-50 transition-colors"
        style="pointer-events: auto; text-decoration: none;"
        @click="handleAdminClick"
      >
        <span>管理后台</span>
      </router-link>
      <router-link
        v-else
        to="/profile"
        class="inline-flex items-center space-x-2 text-gray-500 px-3 py-2 cursor-pointer hover:text-blue-500 transition-colors"
        style="text-decoration: none;"
      >
        <img 
          v-if="userAvatar" 
          :src="userAvatar" 
          alt="头像" 
          class="w-8 h-8 rounded-full object-cover"
        />
        <div v-else class="w-8 h-8 rounded-full bg-gray-300 flex items-center justify-center text-gray-600 text-sm">
          {{ userNickname.charAt(0).toUpperCase() || 'U' }}
        </div>
        <span>{{ userNickname || '用户' }}</span>
      </router-link>
    </template>
    
    <!-- 未登录 - 显示登录按钮 -->
    <a 
      v-else
      @click.prevent="handleLoginClick"
      class="inline-block text-blue-500 hover:underline cursor-pointer px-3 py-2 rounded hover:bg-blue-50 transition-colors"
      style="pointer-events: auto; text-decoration: none;"
    >
      登录
    </a>
  </div>
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 组件挂载时刷新用户信息
onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.refreshUserInfo()
  }
})

const isLoggedIn = computed(() => {
  const loggedIn = userStore.isLoggedIn
  console.log('UserMenu - isLoggedIn:', loggedIn)
  return loggedIn
})

const user = computed(() => {
  const u = userStore.user
  console.log('UserMenu - user对象:', u)
  console.log('UserMenu - user类型:', typeof u)
  return u
})

const userRole = computed(() => {
  const role = userStore.user?.role || ''
  console.log('UserMenu - 用户角色:', role, '类型:', typeof role)
  return role
})

const isAdmin = computed(() => {
  const role = userRole.value
  const admin = role === 'ADMIN' || role === 'admin'
  console.log('UserMenu - 是否为管理员:', admin, '角色值:', role)
  return admin
})

const userNickname = computed(() => {
  const nickname = userStore.user?.nickname || userStore.user?.username || '用户'  // username now stores email
  console.log('UserMenu - 用户昵称:', nickname)
  return nickname
})

const userAvatar = computed(() => {
  const avatar = userStore.user?.avatarUrl
  console.log('UserMenu - 用户头像:', avatar)
  return avatar
})

function handleAdminClick(e) {
  console.log('点击管理后台按钮')
  console.log('完整用户信息:', JSON.stringify(userStore.user, null, 2))
  console.log('用户角色:', userRole.value)
  console.log('是否为管理员:', isAdmin.value)
  
  if (!isAdmin.value) {
    ElMessage.warning('您没有管理员权限')
    return
  }
  
  router.push('/admin').then(() => {
    console.log('成功跳转到管理后台')
  }).catch(err => {
    console.error('路由跳转失败:', err)
    ElMessage.error('跳转失败，请重试')
  })
}


function handleLoginClick(e) {
  e?.preventDefault()
  console.log('点击登录按钮，准备跳转到登录页')
  router.push('/login').then(() => {
    console.log('成功跳转到登录页')
  }).catch(err => {
    console.error('路由跳转失败:', err)
    window.location.href = '/login'
  })
}
</script>

