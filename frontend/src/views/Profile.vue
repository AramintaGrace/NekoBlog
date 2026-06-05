<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black transition-colors">
    <div class="px-6 py-6">
      <h1 class="text-3xl font-bold mb-6 dark:text-white">我的信息</h1>
      
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-card>
            <el-form :model="userForm" label-width="120px" style="max-width: 600px;">
              <el-form-item label="邮箱">
                <el-input v-model="userForm.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="userForm.nickname" />
              </el-form-item>
              <el-form-item label="头像">
                <div style="display: flex; align-items: center; gap: 10px;">
                  <el-upload
                    :action="`${api.defaults.baseURL}/files/upload`"
                    :headers="uploadHeaders"
                    :data="{ folder: 'avatars' }"
                    :show-file-list="false"
                    :on-success="handleAvatarSuccess"
                    :on-error="handleAvatarError"
                    :before-upload="beforeAvatarUpload"
                    accept="image/*"
                  >
                    <el-button type="primary">上传头像</el-button>
                  </el-upload>
                  <div v-if="userForm.avatarUrl" style="display: flex; align-items: center; gap: 10px;">
                    <img :src="userForm.avatarUrl" alt="头像" style="width: 80px; height: 80px; border-radius: 50%; object-fit: cover;" />
                    <el-button type="danger" size="small" @click="removeAvatar">删除头像</el-button>
                  </div>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-tab-pane>
        
        <!-- 个人简介 -->
        <el-tab-pane label="个人简介" name="profile">
          <el-card>
            <el-form :model="profileForm" label-width="120px" style="max-width: 600px;">
              <el-form-item label="个人简介">
                <el-input v-model="profileForm.introduction" type="textarea" :rows="5" placeholder="介绍一下自己..." />
              </el-form-item>
              <el-form-item label="GitHub">
                <el-input v-model="profileForm.githubUrl" placeholder="https://github.com/yourname" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" placeholder="your@email.com" />
              </el-form-item>
              <el-form-item label="位置">
                <el-input v-model="profileForm.location" placeholder="例如：北京" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile" :loading="saving">保存</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const activeTab = ref('basic')
const saving = ref(false)

const userForm = ref({
  username: '',
  nickname: '',
  avatarUrl: ''
})

const profileForm = ref({
  introduction: '',
  githubUrl: '',
  email: '',
  location: ''
})

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  // 先刷新用户信息，确保获取最新数据
  await userStore.refreshUserInfo()
  loadUserInfo()
  loadProfile()
})

async function loadUserInfo() {
  try {
    const response = await api.get('/profile/user')
    if (response.data && response.data.data) {
      const user = response.data.data
      userForm.value = {
        username: user.username || '',
        nickname: user.nickname || '',
        avatarUrl: user.avatarUrl || ''
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败: ' + (error.response?.data?.message || error.message))
  }
}

async function loadProfile() {
  try {
    const response = await api.get('/profile')
    if (response.data && response.data.data) {
      const profile = response.data.data
      profileForm.value = {
        introduction: profile.introduction || '',
        githubUrl: profile.githubUrl || '',
        email: profile.email || '',
        location: profile.location || ''
      }
    }
  } catch (error) {
    console.error('加载个人信息失败:', error)
    ElMessage.error('加载个人信息失败: ' + (error.response?.data?.message || error.message))
  }
}

async function saveUserInfo() {
  saving.value = true
  try {
    const response = await api.put('/profile/user', userForm.value)
    if (response.data && response.data.code === 200) {
      ElMessage.success('保存成功')
      // 刷新用户信息，确保获取最新的数据
      await userStore.refreshUserInfo()
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存用户信息失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const response = await api.put('/profile', profileForm.value)
    if (response.data && response.data.code === 200) {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存个人信息失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

async function handleAvatarSuccess(response) {
  console.log('头像上传响应:', response)
  if (response && response.data) {
    const fileObject = response.data.data || response.data
    if (fileObject && fileObject.url) {
      userForm.value.avatarUrl = fileObject.url
      ElMessage.success('头像上传成功')
      // 立即保存头像URL到用户信息
      try {
        await api.put('/profile/user', {
          ...userForm.value,
          avatarUrl: fileObject.url
        })
        // 刷新用户信息
        await userStore.refreshUserInfo()
      } catch (error) {
        console.error('保存头像URL失败:', error)
      }
    } else {
      console.error('响应数据格式错误:', response)
      ElMessage.error('头像上传失败：响应数据格式错误')
    }
  } else {
    console.error('响应数据为空:', response)
    ElMessage.error('头像上传失败：响应数据为空')
  }
}

function handleAvatarError(error) {
  console.error('头像上传失败:', error)
  ElMessage.error('头像上传失败: ' + (error.response?.data?.message || error.message))
}

function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

function removeAvatar() {
  userForm.value.avatarUrl = ''
  ElMessage.success('头像已删除')
}
</script>

