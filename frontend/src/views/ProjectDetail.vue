<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black py-8 transition-colors">
    <div class="max-w-6xl mx-auto px-6">
      <div v-if="!project && project !== null" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 text-center"><p class="text-gray-500">加载中...</p></div>
      <div v-else-if="project === null" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 text-center">
        <p class="text-red-500 dark:text-red-400 text-lg mb-2">项目不存在或已删除</p>
        <router-link to="/projects" class="text-blue-500 hover:underline">返回项目列表</router-link>
      </div>
      <div v-else-if="project" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 transition-colors">
        <h1 class="text-4xl font-bold mb-4 dark:text-white">{{ project.title }}</h1>
        <div class="flex items-center gap-3 mb-4">
          <span v-if="project.category" class="px-2 py-0.5 text-xs rounded bg-green-50 dark:bg-green-900/30 text-green-600 dark:text-green-400">{{ catName(project.category) }}</span>
          <span v-if="project.publishedAt" class="text-xs text-gray-400">{{ fmt(project.publishedAt) }}</span>
        </div>
        <div class="flex items-center gap-5 text-sm text-gray-500 dark:text-gray-400 mb-4 pb-4 border-b border-gray-100 dark:border-gray-800">
          <span>👁 {{ project.viewCount }} 阅读</span>
          <span class="flex items-center gap-1 cursor-pointer select-none" @click.stop="toggleLike">
            <svg :class="liked ? 'text-red-500' : 'text-gray-300 hover:text-red-400'" class="w-5 h-5 transition-colors" viewBox="0 0 24 24" :fill="liked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
            <span :class="liked ? 'text-red-500' : 'text-gray-400'">{{ likeCount }}</span>
          </span>
        </div>
        <div class="prose max-w-none dark:text-gray-200" v-html="project.htmlContent"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/utils/api'
import { marked } from 'marked'

const route = useRoute()
const project = ref(null)
const categories = ref([])
const liked = ref(false)
const likeCount = ref(0)
const STORAGE_KEY = 'blog_liked_projects'

onMounted(async () => {
  try { const r = await api.get('/project-categories'); if (r.data?.code===200) categories.value = r.data.data||[] } catch {}
  await loadProject()
})

async function loadProject() {
  try {
    const r = await api.get(`/projects/${route.params.id}`)
    if (r.data?.code===200 && r.data.data) {
      project.value = r.data.data
      likeCount.value = project.value.likeCount || 0
      if (project.value.content && !project.value.htmlContent) project.value.htmlContent = marked(project.value.content)
      liked.value = JSON.parse(localStorage.getItem(STORAGE_KEY)||'[]').includes(project.value.id)
    } else project.value = null
  } catch { project.value = null }
}

async function toggleLike() {
  if (!project.value) return
  const id = project.value.id
  const list = JSON.parse(localStorage.getItem(STORAGE_KEY)||'[]')
  if (liked.value) {
    liked.value = false; likeCount.value = Math.max(0, likeCount.value-1)
    const i = list.indexOf(id); if (i!==-1) list.splice(i,1)
    try { const r = await api.delete(`/projects/${id}/like`); if (r.data?.code===200) likeCount.value = r.data.data.likeCount } catch { liked.value=true; likeCount.value++ }
  } else {
    liked.value = true; likeCount.value++; list.push(id)
    try { const r = await api.post(`/projects/${id}/like`); if (r.data?.code===200) likeCount.value = r.data.data.likeCount } catch { liked.value=false; likeCount.value--; list.pop() }
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(list))
}

function catName(code) { const c = categories.value.find(x=>x.code===code); return c?c.name:code||'' }
function fmt(d) { if(!d) return ''; return new Date(d).toLocaleDateString('zh-CN') }
</script>
