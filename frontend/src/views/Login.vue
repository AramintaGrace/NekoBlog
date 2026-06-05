<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black flex items-center justify-center transition-colors">
    <div class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 w-full max-w-md transition-colors">
      <h1 class="text-3xl font-bold mb-8 text-center dark:text-white">登录</h1>
      <el-form :model="form" label-width="80px" @submit.prevent="handleLogin">
        <el-form-item label="邮箱">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱"
            @keyup.enter="handleLogin"
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码"
            show-password
            @keyup.enter="handleLogin"
            :disabled="loading"
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleLogin" 
            class="w-full"
            :loading="loading"
            :disabled="loading || !form.email || !form.password"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  email: '',
  password: ''
})

const loading = ref(false)

async function handleLogin() {
  // 验证输入
  if (!form.value.email || !form.value.password) {
    ElMessage.warning('请输入邮箱和密码')
    return
  }

  // 防止重复提交
  if (loading.value) {
    return
  }

  loading.value = true
  
  try {
    console.log('开始登录，邮箱:', form.value.email)
    const result = await userStore.login(form.value.email, form.value.password)
    console.log('登录结果:', result)
    
    ElMessage.success('登录成功')
    
    // 等待一下让消息显示
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 根据用户角色跳转
    if (userStore.user?.role === 'ADMIN') {
      router.push('/admin').catch(err => {
        console.error('跳转失败:', err)
        router.push('/')
      })
    } else {
      router.push('/').catch(err => {
        console.error('跳转失败:', err)
      })
    }
  } catch (error) {
    console.error('登录错误:', error)
    const errorMessage = error.response?.data?.message || error.message || '登录失败，请检查用户名和密码'
    ElMessage.error('登录失败: ' + errorMessage)
  } finally {
    loading.value = false
  }
}
</script>

