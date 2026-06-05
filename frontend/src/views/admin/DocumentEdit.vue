<template>
  <div>
    <h2 class="text-xl font-semibold mb-4">{{ documentId ? '编辑文档' : '新建文档' }}</h2>
    
    <el-form :model="form" label-width="100px">
      <el-form-item label="标题" required>
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.categoryId" clearable placeholder="可不选">
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        <div class="text-xs text-gray-400 mt-1">可选，不选则无分类</div>
      </el-form-item>
      <el-form-item label="上传Markdown">
        <div style="display: flex; align-items: center; gap: 10px;">
          <el-upload
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleFileChange"
            accept=".md,.markdown"
            :limit="1"
          >
            <el-button type="primary">选择Markdown文件</el-button>
          </el-upload>
          <span v-if="uploadedFileName" class="text-sm text-gray-500">
            已选择: {{ uploadedFileName }}
          </span>
        </div>
        <div class="text-xs text-gray-400 mt-1">
          支持 .md 和 .markdown 格式文件
        </div>
      </el-form-item>
      <el-form-item label="内容">
        <div id="vditor" style="height: 500px;"></div>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :label="0">草稿</el-radio>
          <el-radio :label="1">已发布</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sortOrder" :min="0" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveDocument" :loading="saving">保存</el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const documentId = ref(route.params.id)
const vditor = ref(null)
const categories = ref([])
const saving = ref(false)
const uploadedFileName = ref('')

const form = ref({
  title: '',
  categoryId: null,
  content: '',
  status: 0,
  sortOrder: 0,
  markdownUrl: ''
})

onMounted(async () => {
  await loadCategories()
  
  // 获取上传 headers
  const userStore = useUserStore()
  const headers = {
    Authorization: `Bearer ${userStore.token}`
  }
  
  vditor.value = new Vditor('vditor', {
    height: 500,
    toolbarConfig: {
      pin: true
    },
    cache: {
      enable: false
    },
    upload: {
      url: `${api.defaults.baseURL}/files/upload`,
      headers: headers,
      fieldName: 'file',
      max: 10 * 1024 * 1024, // 10MB
      linkToImgUrl: `${api.defaults.baseURL}/files/upload`,
      linkToImgHeaders: headers,
      format: (files, responseText) => {
        // 解析后端响应
        const response = JSON.parse(responseText)
        if (response.code === 200 && response.data && response.data.url) {
          // 转换为 Vditor 期望的格式
          const fileName = files[0]?.name || 'image'
          return JSON.stringify({
            msg: '',
            code: 0,
            data: {
              errFiles: [],
              succMap: {
                [fileName]: response.data.url
              }
            }
          })
        }
        // 如果格式不对，返回错误格式
        return JSON.stringify({
          msg: response.message || '上传失败',
          code: 1,
          data: {
            errFiles: files.map(f => f.name),
            succMap: {}
          }
        })
      }
    }
  })
  
  if (documentId.value) {
    await loadDocument()
  }
})

onUnmounted(() => {
  if (vditor.value) {
    vditor.value.destroy()
  }
})

async function loadCategories() {
  try {
    const response = await api.get('/doc-categories')
    if (response.data?.code === 200) categories.value = response.data.data || []
  } catch (e) { console.error('加载分类失败:', e) }
}

async function loadDocument() {
  try {
    const response = await api.get(`/documents/${documentId.value}`)
    if (response.data && response.data.code === 200 && response.data.data) {
      const doc = response.data.data
      form.value = {
        title: doc.title || '',
        categoryId: doc.categoryId,
        content: doc.content || '',
        status: doc.status !== undefined ? doc.status : 0,
        sortOrder: doc.sortOrder || 0,
        markdownUrl: doc.markdownUrl || '',
      }
      // Load document tags
      try {
        const tagRes = await api.get(`/document-tags/document/${documentId.value}`)
      } catch (e) { console.error('加载文档标签失败:', e) }
      if (vditor.value) {
        vditor.value.setValue(doc.content || '')
      }
    }
  } catch (error) {
    console.error('加载文档失败:', error)
    ElMessage.error('加载文档失败: ' + (error.response?.data?.message || error.message))
  }
}

function handleFileChange(file) {
  const fileObj = file.raw
  if (!fileObj) {
    return
  }

  // 检查文件类型
  if (!fileObj.name.endsWith('.md') && !fileObj.name.endsWith('.markdown')) {
    ElMessage.error('请选择Markdown文件（.md 或 .markdown）')
    return
  }

  uploadedFileName.value = fileObj.name

  // 读取文件内容
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const content = e.target.result
      
      // 如果标题为空，尝试从文件名提取标题
      if (!form.value.title || form.value.title.trim() === '') {
        const fileNameWithoutExt = fileObj.name.replace(/\.(md|markdown)$/i, '')
        form.value.title = fileNameWithoutExt
      }
      
      // 将内容设置到编辑器
      if (vditor.value) {
        vditor.value.setValue(content)
      } else {
        // 如果编辑器还没初始化，保存到form中
        form.value.content = content
      }
      
      ElMessage.success('文件读取成功')
    } catch (error) {
      console.error('读取文件失败:', error)
      ElMessage.error('读取文件失败: ' + error.message)
    }
  }
  
  reader.onerror = () => {
    ElMessage.error('文件读取失败')
  }
  
  reader.readAsText(fileObj, 'UTF-8')
}

async function saveDocument() {
  if (!form.value.title || !form.value.title.trim()) {
    ElMessage.warning('请输入文档标题')
    return
  }
  
  saving.value = true
  try {
    const content = vditor.value ? vditor.value.getValue() : form.value.content
    const documentData = {
      title: form.value.title.trim(),
      categoryId: form.value.categoryId || null,
      content: content,
      status: form.value.status,
      sortOrder: form.value.sortOrder || 0,
      markdownUrl: form.value.markdownUrl || '',
    }
    
    let response
    if (documentId.value) {
      response = await api.put(`/documents/${documentId.value}`, documentData)
    } else {
      response = await api.post('/documents', documentData)
    }
    
    if (response.data && response.data.code === 200) {
      ElMessage.success(documentId.value ? '更新成功' : '创建成功')
      setTimeout(() => {
        router.push('/admin/documents')
      }, 500)
    } else {
      ElMessage.error(response.data?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存文档失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}
</script>

