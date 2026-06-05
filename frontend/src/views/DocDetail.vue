<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black py-8 transition-colors">
    <div class="max-w-6xl mx-auto px-6">
      <div v-if="doc" class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 transition-colors">
        <h1 class="text-4xl font-bold mb-4 dark:text-white">{{ doc.title }}</h1>
        <div 
          class="prose max-w-none markdown-body"
          v-html="renderedContent"
        ></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/utils/api'

const route = useRoute()
const doc = ref(null)

// 计算渲染后的内容 - 使用后端生成的 htmlContent
const renderedContent = computed(() => {
  if (doc.value?.htmlContent && doc.value.htmlContent.trim() !== '') {
    return doc.value.htmlContent
  }
  return '<p>文档内容为空</p>'
})

onMounted(async () => {
  try {
    const response = await api.get(`/documents/${route.params.id}`)
    if (response.data && response.data.code === 200) {
      doc.value = response.data.data
    }
  } catch (error) {
    console.error('加载文档失败:', error)
  }
})
</script>

<style scoped>
.markdown-body {
  color: #24292e;
  line-height: 1.6;
}

.markdown-body h1,
.markdown-body h2,
.markdown-body h3,
.markdown-body h4,
.markdown-body h5,
.markdown-body h6 {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  line-height: 1.25;
}

.markdown-body h1 {
  font-size: 2em;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-body h2 {
  font-size: 1.5em;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-body p {
  margin-bottom: 16px;
}

.markdown-body code {
  padding: 0.2em 0.4em;
  margin: 0;
  font-size: 85%;
  background-color: rgba(27, 31, 35, 0.05);
  border-radius: 3px;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
}

.markdown-body pre {
  padding: 16px;
  overflow: auto;
  font-size: 85%;
  line-height: 1.45;
  background-color: #f6f8fa;
  border-radius: 6px;
  margin-bottom: 16px;
}

.markdown-body pre code {
  display: block;
  padding: 0;
  margin: 0;
  overflow: visible;
  line-height: inherit;
  word-wrap: normal;
  background-color: transparent;
  border: 0;
  color: inherit;
}

.markdown-body table {
  border-collapse: collapse;
  margin-bottom: 16px;
  width: 100%;
}

.markdown-body table th,
.markdown-body table td {
  border: 1px solid #dfe2e5;
  padding: 6px 13px;
}

.markdown-body table th {
  font-weight: 600;
  background-color: #f6f8fa;
}

.markdown-body a {
  color: #0366d6;
  text-decoration: none;
}

.markdown-body a:hover {
  text-decoration: underline;
}
</style>

<style>
.prose {
  @apply text-gray-800;
}
</style>

