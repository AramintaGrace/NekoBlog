<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black transition-colors">
    <div class="px-6 py-8">
      <!-- 个人简介 -->
      <div class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 mb-8 transition-colors">
        <div class="flex items-center space-x-6">
          <img :src="profile.avatarUrl || '/default-avatar.png'" alt="头像" class="w-24 h-24 rounded-full" />
          <div>
            <h1 class="text-3xl font-bold mb-2 dark:text-white">{{ profile.nickname || '博主' }}</h1>
            <p class="text-gray-600 dark:text-gray-200 mb-4">{{ profile.introduction || '欢迎来到我的博客' }}</p>
            <div class="flex space-x-4">
              <a v-if="profile.githubUrl" :href="profile.githubUrl" target="_blank" class="text-blue-500 hover:underline">GitHub</a>
              <span v-if="profile.email" class="text-gray-500">{{ profile.email }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 推荐文章 (最多8行，每行1条) -->
      <section v-if="featuredArticles.length" class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold dark:text-white">推荐文章</h2>
          <router-link to="/articles" class="text-sm text-blue-500 hover:underline">查看更多 →</router-link>
        </div>
        <div class="space-y-3">
          <div v-for="item in featuredArticles.slice(0, 8)" :key="item.id"
            class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 overflow-hidden flex h-32"
            @click="$router.push(`/articles/${item.id}`)">
            <div class="w-48 flex-shrink-0 bg-gray-100 dark:bg-gray-800 relative">
              <span v-if="item.isTop" class="absolute top-0 left-0 text-[10px] bg-red-500 text-white px-1.5 py-0.5 rounded-br z-10">置顶</span>
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover" @error="e=>e.target.style.display='none'" />
              <div v-else class="w-full h-full flex items-center justify-center text-gray-300 text-2xl">📝</div>
            </div>
            <div class="p-3 flex-1 min-w-0 flex flex-col justify-between">
              <div>
                <h3 class="text-sm font-semibold dark:text-white hover:text-blue-600 transition-colors line-clamp-1">{{ item.title }}</h3>
                <p class="text-xs text-gray-400 mt-1 line-clamp-2">{{ item.summary || '暂无摘要' }}</p>
              </div>
              <div class="flex items-center justify-between gap-3 text-xs text-gray-400">
                <div class="flex items-center gap-3">
                  <span>👁 {{ item.viewCount || 0 }}</span>
                  <span class="text-gray-500">{{ item.likeCount || 0 }} 赞</span>
                  <span v-if="item.category" class="px-1.5 py-0.5 rounded text-[10px] bg-blue-50 dark:bg-blue-900/30 text-blue-600">{{ articleCatName(item.category) }}</span>
                </div>
                <span>{{ fmt(item.publishedAt) }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 推荐开源项目 (2行x3列=6个) -->
      <section v-if="featuredProjects.length" class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold dark:text-white">推荐开源项目</h2>
          <router-link to="/projects" class="text-sm text-blue-500 hover:underline">查看更多 →</router-link>
        </div>
        <div class="grid grid-cols-3 gap-4">
          <div v-for="item in featuredProjects.slice(0, 6)" :key="item.id"
            class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 overflow-hidden"
            @click="$router.push(`/projects/${item.id}`)">
            <div class="aspect-video bg-gray-100 dark:bg-gray-800">
              <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover" @error="e=>e.target.style.display='none'" />
              <div v-else class="w-full h-full flex items-center justify-center text-gray-300 text-3xl">🚀</div>
            </div>
            <div class="p-3">
              <h3 class="text-sm font-semibold dark:text-white line-clamp-1">{{ item.title }}</h3>
              <p class="text-xs text-gray-400 mt-1 line-clamp-1">{{ item.summary || '暂无描述' }}</p>
              <div class="flex items-center gap-3 text-xs text-gray-400 mt-2">
                <span>👁 {{ item.viewCount || 0 }}</span><span>❤ {{ item.likeCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 推荐技术文档 -->
      <section v-if="featuredDocs.length" class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold dark:text-white">推荐技术文档</h2>
          <router-link to="/docs" class="text-sm text-blue-500 hover:underline">查看更多 →</router-link>
        </div>
        <div class="grid grid-cols-4 gap-3">
          <div v-for="item in featuredDocs.slice(0, 4)" :key="item.id"
            class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 p-4"
            @click="$router.push('/docs')">
            <div class="text-2xl mb-2">📄</div>
            <h3 class="text-sm font-semibold dark:text-white line-clamp-1">{{ item.title }}</h3>
            <p class="text-xs text-gray-400 mt-1 line-clamp-2">{{ item.summary || '暂无摘要' }}</p>
            <p class="text-xs text-gray-400 mt-2">👁 {{ item.viewCount || 0 }}</p>
          </div>
        </div>
      </section>

      <!-- 推荐网站导航 -->
      <section v-if="featuredNavs.length" class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold dark:text-white">推荐网站导航</h2>
          <router-link to="/navigation" class="text-sm text-blue-500 hover:underline">查看更多 →</router-link>
        </div>
        <div class="grid grid-cols-3 sm:grid-cols-4 lg:grid-cols-6 gap-3">
          <a v-for="item in featuredNavs.slice(0, 6)" :key="item.id"
            :href="item.url" :target="item.isExternal===1?'_blank':'_self'" :rel="item.isExternal===1?'noopener':''"
            class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all border border-gray-100 dark:border-gray-800 p-4 text-center">
            <div class="text-sm font-medium dark:text-white line-clamp-1">{{ item.name }}</div>
            <div class="text-xs text-gray-400 mt-0.5 line-clamp-1">{{ item.description || '' }}</div>
            <div v-if="item.tags && item.tags.length > 0" class="flex flex-wrap justify-center gap-1 mt-1.5">
              <span v-for="tag in item.tags" :key="tag.id"
                class="text-[10px] px-1 py-0.5 rounded"
                :style="{ backgroundColor: (tag.color || '#409EFF') + '20', color: tag.color || '#409EFF' }"
              >{{ tag.name }}</span>
            </div>
          </a>
        </div>
      </section>

      <!-- 站点导航 -->
      <section v-if="navigations.length > 0">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold dark:text-white">站点导航</h2>
        </div>
        <div class="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 lg:grid-cols-8 gap-3">
          <a v-for="nav in navigations" :key="nav.id" :href="nav.url" :target="nav.isExternal===1?'_blank':'_self'" :rel="nav.isExternal===1?'noopener':''"
            class="bg-white dark:bg-[#1a1a1a] rounded-lg border border-gray-100 dark:border-gray-800 hover:shadow-sm transition-all p-3 text-center">
            <p class="text-xs font-medium dark:text-white line-clamp-1">{{ nav.name }}</p>
            <p v-if="nav.description" class="text-[10px] text-gray-400 mt-0.5 line-clamp-1">{{ nav.description }}</p>
          </a>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'

const profile = ref({})
const navigations = ref([])
const articleCategories = ref([])
const featuredArticles = ref([])
const featuredProjects = ref([])
const featuredDocs = ref([])
const featuredNavs = ref([])

onMounted(async () => {
  try { const r = await api.get('/profile/owner'); if (r.data?.code===200) profile.value = r.data.data||{} } catch {}
  try { const r = await api.get('/navigations/public'); if (r.data?.code===200) navigations.value = r.data.data||[] } catch {}
  try { const r = await api.get('/article-categories'); if (r.data?.code===200) articleCategories.value = r.data.data||[] } catch {}
  try { const r = await api.get('/featured/article'); if (r.data?.code===200) featuredArticles.value = (r.data.data||[]).map(f=>f.item).filter(Boolean) } catch {}
  try { const r = await api.get('/featured/project'); if (r.data?.code===200) featuredProjects.value = (r.data.data||[]).map(f=>f.item).filter(Boolean) } catch {}
  try { const r = await api.get('/featured/document'); if (r.data?.code===200) featuredDocs.value = (r.data.data||[]).map(f=>f.item).filter(Boolean) } catch {}
  try { const r = await api.get('/featured/navigation'); if (r.data?.code===200) featuredNavs.value = (r.data.data||[]).map(f=>f.item).filter(Boolean) } catch {}
})

function fmt(d) { if (!d) return ''; return new Date(d).toLocaleDateString('zh-CN') }
function articleCatName(code) { const c = articleCategories.value.find(x=>x.code===code); return c?c.name:code||'' }
</script>
