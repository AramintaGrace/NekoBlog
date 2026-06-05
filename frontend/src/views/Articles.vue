<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black transition-colors">
    <div class="px-6 py-6">
      <!-- Search Bar -->
      <div class="flex space-x-4 mb-6">
        <el-input
          v-model="keyword"
          placeholder="搜索文章（全文搜索 + 高亮显示）..."
          size="large"
          class="flex-1"
          @keyup.enter="searchArticles"
          clearable
          @clear="clearSearch"
        />
        <el-button type="primary" size="large" @click="searchArticles">🔍 搜索</el-button>
        <el-button v-if="isSearching" size="large" @click="clearSearch">返回列表</el-button>
      </div>

      <!-- Search info -->
      <div v-if="isSearching" class="mb-4 text-sm text-gray-500 dark:text-gray-400">
        搜索 "<span class="font-semibold text-blue-600 dark:text-blue-400">{{ searchedKeyword }}</span>" 共找到 <span class="font-semibold">{{ total }}</span> 条结果
      </div>

      <!-- Three-column layout -->
      <div class="flex gap-6">
        <!-- Left Sidebar: Categories -->
        <div class="w-56 flex-shrink-0 hidden lg:block">
          <div class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-4 sticky top-20">
            <h3 class="text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3">文章分类</h3>
            <div class="space-y-0.5">
              <div
                v-for="cat in categories"
                :key="cat.name"
                @click="selectCategory(cat.name)"
                class="flex items-center justify-between px-3 py-2 rounded-md cursor-pointer text-sm transition-colors"
                :class="selectedCategory === cat.name
                  ? 'bg-blue-50 dark:bg-[#222] text-blue-600 dark:text-blue-400 font-medium'
                  : 'text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-[#222]'"
              >
                <span>{{ cat.label }}</span>
                <span
                  class="text-xs px-2 py-0.5 rounded-full"
                  :class="selectedCategory === cat.name
                    ? 'bg-blue-100 dark:bg-blue-900 text-blue-600 dark:text-blue-300'
                    : 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400'"
                >{{ cat.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Center: Article List -->
        <div class="flex-1 min-w-0">
          <!-- Empty state -->
          <div v-if="articles.length === 0" class="text-center py-16">
            <p class="text-gray-500 dark:text-gray-400 text-lg mb-2">{{ isSearching ? '未找到匹配的文章' : '暂无文章' }}</p>
            <p class="text-gray-400 dark:text-gray-500 text-sm">{{ isSearching ? '请尝试其他关键词' : '请先在管理后台发布文章' }}</p>
          </div>

          <!-- Article cards -->
          <div v-else class="space-y-3">
            <div
              v-for="article in articles"
              :key="article.id"
              class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 overflow-hidden flex h-56"
              @click="$router.push(`/articles/${article.id}`)"
            >
              <!-- Cover thumbnail -->
              <div class="w-80 flex-shrink-0 relative">
                <span v-if="article.isTop" class="absolute top-0 left-0 text-[10px] bg-red-500 text-white px-2 py-0.5 rounded-br z-10">置顶</span>
                <img
                  v-if="article.coverUrl"
                  :src="article.coverUrl"
                  :alt="article.title"
                  class="w-full h-full object-cover"
                  @error="e => e.target.style.display = 'none'"
                />
                <div v-else class="w-full h-full bg-gradient-to-br from-gray-100 to-gray-200 dark:from-gray-800 dark:to-gray-700 flex items-center justify-center">
                  <span class="text-gray-400 text-xs">封面</span>
                </div>
              </div>
              <div class="p-4 flex-1 min-w-0 relative flex flex-col justify-between">
                <div>
                  <h3
                    class="text-base font-semibold mb-1.5 pr-16 dark:text-white hover:text-blue-600 dark:hover:text-blue-400 transition-colors line-clamp-2"
                    v-html="article.highlightedTitle || article.title || '无标题'"
                  ></h3>
                  <p
                    class="text-gray-400 text-sm line-clamp-2"
                    v-html="article.highlightedSummary || article.summary || '暂无摘要'"
                  ></p>
                  <p
                    v-if="isSearching && article.highlightedContent"
                    class="text-gray-400 text-xs mt-1 line-clamp-2"
                    v-html="article.highlightedContent"
                  ></p>
                </div>
                <!-- Category badge - top right -->
                <span
                  v-if="article.category"
                  class="absolute top-2 right-2 text-[10px] px-1.5 py-0.5 rounded font-medium"
                  :class="categoryBadgeClass(article.category)"
                >{{ categoryLabel(article.category) }}</span>
                <!-- Meta row -->
                <div class="flex items-center justify-between gap-3 text-xs">
                  <div class="flex items-center gap-3 text-gray-400">
                    <span>👁 {{ article.viewCount || 0 }}</span>
                    <span>❤ {{ article.likeCount || 0 }}</span>
                    <span v-if="article.publishedAt">{{ formatDate(article.publishedAt) }}</span>
                    <span v-if="article.score != null" class="text-blue-500">相关度 {{ (article.score * 100).toFixed(0) }}%</span>
                  </div>
                  <!-- All tags at bottom right -->
                  <div v-if="getArticleTags(article.id).length > 0" class="flex items-center gap-1">
                    <el-tag v-for="tag in getArticleTags(article.id)" :key="tag.id" :style="getTagStyle(tag)" size="small">{{ tag.name }}</el-tag>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Pagination -->
          <div v-if="!isSearching && total > pageSize" class="mt-8 flex justify-center">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              @current-change="loadArticles"
            />
          </div>
        </div>

        <!-- Right Sidebar: Popular articles -->
        <div class="w-72 flex-shrink-0 hidden lg:block">
          <div class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-4 sticky top-20">
            <h3 class="text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3">热门文章</h3>
            <div v-if="popularArticles.length === 0" class="text-sm text-gray-400 dark:text-gray-500">暂无数据</div>
            <div v-else class="space-y-3">
              <div
                v-for="(item, idx) in popularArticles"
                :key="'pop-' + item.id"
                class="flex items-start gap-3 cursor-pointer group"
                @click="$router.push(`/articles/${item.id}`)"
              >
                <span
                  class="flex-shrink-0 w-5 h-5 rounded-full text-xs flex items-center justify-center font-semibold"
                  :class="idx < 3
                    ? 'bg-red-100 dark:bg-red-900 text-red-600 dark:text-red-400'
                    : 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400'"
                >{{ idx + 1 }}</span>
                <div class="flex-1 min-w-0">
                  <p class="text-sm text-gray-700 dark:text-gray-300 group-hover:text-blue-600 dark:group-hover:text-blue-400 line-clamp-2 transition-colors">{{ item.title }}</p>
                  <p class="text-xs text-gray-400 dark:text-gray-500 mt-0.5">👁 {{ item.viewCount || 0 }} 阅读</p>
                </div>
              </div>
            </div>

            <!-- Navigation links -->
            <div class="mt-6 pt-4 border-t border-gray-100 dark:border-gray-800">
              <h3 class="text-sm font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider mb-3">快捷入口</h3>
              <div class="space-y-1">
                <router-link to="/projects" class="block text-sm text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 py-1">开源项目</router-link>
                <router-link to="/docs" class="block text-sm text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 py-1">技术文档</router-link>
                <router-link to="/navigation" class="block text-sm text-gray-600 dark:text-gray-300 hover:text-blue-600 dark:hover:text-blue-400 py-1">站点导航</router-link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/api'

const articles = ref([])
const keyword = ref('')
const searchedKeyword = ref('')
const isSearching = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const articleTagsMap = ref({})
const allTags = ref([])
const popularArticles = ref([])
const selectedCategory = ref('ALL')
const articleCategories = ref([])
const allArticlesCache = ref([])

const categories = computed(() => {
  const catMap = {}
  allArticlesCache.value.forEach(a => {
    const c = a.category || 'OTHER'
    if (!catMap[c]) catMap[c] = 0
    catMap[c]++
  })
  const cats = [{ name: 'ALL', label: '全部', count: allArticlesCache.value.length }]
  Object.entries(catMap).forEach(([cat, cnt]) => {
    cats.push({ name: cat, label: categoryLabel(cat), count: cnt })
  })
  return cats
})

function categoryLabel(cat) {
  if (!cat) return ''
  const c = articleCategories.value.find(x => x.code === cat)
  return c ? c.name : cat
}

function categoryBadgeClass(cat) {
  const map = {
    BLOG: 'bg-blue-50 dark:bg-blue-900/30 text-blue-600 dark:text-blue-400',
    PROJECT: 'bg-green-50 dark:bg-green-900/30 text-green-600 dark:text-green-400',
    DOC: 'bg-purple-50 dark:bg-purple-900/30 text-purple-600 dark:text-purple-400'
  }
  return map[cat] || 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400'
}

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}

onMounted(async () => {
  await loadAllTags()
  await loadCategories()
  await loadArticles()
  await loadPopular()
})

async function loadCategories() {
  try { const r = await api.get('/article-categories'); if (r.data?.code===200) articleCategories.value = r.data.data||[] } catch {}
}
async function loadAllTags() {
  try {
    const response = await api.get('/tags')
    if (response.data?.code === 200) allTags.value = response.data.data || []
  } catch (e) { console.error('加载标签失败:', e) }
}

async function loadPopular() {
  try {
    const response = await api.get('/articles/popular', { params: { limit: 10 } })
    if (response.data?.code === 200) popularArticles.value = response.data.data || []
  } catch (e) { console.error('加载热门文章失败:', e) }
}

async function selectCategory(cat) {
  selectedCategory.value = cat
  applyFilter()
}

function applyFilter() {
  const cat = selectedCategory.value
  if (cat === 'ALL') {
    articles.value = allArticlesCache.value
  } else {
    articles.value = allArticlesCache.value.filter(a => a.category === cat)
  }
  total.value = articles.value.length
}

async function loadArticles() {
  try {
    const response = await api.get('/articles', { params: { current: 1, size: 200 } })
    if (response.data?.code === 200 && response.data.data) {
      const all = response.data.data.records || []
      const codes = new Set(articleCategories.value.map(c => c.code))
      allArticlesCache.value = codes.size > 0 ? all.filter(a => !a.category || codes.has(a.category)) : all
      applyFilter()
      await loadAllArticleTags()
    } else { allArticlesCache.value = []; articles.value = []; total.value = 0 }
  } catch (e) { console.error('加载文章失败:', e); allArticlesCache.value = []; articles.value = []; total.value = 0 }
}

async function searchArticles() {
  if (!keyword.value?.trim()) { clearSearch(); return }
  isSearching.value = true
  searchedKeyword.value = keyword.value
  currentPage.value = 1
  try {
    const response = await api.get('/articles/search', { params: { keyword: keyword.value, page: 0, size: pageSize.value } })
    if (response.data?.code === 200 && response.data.data) {
      const data = response.data.data
      articles.value = (data.content || []).map(item => ({
        ...item,
        highlightedTitle: item.highlights?.title?.[0] || item.title,
        highlightedSummary: item.highlights?.summary?.[0] || item.summary,
        highlightedContent: item.highlights?.content ? item.highlights.content.join('...') : item.content
      }))
      total.value = data.totalElements || 0
    }
  } catch (e) { console.error('搜索失败:', e); articles.value = []; total.value = 0 }
}

function clearSearch() {
  isSearching.value = false; keyword.value = ''; searchedKeyword.value = ''; currentPage.value = 1
  loadArticles()
}

async function loadAllArticleTags() {
  const promises = articles.value.map(async article => {
    try {
      const res = await api.get(`/articles/${article.id}/tags`)
      if (res.data?.code === 200) {
        const ids = res.data.data || []
        articleTagsMap.value[article.id] = ids.length ? allTags.value.filter(t => ids.includes(t.id)) : []
      }
    } catch (e) { articleTagsMap.value[article.id] = [] }
  })
  await Promise.all(promises)
}

function getArticleTags(articleId) {
  return articleTagsMap.value[articleId] || []
}

function getTagStyle(tag) {
  if (tag.color) return { backgroundColor: tag.color + '20', borderColor: tag.color, color: tag.color }
  return {}
}
</script>
