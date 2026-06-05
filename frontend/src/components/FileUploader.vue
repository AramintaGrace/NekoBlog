<template>
  <div class="file-uploader space-y-3">
    <!-- Upload area / Drop zone -->
    <div
      :class="[
        'relative border-2 border-dashed rounded-xl p-4 sm:p-6 transition-all duration-200 cursor-pointer',
        isDragging
          ? 'border-blue-400 bg-blue-50 dark:bg-blue-900/20 scale-[1.01]'
          : isUploading
            ? 'border-gray-300 bg-gray-50 dark:border-gray-600 dark:bg-gray-800/50 pointer-events-none'
            : 'border-gray-300 dark:border-gray-600 hover:border-blue-300 hover:bg-blue-50/50 dark:hover:bg-gray-800/50'
      ]"
      @dragover.prevent="onDragOver"
      @dragleave.prevent="onDragLeave"
      @drop.prevent="onDrop"
      @click="triggerFileInput"
    >
      <!-- Hidden file input -->
      <input
        ref="fileInputRef"
        type="file"
        :accept="accept"
        :multiple="multiple"
        class="hidden"
        @change="onFileChange"
      />

      <div v-if="isUploading" class="flex flex-col items-center gap-3">
        <div class="w-10 h-10 border-4 border-blue-200 border-t-blue-500 rounded-full animate-spin"></div>
        <div class="w-full max-w-xs">
          <div class="flex justify-between text-xs text-gray-500 mb-1">
            <span>{{ uploadingFileName }}</span>
            <span>{{ uploadProgress }}%</span>
          </div>
          <div class="w-full h-2 bg-gray-200 dark:bg-gray-700 rounded-full overflow-hidden">
            <div
              class="h-full bg-gradient-to-r from-blue-400 to-blue-600 rounded-full transition-all duration-300"
              :style="{ width: uploadProgress + '%' }"
            ></div>
          </div>
        </div>
        <span class="text-xs text-gray-400">上传中...</span>
      </div>

      <div v-else class="flex flex-col items-center gap-2 text-center">
        <!-- Icon -->
        <div class="w-12 h-12 rounded-full bg-blue-100 dark:bg-blue-900/40 flex items-center justify-center">
          <svg class="w-6 h-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
          </svg>
        </div>
        <!-- Text -->
        <div>
          <p class="text-sm font-medium text-gray-700 dark:text-gray-300">
            拖拽文件到此处，或<span class="text-blue-500">点击选择</span>
          </p>
          <p class="text-xs text-gray-400 dark:text-gray-500 mt-1">
            {{ acceptLabel }} · 最大 {{ maxSizeText }}
          </p>
        </div>
      </div>
    </div>

    <!-- File list / Preview area -->
    <div v-if="files.length > 0 && !hidePreview" class="space-y-2">
      <div
        v-for="(file, idx) in files"
        :key="idx"
        :class="[
          'flex items-center gap-3 p-3 rounded-lg border transition-colors',
          file.error
            ? 'bg-red-50 border-red-200 dark:bg-red-900/20 dark:border-red-800'
            : file.url
              ? 'bg-green-50 border-green-200 dark:bg-green-900/20 dark:border-green-800'
              : 'bg-gray-50 border-gray-200 dark:bg-gray-800 dark:border-gray-700'
        ]"
      >
        <!-- Image preview -->
        <div v-if="isImageFile(file)" class="flex-shrink-0">
          <img
            :src="file.previewUrl || file.url"
            :alt="file.name"
            class="w-10 h-10 sm:w-12 sm:h-12 rounded-lg object-cover border dark:border-gray-600"
          />
        </div>
        <!-- File icon -->
        <div v-else class="flex-shrink-0 w-10 h-10 sm:w-12 sm:h-12 rounded-lg bg-gray-200 dark:bg-gray-700 flex items-center justify-center">
          <svg class="w-5 h-5 sm:w-6 sm:h-6 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
        </div>
        <!-- File info -->
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-gray-700 dark:text-gray-300 truncate">{{ file.name }}</p>
          <p class="text-xs text-gray-400 dark:text-gray-500">{{ formatSize(file.size) }}</p>
          <p v-if="file.error" class="text-xs text-red-500 mt-1">{{ file.error }}</p>
          <p v-if="file.url" class="text-xs text-green-500 mt-1">上传成功</p>
        </div>
        <!-- Actions -->
        <div class="flex-shrink-0 flex items-center gap-1">
          <button
            v-if="file.url && !file.error"
            class="p-1.5 text-gray-400 hover:text-blue-500 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
            title="复制链接"
            @click.stop="copyUrl(file.url)"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M8 5H6a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2v-1M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 012-2h2a2 2 0 012 2m0 0h2a2 2 0 012 2v3m2 4H10m0 0l3-3m-3 3l3 3" />
            </svg>
          </button>
          <button
            v-if="!file.url && !file.error"
            class="p-1.5 text-gray-400 hover:text-red-500 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
            title="移除"
            @click.stop="removeFile(idx)"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
          <button
            v-if="file.url && removable"
            class="p-1.5 text-gray-400 hover:text-red-500 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors"
            title="删除"
            @click.stop="removeUploadedFile(idx)"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Upload button area (for non-drag use cases) -->
    <div v-if="showUploadButton && files.length === 0" class="flex justify-center sm:justify-start">
      <button
        class="px-4 py-2 bg-blue-500 hover:bg-blue-600 text-white text-sm font-medium rounded-lg transition-colors flex items-center gap-2"
        @click.stop="triggerFileInput"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
            d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
        </svg>
        选择文件
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import api from '@/utils/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const props = defineProps({
  folder: { type: String, default: 'images' },
  accept: { type: String, default: 'image/*' },
  multiple: { type: Boolean, default: true },
  maxSize: { type: Number, default: 10 * 1024 * 1024 }, // 10MB default
  hidePreview: { type: Boolean, default: false },
  showUploadButton: { type: Boolean, default: false },
  removable: { type: Boolean, default: true },
  modelValue: { type: Array, default: () => [] },
  currentUrl: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'uploaded', 'removed'])

const userStore = useUserStore()
const fileInputRef = ref(null)
const isDragging = ref(false)
const isUploading = ref(false)
const uploadingFileName = ref('')
const uploadProgress = ref(0)
const files = ref([])

const acceptLabel = computed(() => {
  if (props.accept === 'image/*') return '支持 JPG、PNG、GIF、WebP'
  if (props.accept === '.pdf,.doc,.docx,.xls,.xlsx,.txt,.md') return '支持文档及文本文件'
  if (props.accept === '*') return '支持所有文件类型'
  return '支持所选文件类型'
})

const maxSizeText = computed(() => {
  const mb = props.maxSize / 1024 / 1024
  return mb >= 1 ? mb + 'MB' : (props.maxSize / 1024) + 'KB'
})

function isImageFile(file) {
  if (file.type) return file.type.startsWith('image/')
  if (file.name) return /\.(jpg|jpeg|png|gif|webp|bmp|svg)$/i.test(file.name)
  return false
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

function triggerFileInput() {
  if (!isUploading.value) fileInputRef.value?.click()
}

function onDragOver() { isDragging.value = true }
function onDragLeave() { isDragging.value = false }

function onDrop(e) {
  isDragging.value = false
  const droppedFiles = e.dataTransfer?.files
  if (droppedFiles?.length) handleFiles(droppedFiles)
}

function onFileChange(e) {
  const selectedFiles = e.target.files
  if (selectedFiles?.length) handleFiles(selectedFiles)
  e.target.value = ''
}

async function handleFiles(fileList) {
  const validFiles = []
  for (const f of fileList) {
    if (f.size > props.maxSize) {
      files.value.push({ name: f.name, size: f.size, type: f.type, previewUrl: null, url: null, error: `文件大小超过 ${maxSizeText.value} 限制` })
    } else {
      validFiles.push(f)
    }
  }

  for (const f of validFiles) {
    const previewUrl = isImageFile(f) ? URL.createObjectURL(f) : null
    const fileEntry = { name: f.name, size: f.size, type: f.type, previewUrl, url: null, error: null, raw: f }
    files.value.push(fileEntry)
    await uploadFile(f, fileEntry)
  }
}

async function uploadFile(file, fileEntry) {
  isUploading.value = true
  uploadingFileName.value = file.name
  uploadProgress.value = 0

  const formData = new FormData()
  formData.append('file', file)
  formData.append('folder', props.folder)

  try {
    const response = await api.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (e) => {
        if (e.total) uploadProgress.value = Math.round((e.loaded / e.total) * 100)
      }
    })

    if (response.data?.code === 200 && response.data?.data) {
      fileEntry.url = response.data.data.url
      fileEntry.dbId = response.data.data.id
      fileEntry.error = null
      emit('uploaded', response.data.data)
    } else {
      fileEntry.error = response.data?.message || '上传失败'
    }
  } catch (err) {
    fileEntry.error = err.response?.data?.message || '上传失败，请重试'
  } finally {
    isUploading.value = false
    uploadingFileName.value = ''
    uploadProgress.value = 0
  }
}

function removeFile(idx) {
  const removed = files.value.splice(idx, 1)[0]
  if (removed?.previewUrl) URL.revokeObjectURL(removed.previewUrl)
}

async function removeUploadedFile(idx) {
  const file = files.value[idx]
  if (file?.dbId) {
    try {
      await api.delete(`/files/${file.dbId}`)
      ElMessage.success('文件已删除')
    } catch {
      ElMessage.error('删除失败')
    }
  }
  removeFile(idx)
  emit('removed', file)
}

async function copyUrl(url) {
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  } catch {
    // Fallback
    const input = document.createElement('input')
    input.value = url
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制')
  }
}

// Reset
function reset() {
  files.value.forEach(f => { if (f.previewUrl) URL.revokeObjectURL(f.previewUrl) })
  files.value = []
}

defineExpose({ reset, files })
</script>

<style scoped>
.file-uploader {
  max-width: 100%;
}
</style>
