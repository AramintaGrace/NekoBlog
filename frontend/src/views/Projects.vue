<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black py-8 transition-colors">
    <div class="px-6 py-6">
      <h1 class="text-3xl font-bold mb-8 dark:text-white">开源项目</h1>

      <div class="flex space-x-4 mb-6">
        <el-input v-model="keyword" placeholder="搜索项目（全文搜索）..." size="large" class="flex-1"
          @keyup.enter="searchProjects" clearable @clear="clearSearch" />
        <el-button type="primary" size="large" @click="searchProjects">🔍 搜索</el-button>
        <el-button v-if="isSearching" size="large" @click="clearSearch">返回列表</el-button>
      </div>

      <div v-if="isSearching" class="mb-4 text-sm text-gray-500 dark:text-gray-400">
        搜索 "<span class="font-semibold text-blue-600 dark:text-blue-400">{{ searchedKeyword }}</span>" 共找到 <span class="font-semibold">{{ total }}</span> 条结果
      </div>

      <div v-if="projects.length === 0" class="text-center py-12">
        <p class="text-gray-500 dark:text-gray-400 text-lg mb-2">{{ isSearching ? '未找到匹配的项目' : '暂无项目' }}</p>
        <p class="text-gray-400 dark:text-gray-500 text-sm">{{ isSearching ? '请尝试其他关键词' : '请先在管理后台发布项目' }}</p>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <div v-for="project in projects" :key="project.id"
          class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 overflow-hidden"
          @click="$router.push(`/projects/${project.id}`)">
          <div class="aspect-video bg-gray-100 dark:bg-gray-800 relative">
            <span v-if="project.isTop" class="absolute top-0 left-0 text-[10px] bg-red-500 text-white px-2 py-0.5 rounded-br z-10">置顶</span>
            <img v-if="project.coverUrl" :src="project.coverUrl" :alt="project.title" class="w-full h-full object-cover" @error="e=>e.target.style.display='none'" />
            <div v-else class="w-full h-full flex items-center justify-center text-gray-300 text-3xl">🚀</div>
          </div>
          <div class="p-4">
            <div class="flex items-center gap-2 mb-2">
              <span v-if="project.category" class="text-[10px] px-1.5 py-0.5 rounded bg-green-50 dark:bg-green-900/30 text-green-600 dark:text-green-400">{{ catName(project.category) }}</span>
              <span v-if="project.score != null" class="text-[10px] text-blue-500">相关度 {{ (project.score * 100).toFixed(0) }}%</span>
            </div>
            <h3 class="font-semibold dark:text-white line-clamp-1" v-html="project.highlightedTitle || project.title || '无标题'"></h3>
            <p class="text-xs text-gray-400 mt-1.5 line-clamp-2" v-html="project.highlightedSummary || project.summary || '暂无摘要'"></p>
            <p v-if="isSearching && project.highlightedContent" class="text-xs text-gray-400 mt-1 line-clamp-2" v-html="project.highlightedContent"></p>
            <div class="flex items-center justify-between text-xs text-gray-400 mt-3 pt-3 border-t border-gray-50 dark:border-gray-700">
              <span>👁 {{ project.viewCount || 0 }}</span><span>❤ {{ project.likeCount || 0 }}</span>
              <span v-if="project.publishedAt">{{ fmt(project.publishedAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'

const projects = ref([])
const categories = ref([])
const keyword = ref('')
const searchedKeyword = ref('')
const isSearching = ref(false)
const total = ref(0)

onMounted(async () => {
  await loadCategories()
  await loadProjects()
})

async function loadCategories() { try { const r = await api.get('/project-categories'); if (r.data?.code===200) categories.value = r.data.data||[] } catch {} }
async function loadProjects() {
  try {
    const r = await api.get('/projects', { params: { current: 1, size: 200 } })
    if (r.data?.code===200&&r.data.data) { projects.value = r.data.data.records||[]; total.value = r.data.data.total||0 }
  } catch { projects.value = []; total.value = 0 }
}

async function searchProjects() {
  if (!keyword.value?.trim()) { clearSearch(); return }
  isSearching.value = true; searchedKeyword.value = keyword.value
  try {
    const r = await api.get('/projects/search', { params: { keyword: keyword.value, page: 0, size: 50 } })
    if (r.data?.code===200&&r.data.data) {
      const data = r.data.data
      projects.value = (data.content||[]).map(item => ({
        ...item, highlightedTitle: item.highlights?.title?.[0]||item.title, highlightedSummary: item.highlights?.summary?.[0]||item.summary,
        highlightedContent: item.highlights?.content ? item.highlights.content.join('...') : item.content
      }))
      total.value = data.totalElements||0
    }
  } catch { projects.value = []; total.value = 0 }
}

function clearSearch() { isSearching.value = false; keyword.value = ''; searchedKeyword.value = ''; loadProjects() }
function catName(code) { if(!code) return ''; const c = categories.value.find(x=>x.code===code); return c?c.name:code }
function fmt(d) { if(!d) return ''; return new Date(d).toLocaleDateString('zh-CN') }
</script>
