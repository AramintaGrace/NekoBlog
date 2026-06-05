<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black transition-colors">
    <div class="max-w-6xl mx-auto px-6 py-8">
      <div v-if="loading" class="text-center py-12 text-gray-500">加载中...</div>
      <div v-else class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 transition-colors">
        <h1 class="text-3xl font-bold mb-6 dark:text-white">关于我</h1>
        <div class="prose max-w-none dark:text-gray-200 markdown-body" v-html="renderedContent"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/api'
import { marked } from 'marked'

const loading = ref(true)
const content = ref('')

const renderedContent = computed(() => {
  if (!content.value) return '<p class="text-gray-500">暂无内容</p>'
  return marked(content.value)
})

onMounted(async () => {
  try {
    const r = await api.get('/profile/about')
    if (r.data?.code === 200) content.value = r.data.data || ''
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>
