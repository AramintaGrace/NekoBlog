<template>
  <div class="space-y-6 max-w-lg">
    <h2 class="text-xl font-bold">系统设置</h2>

    <div class="bg-white rounded-lg shadow-sm border border-gray-100 p-6">
      <h3 class="font-semibold mb-4">修改邮箱</h3>
      <el-form :model="emailForm" label-width="80px" size="default">
        <el-form-item label="当前邮箱"><el-input :model-value="currentEmail" disabled /></el-form-item>
        <el-form-item label="新邮箱"><el-input v-model="emailForm.email" placeholder="请输入新邮箱" /></el-form-item>
        <el-form-item><el-button type="primary" @click="saveEmail" :loading="emailSaving">保存</el-button></el-form-item>
      </el-form>
    </div>

    <div class="bg-white rounded-lg shadow-sm border border-gray-100 p-6">
      <h3 class="font-semibold mb-4">修改密码</h3>
      <el-form :model="passwordForm" label-width="100px" size="default">
        <el-form-item label="原密码"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
        <el-form-item label="确认密码"><el-input v-model="passwordForm.confirmPassword" type="password" show-password /></el-form-item>
        <el-form-item><el-button type="primary" @click="savePassword" :loading="pwSaving">修改密码</el-button></el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const currentEmail = ref('')
const emailForm = ref({ email: '' })
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const emailSaving = ref(false)
const pwSaving = ref(false)

onMounted(async () => {
  try {
    const r = await api.get('/profile/user')
    if (r.data?.code === 200) {
      currentEmail.value = r.data.data.username || ''
      emailForm.value.email = r.data.data.username || ''
    }
  } catch {}
})

async function saveEmail() {
  if (!emailForm.value.email) { ElMessage.warning('请输入邮箱'); return }
  emailSaving.value = true
  try {
    await api.put('/profile/user', { username: emailForm.value.email })
    currentEmail.value = emailForm.value.email
    ElMessage.success('邮箱已更新，请使用新邮箱重新登录')
  } catch { ElMessage.error('更新失败') }
  finally { emailSaving.value = false }
}

async function savePassword() {
  if (!passwordForm.value.oldPassword) { ElMessage.warning('请输入原密码'); return }
  if (!passwordForm.value.newPassword || passwordForm.value.newPassword.length < 8) { ElMessage.warning('新密码至少8位'); return }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) { ElMessage.warning('两次密码不一致'); return }
  pwSaving.value = true
  try {
    await api.post('/auth/change-password', {
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码已修改')
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  }
  finally { pwSaving.value = false }
}
</script>
