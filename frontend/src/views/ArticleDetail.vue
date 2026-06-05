<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black py-8 transition-colors">
    <div class="max-w-6xl mx-auto px-6">
      <!-- Loading -->
      <div v-if="!article && article !== null" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 text-center transition-colors">
        <p class="text-gray-500 dark:text-gray-400">加载中...</p>
      </div>

      <!-- Not found -->
      <div v-else-if="article === null" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 text-center transition-colors">
        <p class="text-red-500 dark:text-red-400 text-lg mb-2">文章不存在或已删除</p>
        <router-link to="/articles" class="text-blue-500 hover:underline">返回文章列表</router-link>
      </div>

      <!-- Article content -->
      <div v-else-if="article" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 transition-colors">
        <!-- Title & Meta -->
        <h1 class="text-4xl font-bold mb-4 dark:text-white">{{ article.title }}</h1>

        <!-- Category + Meta -->
        <div class="flex items-center gap-3 mb-4">
          <span v-if="article.category" class="px-2 py-0.5 text-xs rounded bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400">{{ categoryName(article.category) }}</span>
          <span v-if="article.publishedAt" class="text-xs text-gray-400">{{ formatDate(article.publishedAt) }}</span>
        </div>

        <!-- Stats bar -->
        <div class="flex items-center gap-5 text-sm text-gray-500 dark:text-gray-400 mb-4 pb-4 border-b border-gray-100 dark:border-gray-800">
          <span>👁 {{ article.viewCount }} 阅读</span>
          <span class="flex items-center gap-1 cursor-pointer select-none" @click.stop="toggleLike">
            <svg :class="liked ? 'text-red-500' : 'text-gray-300 hover:text-red-400'" class="w-5 h-5 transition-colors" viewBox="0 0 24 24" :fill="liked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
            <span :class="liked ? 'text-red-500' : 'text-gray-400'">{{ likeCount }}</span>
          </span>
        </div>

        <!-- Tags -->
        <div v-if="articleTags.length > 0" class="flex flex-wrap items-center gap-2 mb-6">
          <el-tag
            v-for="tag in articleTags"
            :key="tag.id"
            :style="getTagStyle(tag)"
            size="small"
          >{{ tag.name }}</el-tag>
        </div>

        <!-- Content -->
        <div class="prose max-w-none dark:text-gray-200" v-html="article.htmlContent"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/utils/api'
import { marked } from 'marked'

const route = useRoute()
const article = ref(null)
const articleTags = ref([])
const articleCategories = ref([])
const liked = ref(false)
const likeCount = ref(0)
const likeAnimating = ref(false)

const STORAGE_KEY = 'blog_liked_articles'

function getLikedArticles() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
  } catch { return [] }
}

function setLikedArticle(id, isLiked) {
  const list = getLikedArticles()
  if (isLiked && !list.includes(id)) list.push(id)
  else if (!isLiked) { const idx = list.indexOf(id); if (idx !== -1) list.splice(idx, 1) }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(list))
}

onMounted(async () => {
  await loadArticleCategories()
  await loadArticle()
  await loadArticleTags()
})

async function loadArticleCategories() {
  try { const r = await api.get('/article-categories'); if (r.data?.code===200) articleCategories.value = r.data.data||[] } catch {}
}
function categoryName(code) { const c = articleCategories.value.find(x=>x.code===code); return c?c.name:code||'' }

async function loadArticle() {
  try {
    const response = await api.get(`/articles/${route.params.id}`)
    if (response.data?.code === 200 && response.data.data) {
      article.value = response.data.data
      likeCount.value = article.value.likeCount || 0

      if (article.value.content && !article.value.htmlContent) {
        article.value.htmlContent = marked(article.value.content)
      }
      if (!article.value.htmlContent && !article.value.content) {
        article.value.htmlContent = '<p class="text-gray-500">文章内容为空</p>'
      }

      // Check if already liked
      liked.value = getLikedArticles().includes(article.value.id)
    } else {
      article.value = null
    }
  } catch (error) {
    console.error('加载文章失败:', error)
    article.value = null
  }
}

async function loadArticleTags() {
  try {
    const res = await api.get(`/articles/${route.params.id}/tags`)
    if (res.data?.code === 200) {
      const ids = res.data.data || []
      if (ids.length > 0) {
        const tagsRes = await api.get('/tags')
        if (tagsRes.data?.code === 200) {
          articleTags.value = (tagsRes.data.data || []).filter(t => ids.includes(t.id))
        }
      }
    }
  } catch (e) { console.error('加载标签失败:', e) }
}

async function toggleLike() {
  if (!article.value) return
  const id = article.value.id

  // Trigger animation
  likeAnimating.value = true
  setTimeout(() => { likeAnimating.value = false }, 300)

  if (liked.value) {
    // Unlike - optimistic
    liked.value = false
    likeCount.value = Math.max(0, likeCount.value - 1)
    setLikedArticle(id, false)
    try {
      const res = await api.delete(`/articles/${id}/like`)
      if (res.data?.code === 200 && res.data.data) {
        likeCount.value = res.data.data.likeCount
      }
    } catch (e) {
      liked.value = true
      likeCount.value++
      setLikedArticle(id, true)
      console.error('取消点赞失败:', e)
    }
  } else {
    // Like - optimistic
    liked.value = true
    likeCount.value++
    setLikedArticle(id, true)
    try {
      const res = await api.post(`/articles/${id}/like`)
      if (res.data?.code === 200 && res.data.data) {
        likeCount.value = res.data.data.likeCount
      }
    } catch (e) {
      liked.value = false
      likeCount.value--
      setLikedArticle(id, false)
      console.error('点赞失败:', e)
    }
  }
}

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}

function getTagStyle(tag) {
  if (tag.color) return { backgroundColor: tag.color + '20', borderColor: tag.color, color: tag.color }
  return {}
}
</script>

<style>
.prose {
  @apply text-gray-800;
}
.dark .prose {
  @apply text-gray-200;
}
.prose h1, .prose h2, .prose h3 {
  @apply font-bold mt-6 mb-4;
}
.prose p {
  @apply mb-4;
}
.prose code {
  @apply bg-gray-100 px-2 py-1 rounded;
}
.dark .prose code {
  @apply bg-gray-800;
}
.prose pre {
  @apply bg-gray-100 p-4 rounded overflow-x-auto;
}
.dark .prose pre {
  @apply bg-gray-800;
}

@keyframes ping-once {
  0% { transform: scale(1); }
  30% { transform: scale(1.3); }
  100% { transform: scale(1); }
}
.animate-ping-once {
  animation: ping-once 0.3s ease-in-out;
}
</style>
