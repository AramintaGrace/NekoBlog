<template>
  <div>
    <h2 class="text-lg sm:text-xl font-semibold mb-4">个人信息</h2>

    <el-tabs v-model="activeTab">
      <!-- 基本信息 -->
      <el-tab-pane label="基本信息" name="basic">
        <el-form :model="userForm" label-width="80px" class="max-w-lg">
          <el-form-item label="邮箱">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="userForm.nickname" />
          </el-form-item>
          <el-form-item label="头像">
            <div class="flex flex-col sm:flex-row items-start sm:items-center gap-4">
              <div v-if="userForm.avatarUrl" class="flex items-center gap-3">
                <img :src="userForm.avatarUrl" alt="头像" class="w-16 h-16 sm:w-20 sm:h-20 rounded-full object-cover border border-gray-200 dark:border-gray-600" />
                <el-button type="danger" size="small" @click="removeAvatar">删除头像</el-button>
              </div>
              <div class="flex-1 w-full sm:w-auto">
                <FileUploader
                  folder="avatars"
                  accept="image/*"
                  :max-size="2 * 1024 * 1024"
                  :multiple="false"
                  :show-upload-button="true"
                  :hide-preview="true"
                  :removable="false"
                  @uploaded="handleAvatarUploaded"
                />
              </div>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 个人简介 -->
      <el-tab-pane label="个人简介" name="profile">
        <el-form :model="profileForm" label-width="80px" class="max-w-lg">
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
      </el-tab-pane>

      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <el-form :model="passwordForm" label-width="80px" class="max-w-lg" :rules="passwordRules" ref="passwordFormRef">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="changePassword" :loading="changingPassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import FileUploader from '@/components/FileUploader.vue'

const userStore = useUserStore()
const activeTab = ref('basic')
const saving = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref(null)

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

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => { loadUserInfo(); loadProfile() })

async function loadUserInfo() {
  try {
    const response = await api.get('/profile/user')
    if (response.data?.data) {
      const user = response.data.data
      userForm.value = {
        username: user.username || '',
        nickname: user.nickname || '',
        avatarUrl: user.avatarUrl || ''
      }
    }
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

async function loadProfile() {
  try {
    const response = await api.get('/profile')
    if (response.data?.data) {
      const profile = response.data.data
      profileForm.value = {
        introduction: profile.introduction || '',
        githubUrl: profile.githubUrl || '',
        email: profile.email || '',
        location: profile.location || ''
      }
    }
  } catch (error) {
    ElMessage.error('加载个人信息失败')
  }
}

function handleAvatarUploaded(fileObj) {
  if (fileObj?.url) {
    userForm.value.avatarUrl = fileObj.url
    ElMessage.success('头像上传成功')
  }
}

async function saveUserInfo() {
  saving.value = true
  try {
    const response = await api.put('/profile/user', userForm.value)
    if (response.data?.code === 200) {
      ElMessage.success('保存成功')
      if (userStore.user) {
        userStore.user.nickname = userForm.value.nickname
        userStore.user.avatarUrl = userForm.value.avatarUrl
        userStore.setUser(userStore.user)
      }
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

async function saveProfile() {
  saving.value = true
  try {
    const response = await api.put('/profile', profileForm.value)
    if (response.data?.code === 200) {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

function removeAvatar() {
  userForm.value.avatarUrl = ''
  ElMessage.success('头像已删除')
}

async function changePassword() {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    changingPassword.value = true
    try {
      const response = await api.post('/auth/change-password', {
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
      if (response.data?.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
        setTimeout(() => { userStore.logout(); window.location.href = '/login' }, 1500)
      } else {
        ElMessage.error(response.data?.message || '密码修改失败')
      }
    } catch (error) {
      ElMessage.error('修改密码失败: ' + (error.response?.data?.message || error.message))
    } finally {
      changingPassword.value = false
    }
  })
}
</script>
