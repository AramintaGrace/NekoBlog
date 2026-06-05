<template>
  <div class="mb-8">
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-2xl font-bold dark:text-white">{{ title }}</h2>
      <router-link :to="link" class="text-sm text-blue-500 hover:underline">查看更多 →</router-link>
    </div>

    <!-- 文章/项目：详细卡片（含封面） -->
    <div v-if="type === 'article' || type === 'project'" class="grid grid-cols-1 md:grid-cols-2 gap-4">
      <div v-for="item in items.slice(0, 4)" :key="item.id"
        class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 overflow-hidden flex"
        @click="type==='project' ? $router.push(`/projects/${item.id}`) : $router.push(`/articles/${item.id}`)"
      >
        <div class="w-40 flex-shrink-0">
          <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover"
            @error="e => e.target.style.display = 'none'" />
          <div v-else class="w-full h-full min-h-[110px] bg-gradient-to-br from-gray-100 to-gray-200 dark:from-gray-800 dark:to-gray-700 flex items-center justify-center">
            <span class="text-gray-400 text-xs">暂无封面</span>
          </div>
        </div>
        <div class="p-4 flex-1 min-w-0 flex flex-col justify-between">
          <div>
            <h3 class="font-semibold line-clamp-2 dark:text-white">{{ item.title || '无标题' }}</h3>
            <p class="text-xs text-gray-400 line-clamp-2 mt-1">{{ item.summary || '暂无摘要' }}</p>
          </div>
          <div class="flex items-center justify-between text-xs text-gray-400 mt-2 pt-2 border-t border-gray-50 dark:border-gray-700">
            <span>👁 {{ item.viewCount || 0 }}</span>
            <span>❤ {{ item.likeCount || 0 }}</span>
            <span v-if="item.publishedAt">{{ fmt(item.publishedAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 文档/导航：简洁卡片 -->
    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      <div v-for="item in items.slice(0, 4)" :key="item.id"
        class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-sm hover:shadow-md transition-all cursor-pointer border border-gray-100 dark:border-gray-800 p-4"
        @click="goTo(item)"
      >
        <div class="text-2xl mb-2">{{ type === 'document' ? '📄' : '🔗' }}</div>
        <h3 class="font-semibold mb-1 line-clamp-1 dark:text-white">{{ item.title || item.name }}</h3>
        <p class="text-xs text-gray-400 line-clamp-2 mb-2">{{ item.summary || item.description || '' }}</p>
        <div class="flex items-center justify-between text-xs text-gray-400">
          <span v-if="item.viewCount != null">👁 {{ item.viewCount }}</span>
          <span v-else-if="item.url" class="truncate max-w-[120px]">{{ item.url }}</span>
          <span v-else></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const props = defineProps({ title: String, link: String, items: Array, type: String })
const router = useRouter()
function goTo(item) {
  if (props.type === 'document') router.push('/docs')
  else if (props.type === 'navigation' && item.url) window.open(item.url, item.isExternal === 1 ? '_blank' : '_self')
}
function fmt(d) { if (!d) return ''; return new Date(d).toLocaleDateString('zh-CN') }
</script>
