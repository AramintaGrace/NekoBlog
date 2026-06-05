<template>
  <div class="space-y-4 sm:space-y-6">
    <h2 class="text-lg sm:text-xl font-bold">首页管理</h2>

    <!-- 个人信息 -->
    <div class="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-100 dark:border-gray-700 p-4 sm:p-6">
      <h3 class="font-semibold mb-4">个人信息</h3>
      <el-form :model="form" label-width="80px" size="default" class="max-w-lg">
        <el-form-item label="头像">
          <div class="flex flex-col sm:flex-row items-start gap-4">
            <img :src="form.avatarUrl || '/default-avatar.png'" class="w-16 h-16 sm:w-20 sm:h-20 rounded-full object-cover border border-gray-200 dark:border-gray-600" />
            <div class="flex-1 w-full sm:w-auto">
              <FileUploader
                folder="avatars"
                accept="image/*"
                :max-size="2 * 1024 * 1024"
                :multiple="false"
                :show-upload-button="true"
                :hide-preview="true"
                :removable="false"
                @uploaded="onAvatarUploaded"
              />
            </div>
          </div>
        </el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.introduction" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="GitHub"><el-input v-model="form.githubUrl" placeholder="https://github.com/..." /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveProfile" :loading="saving">保存</el-button></el-form-item>
      </el-form>
    </div>

    <!-- 首页推荐管理 -->
    <div class="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-100 dark:border-gray-700 p-4 sm:p-6">
      <h3 class="font-semibold mb-4">首页推荐</h3>
      <el-tabs v-model="featuredTab">
        <el-tab-pane label="推荐文章" name="article">
          <FeaturedPicker type="article" :api-url="'/articles/admin/all'" />
        </el-tab-pane>
        <el-tab-pane label="推荐项目" name="project">
          <FeaturedPicker type="project" :api-url="'/projects/admin/all'" />
        </el-tab-pane>
        <el-tab-pane label="推荐文档" name="document">
          <FeaturedPicker type="document" :api-url="'/documents'" />
        </el-tab-pane>
        <el-tab-pane label="推荐导航" name="navigation">
          <FeaturedPicker type="navigation" :api-url="'/navigations'" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import FeaturedPicker from '@/components/admin/FeaturedPicker.vue'
import FileUploader from '@/components/FileUploader.vue'

const form = ref({ avatarUrl:'', nickname:'', introduction:'', githubUrl:'', email:'', location:'' })
const saving = ref(false)
const featuredTab = ref('article')

onMounted(async () => {
  try {
    const r = await api.get('/profile')
    if (r.data?.code === 200 && r.data.data) Object.assign(form.value, r.data.data)
  } catch {}
})

function onAvatarUploaded(fileObj) {
  if (fileObj?.url) {
    form.value.avatarUrl = fileObj.url
    ElMessage.success('头像上传成功')
  }
}

async function saveProfile() {
  saving.value = true
  try {
    await Promise.all([
      api.put('/profile', { avatarUrl: form.value.avatarUrl, introduction: form.value.introduction, githubUrl: form.value.githubUrl, email: form.value.email, location: form.value.location }),
      api.put('/profile/user', { nickname: form.value.nickname })
    ])
    ElMessage.success('保存成功')
  } catch { ElMessage.error('保存失败') }
  finally { saving.value = false }
}
</script>
