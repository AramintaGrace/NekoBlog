<template>
  <div class="space-y-4 sm:space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
      <div>
        <h2 class="text-lg sm:text-xl font-bold text-gray-800 dark:text-gray-200">文件管理</h2>
        <p class="text-xs sm:text-sm text-gray-500 dark:text-gray-400 mt-1">管理已上传到 MinIO 的所有文件</p>
      </div>
      <div class="flex items-center gap-2">
        <button
          class="px-3 py-1.5 sm:px-4 sm:py-2 bg-blue-500 hover:bg-blue-600 text-white text-xs sm:text-sm font-medium rounded-lg transition-colors flex items-center gap-1.5"
          @click="showUploader = !showUploader"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
          </svg>
          {{ showUploader ? '收起上传' : '上传文件' }}
        </button>
      </div>
    </div>

    <!-- Uploader Panel -->
    <div
      v-if="showUploader"
      class="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 p-4 sm:p-6 transition-all"
    >
      <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 mb-4">
        <h3 class="font-semibold text-gray-700 dark:text-gray-300">上传新文件</h3>
        <div class="flex items-center gap-2">
          <select
            v-model="uploadFolder"
            class="text-xs sm:text-sm px-3 py-1.5 rounded-lg border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-700 text-gray-700 dark:text-gray-300 focus:ring-2 focus:ring-blue-400 outline-none"
          >
            <option value="images">📷 图片 (images)</option>
            <option value="covers">🖼️ 封面 (covers)</option>
            <option value="avatars">👤 头像 (avatars)</option>
            <option value="markdown">📝 Markdown</option>
            <option value="files">📁 文件 (files)</option>
          </select>
        </div>
      </div>
      <FileUploader
        ref="uploaderRef"
        :folder="uploadFolder"
        :accept="uploadFolder === 'markdown' ? '.md,.markdown,.txt' : 'image/*'"
        :max-size="uploadFolder === 'markdown' ? 5 * 1024 * 1024 : 10 * 1024 * 1024"
        :show-upload-button="true"
        :hide-preview="false"
        @uploaded="onFileUploaded"
      />
    </div>

    <!-- Filters -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
      <div class="flex flex-wrap items-center gap-2">
        <button
          v-for="f in folderFilters"
          :key="f.value"
          :class="[
            'px-3 py-1.5 text-xs sm:text-sm rounded-lg font-medium transition-colors',
            activeFolder === f.value
              ? 'bg-blue-500 text-white'
              : 'bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-400 border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700'
          ]"
          @click="activeFolder = f.value; page = 1; loadFiles()"
        >
          {{ f.label }}
        </button>
      </div>
      <button
        class="text-xs sm:text-sm text-blue-500 hover:text-blue-600 flex items-center gap-1"
        @click="loadFiles"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
        </svg>
        刷新
      </button>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="flex justify-center py-12">
      <div class="w-8 h-8 border-4 border-blue-200 border-t-blue-500 rounded-full animate-spin"></div>
    </div>

    <!-- File grid / list -->
    <div v-else-if="files.length > 0">
      <!-- Desktop: grid -->
      <div class="hidden sm:grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-3">
        <div
          v-for="file in files"
          :key="file.id"
          class="group bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden hover:shadow-lg hover:border-blue-300 dark:hover:border-blue-600 transition-all"
        >
          <!-- Image preview -->
          <div v-if="isImage(file)" class="relative aspect-video bg-gray-100 dark:bg-gray-700 overflow-hidden">
            <img :src="file.url" :alt="file.fileName" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" loading="lazy" />
            <div class="absolute inset-0 bg-black/0 group-hover:bg-black/20 transition-colors flex items-center justify-center">
              <a :href="file.url" target="_blank" class="opacity-0 group-hover:opacity-100 px-3 py-1.5 bg-white/90 text-gray-800 text-xs rounded-lg font-medium transition-all shadow-lg">
                查看原图
              </a>
            </div>
          </div>
          <!-- File icon preview -->
          <div v-else class="aspect-video bg-gray-50 dark:bg-gray-700/50 flex items-center justify-center">
            <svg class="w-10 h-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
          <!-- Info -->
          <div class="p-3">
            <p class="text-sm font-medium text-gray-700 dark:text-gray-300 truncate" :title="file.fileName">{{ file.fileName }}</p>
            <p class="text-xs text-gray-400 dark:text-gray-500 mt-1">{{ formatSize(file.fileSize) }} · {{ formatTime(file.createdAt) }}</p>
          </div>
          <!-- Actions -->
          <div class="px-3 pb-3 flex items-center justify-between">
            <span :class="[
              'text-xs px-2 py-0.5 rounded-full font-medium',
              file.fileType?.startsWith('image/') ? 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' :
              file.fileType === 'text/markdown' ? 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400' :
              'bg-gray-100 text-gray-600 dark:bg-gray-700 dark:text-gray-400'
            ]">{{ fileTypeLabel(file) }}</span>
            <div class="flex items-center gap-1">
              <button class="p-1.5 text-gray-400 hover:text-blue-500 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors" title="复制链接" @click="copyUrl(file.url)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1" />
                </svg>
              </button>
              <button class="p-1.5 text-gray-400 hover:text-red-500 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors" title="删除" @click="confirmDelete(file)">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Mobile: list view -->
      <div class="sm:hidden space-y-2">
        <div
          v-for="file in files"
          :key="file.id"
          class="flex items-center gap-3 p-3 bg-white dark:bg-gray-800 rounded-lg border border-gray-200 dark:border-gray-700"
        >
          <div v-if="isImage(file)" class="flex-shrink-0 w-14 h-14 rounded-lg overflow-hidden bg-gray-100">
            <img :src="file.url" :alt="file.fileName" class="w-full h-full object-cover" loading="lazy" />
          </div>
          <div v-else class="flex-shrink-0 w-14 h-14 rounded-lg bg-gray-100 dark:bg-gray-700 flex items-center justify-center">
            <svg class="w-6 h-6 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-medium text-gray-700 dark:text-gray-300 truncate">{{ file.fileName }}</p>
            <p class="text-xs text-gray-400 dark:text-gray-500">{{ formatSize(file.fileSize) }}</p>
          </div>
          <button class="p-2 text-gray-400 hover:text-red-500 transition-colors" @click="confirmDelete(file)">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
            </svg>
          </button>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="total > size" class="flex justify-center mt-6">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next"
          small
          @current-change="loadFiles"
        />
      </div>
    </div>

    <!-- Empty state -->
    <div v-else class="flex flex-col items-center justify-center py-16 text-gray-400 dark:text-gray-500">
      <svg class="w-16 h-16 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z" />
      </svg>
      <p class="text-sm font-medium">还没有文件</p>
      <p class="text-xs mt-1">点击"上传文件"开始上传到 MinIO</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import FileUploader from '@/components/FileUploader.vue'

const files = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const showUploader = ref(false)
const uploadFolder = ref('images')
const activeFolder = ref('all')
const uploaderRef = ref(null)

const folderFilters = [
  { label: '全部', value: 'all' },
  { label: '📷 图片', value: 'images' },
  { label: '🖼️ 封面', value: 'covers' },
  { label: '👤 头像', value: 'avatars' },
  { label: '📝 Markdown', value: 'markdown' },
  { label: '📁 文件', value: 'files' }
]

onMounted(() => loadFiles())

async function loadFiles() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (activeFolder.value !== 'all') params.folder = activeFolder.value

    const res = await api.get('/files', { params })
    if (res.data?.code === 200 && res.data?.data) {
      files.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载文件列表失败')
  } finally {
    loading.value = false
  }
}

function isImage(file) {
  return file.fileType?.startsWith('image/')
}

function fileTypeLabel(file) {
  if (file.fileType?.startsWith('image/')) return '图片'
  if (file.fileType === 'text/markdown') return 'Markdown'
  if (file.fileType?.startsWith('text/')) return '文本'
  return '文件'
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

function formatTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now - d
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return d.toLocaleDateString('zh-CN')
}

async function copyUrl(url) {
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  } catch {
    const input = document.createElement('input')
    input.value = url
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制')
  }
}

async function confirmDelete(file) {
  try {
    await ElMessageBox.confirm(`确定删除 ${file.fileName}？`, '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch { return }

  try {
    await api.delete(`/files/${file.id}`)
    ElMessage.success('文件已删除')
    loadFiles()
  } catch {
    ElMessage.error('删除失败')
  }
}

function onFileUploaded() {
  loadFiles()
  uploadFolder.value = 'images'
}
</script>
