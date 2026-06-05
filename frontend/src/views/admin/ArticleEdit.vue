<template>
  <div>
    <h2 class="text-xl font-semibold mb-4">{{ articleId ? '编辑文章' : '新建文章' }}</h2>
    
    <el-form :model="form" label-width="100px">
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.category" clearable placeholder="可不选">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.code" />
        </el-select>
        <div class="text-xs text-gray-400 mt-1">可选，不选则无分类</div>
      </el-form-item>
      <el-form-item label="标签">
        <el-select
          v-model="form.tagIds"
          multiple
          filterable
          clearable
          placeholder="可不选"
          style="width: 100%"
        >
          <el-option
            v-for="tag in allTags"
            :key="tag.id"
            :label="tag.name"
            :value="tag.id"
          >
            <span style="float: left">{{ tag.name }}</span>
            <span
              v-if="tag.color"
              style="float: right; color: #8492a6; font-size: 13px"
            >
              <span
                :style="{ color: tag.color }"
                class="tag-color-dot"
              >●</span>
            </span>
          </el-option>
        </el-select>
        <div class="text-xs text-gray-400 mt-1">可选，不选则无标签</div>
      </el-form-item>
      <el-form-item label="置顶">
        <el-switch v-model="form.isTop" active-text="置顶" />
      </el-form-item>
      <el-form-item label="封面">
        <div class="flex flex-col sm:flex-row items-start sm:items-center gap-3">
          <div class="flex-1 w-full sm:w-auto">
            <FileUploader
              folder="covers"
              accept="image/*"
              :max-size="5 * 1024 * 1024"
              :multiple="false"
              :show-upload-button="true"
              :hide-preview="true"
              :removable="false"
              @uploaded="handleCoverUploaded"
            />
          </div>
          <div v-if="form.coverUrl" class="flex items-center gap-3">
            <img :src="form.coverUrl" alt="封面" class="max-w-[150px] sm:max-w-[200px] max-h-[100px] sm:max-h-[120px] rounded-lg object-cover border border-gray-200 dark:border-gray-600" />
            <el-button type="danger" size="small" @click="removeCover">删除封面</el-button>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="上传Markdown">
        <div style="display: flex; align-items: center; gap: 10px;">
          <el-upload
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleMdFile"
            accept=".md,.markdown"
          >
            <el-button>选择Markdown文件</el-button>
          </el-upload>
          <span v-if="mdFileName" class="text-sm text-gray-500">{{ mdFileName }}</span>
        </div>
        <div class="text-xs text-gray-400 mt-1">支持 .md 和 .markdown 文件</div>
      </el-form-item>
      <el-form-item label="内容">
        <div id="vditor" style="height: 500px;"></div>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveDraft">保存草稿</el-button>
        <el-button type="success" @click="publish">发布</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import FileUploader from '@/components/FileUploader.vue'

const route = useRoute()
const router = useRouter()
const articleId = ref(route.params.id)
const vditor = ref(null)
const userStore = useUserStore()

const form = ref({
  title: '',
  summary: '',
  category: '',
  content: '',
  coverUrl: '',
  isTop: false,
  tagIds: []
})
const mdFileName = ref('')

const allTags = ref([])
const categories = ref([])

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

onMounted(async () => {
  await loadTags()
  
  // 获取上传 headers
  const headers = uploadHeaders.value
  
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
  
  if (articleId.value) {
    await loadArticle()
  }
})

async function loadTags() {
  try {
    const [tagRes, catRes] = await Promise.all([api.get('/tags'), api.get('/article-categories')])
    if (tagRes.data?.code === 200) allTags.value = tagRes.data.data || []
    if (catRes.data?.code === 200) categories.value = catRes.data.data || []
  } catch (error) {
    console.error('加载标签/分类失败:', error)
  }
}

onUnmounted(() => {
  if (vditor.value) {
    vditor.value.destroy()
  }
})

async function loadArticle() {
  try {
    const response = await api.get(`/articles/${articleId.value}`)
    const article = response.data.data
    form.value = {
      title: article.title,
      summary: article.summary,
      category: article.category,
      content: article.content || '',
      coverUrl: article.coverUrl || '',
      isTop: article.isTop === 1,
      tagIds: []
    }
    if (vditor.value) {
      vditor.value.setValue(article.content || '')
    }
    
    // 加载文章标签
    try {
      const tagResponse = await api.get(`/articles/${articleId.value}/tags`)
      if (tagResponse.data && tagResponse.data.code === 200) {
        form.value.tagIds = tagResponse.data.data || []
      }
    } catch (error) {
      console.error('加载文章标签失败:', error)
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  }
}

async function saveDraft() {
  await saveArticle(0)
}

async function publish() {
  await saveArticle(1)
}

async function saveArticle(status) {
  // 验证必填字段
  if (!form.value.title || !form.value.title.trim()) {
    ElMessage.warning('请输入文章标题')
    return
  }
  
  try {
    const content = vditor.value.getValue()
    const articleData = {
      title: form.value.title.trim(),
      summary: form.value.summary?.trim() || '',
      category: form.value.category || '',
      content: content,
      coverUrl: form.value.coverUrl || '',
      isTop: form.value.isTop ? 1 : 0,
      status: status,
      tagIds: form.value.tagIds || []
    }
    
    console.log('保存文章，数据:', articleData)
    console.log('状态:', status === 1 ? '发布' : '草稿')
    
    let response
    if (articleId.value) {
      response = await api.put(`/articles/${articleId.value}`, articleData)
    } else {
      response = await api.post('/articles', articleData)
    }
    
    console.log('保存响应:', response.data)
    
    ElMessage.success(status === 1 ? '文章发布成功' : '草稿保存成功')
    
    // 延迟跳转，让消息显示
    setTimeout(() => {
      router.push('/admin/articles')
    }, 500)
  } catch (error) {
    console.error('保存文章失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  }
}

function handleCoverUploaded(fileObj) {
  if (fileObj?.url) {
    form.value.coverUrl = fileObj.url
    ElMessage.success('封面上传成功')
  }
}

function removeCover() {
  form.value.coverUrl = ''
  ElMessage.success('封面已删除')
}

function handleMdFile(file) {
  const f = file.raw
  if (!f) return
  if (!f.name.endsWith('.md') && !f.name.endsWith('.markdown')) { ElMessage.error('请选择.md文件'); return }
  mdFileName.value = f.name
  const reader = new FileReader()
  reader.onload = e => {
    if (!form.value.title) form.value.title = f.name.replace(/\.(md|markdown)$/i, '')
    if (vditor.value) vditor.value.setValue(e.target.result)
    else form.value.content = e.target.result
    ElMessage.success('文件读取成功')
  }
  reader.onerror = () => ElMessage.error('文件读取失败')
  reader.readAsText(f, 'UTF-8')
}
</script>

<style scoped>
.tag-color-dot {
  font-size: 16px;
}
</style>

