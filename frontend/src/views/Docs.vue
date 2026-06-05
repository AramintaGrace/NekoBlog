<template>
  <div class="flex h-screen bg-gray-50 dark:bg-black transition-colors">
    <!-- 左侧导航栏 -->
    <div class="w-64 bg-blue-50 dark:bg-[#1a1a1a] border-r border-gray-200 dark:border-gray-700 overflow-y-auto transition-colors">
      <div class="p-4">
        <!-- 搜索框 -->
        <div class="mb-4">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索文档..."
            size="small"
            clearable
            @keyup.enter="searchDocs"
            @clear="clearDocSearch"
          >
            <template #suffix>
              <span class="cursor-pointer" @click="searchDocs">🔍</span>
            </template>
          </el-input>
        </div>

        <!-- 搜索结果提示 -->
        <div v-if="isDocSearching" class="mb-3">
          <el-button size="small" text type="primary" @click="clearDocSearch">← 返回分类浏览</el-button>
          <p class="text-xs text-gray-500 dark:text-gray-400 mt-1">找到 {{ searchTotal }} 条结果</p>
        </div>

        <!-- 搜索结果列表 -->
        <div v-if="isDocSearching" class="space-y-1">
          <div
            v-for="item in searchResults"
            :key="'search-' + item.id"
            class="text-sm text-gray-700 dark:text-gray-200 cursor-pointer p-2 rounded hover:bg-blue-100 dark:hover:bg-[#222] transition-colors"
            @click="selectSearchDoc(item)"
          >
            <div class="font-medium line-clamp-1" v-html="item.highlightedTitle || item.title"></div>
            <div v-if="item.highlightedSummary" class="text-xs text-gray-400 mt-0.5 line-clamp-1" v-html="item.highlightedSummary"></div>
            <div v-if="item.score != null" class="text-xs text-gray-400 mt-0.5">相关度: {{ (item.score * 100).toFixed(0) }}%</div>
          </div>
        </div>

        <!-- 分类列表（非搜索模式） -->
        <div v-if="!isDocSearching">
        <el-tree
          :data="categoryTree"
          :props="treeProps"
          :default-expand-all="false"
          node-key="id"
          :expand-on-click-node="false"
          class="custom-tree"
        >
          <template #default="{ node, data }">
            <div 
              class="flex items-center justify-between w-full pr-2 cursor-pointer select-none"
              @click.stop="(e) => handleNodeClick(data, node, e)"
              @mousedown.stop="(e) => e.stopPropagation()"
            >
              <span class="flex items-center flex-1">
                <span v-if="data.type === 'category'" class="text-blue-700 dark:text-blue-400 font-semibold text-sm">
                  {{ data.label }}
                </span>
                <span v-else class="text-gray-800 dark:text-gray-200 text-sm hover:text-blue-600 dark:hover:text-blue-400 cursor-pointer">
                  {{ data.label }}
                </span>
              </span>
              <span v-if="data.count !== undefined && data.count > 0" class="ml-2 px-2 py-0.5 bg-blue-500 text-white text-xs rounded-full min-w-[20px] text-center">
                {{ data.count }}
              </span>
            </div>
          </template>
        </el-tree>
        </div> <!-- end v-if !isDocSearching -->
      </div>
    </div>

    <!-- 右侧内容区 -->
    <div class="flex-1 overflow-y-auto relative">
      <el-loading v-if="loadingDoc" text="加载中..." />
      <div v-if="selectedDoc && !loadingDoc" class="max-w-5xl mx-auto px-6 py-6">
        <div class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-8 transition-colors">
          <!-- 文档标题和元信息 -->
          <div class="mb-6 pb-6 border-b border-gray-200 dark:border-gray-700">
            <h1 class="text-4xl font-bold mb-4 text-gray-900 dark:text-white">{{ selectedDoc.title }}</h1>
            <div class="flex flex-wrap items-center gap-4 text-sm text-gray-600 dark:text-gray-200">
              <span v-if="selectedDoc.category" class="text-gray-500 dark:text-gray-400">
                文章归类: <span class="text-blue-600 dark:text-blue-400">{{ selectedDoc.category }}</span>
              </span>
            </div>
          </div>

          <!-- HTML 内容 -->
          <div 
            class="prose max-w-none markdown-body"
            v-html="renderedContent"
          ></div>
        </div>
      </div>
      <div v-else-if="!loadingDoc" class="flex items-center justify-center h-full">
        <div class="text-center text-gray-400 dark:text-gray-500">
          <p class="text-xl mb-2">请从左侧选择一篇文档</p>
          <p class="text-sm" v-if="docs.length === 0">暂无文档</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '@/utils/api'

const docs = ref([])
const selectedDoc = ref(null)
const loading = ref(false)
const loadingDoc = ref(false)
const searchKeyword = ref('')
const isDocSearching = ref(false)
const searchResults = ref([])
const searchTotal = ref(0)

// 树形结构配置
const treeProps = {
  children: 'children',
  label: 'label'
}

const categories = ref([])

// 计算渲染后的内容 - 使用后端生成的 htmlContent
const renderedContent = computed(() => {
  if (selectedDoc.value?.htmlContent && selectedDoc.value.htmlContent.trim() !== '') {
    return selectedDoc.value.htmlContent
  }
  return '<p>文档内容为空</p>'
})

// Build category tree with proper hierarchy (parent_id support)
const categoryTree = computed(() => {
  if (categories.value.length === 0) return []

  // Group docs by categoryId
  const docsByCat = {}
  docs.value.forEach(doc => {
    const cid = doc.categoryId
    if (!docsByCat[cid]) docsByCat[cid] = []
    docsByCat[cid].push(doc)
  })

  // Build tree nodes from categories
  const catMap = {}
  categories.value.sort((a,b) => (a.sortOrder||0)-(b.sortOrder||0)).forEach(cat => {
    catMap[cat.id] = {
      id: `category-${cat.id}`,
      label: cat.name || cat.code,
      type: 'category',
      sortOrder: cat.sortOrder || 0,
      count: (docsByCat[cat.id] || []).length,
      children: (docsByCat[cat.id] || []).sort((a,b) => a.title?.localeCompare(b.title||'')).map(d => ({
        id: d.id, label: d.title, type: 'doc', doc: d
      }))
    }
  })

  // Build tree respecting parent_id hierarchy
  const tree = []
  categories.value.forEach(cat => {
    const node = catMap[cat.id]
    if (!node) return
    if (cat.parentId && catMap[cat.parentId]) {
      // Attach as child of parent, prepend to get proper order
      catMap[cat.parentId].children.unshift(node)
    } else {
      tree.push(node)
    }
  })

  return tree
})

onMounted(async () => {
  await loadCategories()
  await loadDocs()
})

// ES全文搜索文档
async function searchDocs() {
  if (!searchKeyword.value || !searchKeyword.value.trim()) {
    clearDocSearch()
    return
  }

  isDocSearching.value = true

  try {
    const response = await api.get('/documents/search', {
      params: {
        keyword: searchKeyword.value,
        page: 0,
        size: 50
      }
    })

    if (response.data && response.data.code === 200 && response.data.data) {
      const data = response.data.data
      searchResults.value = (data.content || []).map(item => ({
        ...item,
        highlightedTitle: item.highlights?.title ? item.highlights.title[0] : item.title,
        highlightedSummary: item.highlights?.summary ? item.highlights.summary[0] : item.summary,
        highlightedContent: item.highlights?.content ? item.highlights.content.join('...') : item.content
      }))
      searchTotal.value = data.totalElements || 0
    }
  } catch (error) {
    console.error('文档搜索失败:', error)
    searchResults.value = []
    searchTotal.value = 0
  }
}

// 清除搜索
function clearDocSearch() {
  isDocSearching.value = false
  searchKeyword.value = ''
  searchResults.value = []
  searchTotal.value = 0
}

// 从搜索结果选择文档
async function selectSearchDoc(item) {
  if (!item || !item.id) return
  loadingDoc.value = true
  try {
    const response = await api.get(`/documents/${item.id}`)
    if (response.data && response.data.code === 200 && response.data.data) {
      selectedDoc.value = response.data.data
    }
  } catch (error) {
    console.error('加载文档详情失败:', error)
  } finally {
    loadingDoc.value = false
  }
}

async function loadCategories() {
  try {
    const response = await api.get('/doc-categories')
    if (response.data && response.data.code === 200) {
      categories.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadDocs() {
  loading.value = true
  try {
    const response = await api.get('/documents', {
      params: {
        current: 1,
        size: 1000
      }
    })
    
    if (response.data && response.data.code === 200 && response.data.data) {
      docs.value = response.data.data.records || []
      
      // 如果有文档，默认选择第一篇
      if (docs.value.length > 0 && !selectedDoc.value) {
        await selectDoc(docs.value[0])
      }
    }
  } catch (error) {
    console.error('加载文档失败:', error)
  } finally {
    loading.value = false
  }
}

function handleNodeClick(data, node, event) {
  if (event) {
    event.stopPropagation()
  }
  
  if (!data) {
    return
  }
  
  // 处理文档节点点击
  if (data.type === 'doc') {
    if (data.doc) {
      selectDoc(data.doc)
    } else {
      // 尝试从 docs 数组中查找文档
      const docFromList = docs.value.find(d => d.id === data.id)
      if (docFromList) {
        selectDoc(docFromList)
      }
    }
  } 
  // 处理分类节点点击
  else if (data.type === 'category') {
    // 点击分类节点时，选择该分类下的第一篇文档
    if (data.children && data.children.length > 0) {
      const firstDoc = data.children[0]
      if (firstDoc && firstDoc.type === 'doc') {
        if (firstDoc.doc) {
          selectDoc(firstDoc.doc)
        } else {
          const docFromList = docs.value.find(d => d.id === firstDoc.id)
          if (docFromList) {
            selectDoc(docFromList)
          }
        }
      }
    }
  }
}

async function selectDoc(doc) {
  if (!doc || !doc.id) {
    console.error('无效的文档对象:', doc)
    return
  }
  
  loadingDoc.value = true
  selectedDoc.value = doc
  
  try {
    // 重新加载文档详情，获取最新的 htmlContent
    const response = await api.get(`/documents/${doc.id}`)
    
    if (response.data && response.data.code === 200 && response.data.data) {
      const fullDoc = response.data.data
      // 更新selectedDoc（包含 htmlContent 字段）
      selectedDoc.value = fullDoc
    } else {
      // 如果API响应格式不对，使用传入的doc对象
      selectedDoc.value = doc
    }
  } catch (error) {
    console.error('加载文档详情失败:', error)
    // 如果API调用失败，使用已有数据
    selectedDoc.value = doc
  } finally {
    loadingDoc.value = false
  }
}

function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}
</script>

<style scoped>
.custom-tree {
  background: transparent;
}

:deep(.el-tree-node__content) {
  height: 40px;
  padding: 4px 8px;
  border-radius: 4px;
  margin: 2px 0;
  cursor: pointer;
  pointer-events: auto;
}

:deep(.el-tree-node__content:hover) {
  background-color: rgba(59, 130, 246, 0.15);
}

.dark :deep(.el-tree-node__content:hover) {
  background-color: rgba(59, 130, 246, 0.25);
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: rgba(59, 130, 246, 0.25);
  color: #1e40af;
  font-weight: 500;
}

.dark :deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: rgba(59, 130, 246, 0.35);
  color: #60a5fa;
}

:deep(.el-tree-node__content > *) {
  pointer-events: auto;
}

:deep(.el-tree-node__expand-icon) {
  color: #3b82f6;
}

:deep(.el-tree-node__expand-icon.is-leaf) {
  color: transparent;
}

:deep(.el-tree-node__label) {
  flex: 1;
}

/* Markdown 样式 */
.markdown-body {
  color: #24292e;
  line-height: 1.6;
}

.dark .markdown-body {
  color: #e5e7eb;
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

.dark .markdown-body h1 {
  border-bottom-color: #374151;
}

.markdown-body h2 {
  font-size: 1.5em;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.dark .markdown-body h2 {
  border-bottom-color: #374151;
}

.markdown-body h3 {
  font-size: 1.25em;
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

.dark .markdown-body code {
  background-color: rgba(255, 255, 255, 0.1);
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

.dark .markdown-body pre {
  background-color: #1f2937;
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

.markdown-body pre code.hljs {
  padding: 16px;
  display: block;
  overflow-x: auto;
  background: #f6f8fa;
}

.dark .markdown-body pre code.hljs {
  background: #1f2937;
}

.markdown-body ul,
.markdown-body ol {
  margin-bottom: 16px;
  padding-left: 2em;
}

.markdown-body li {
  margin-bottom: 0.25em;
}

.markdown-body blockquote {
  padding: 0 1em;
  color: #6a737d;
  border-left: 0.25em solid #dfe2e5;
  margin-bottom: 16px;
}

.dark .markdown-body blockquote {
  color: #9ca3af;
  border-left-color: #4b5563;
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

.dark .markdown-body table th,
.dark .markdown-body table td {
  border-color: #4b5563;
}

.markdown-body table th {
  font-weight: 600;
  background-color: #f6f8fa;
}

.dark .markdown-body table th {
  background-color: #374151;
}

.markdown-body a {
  color: #0366d6;
  text-decoration: none;
}

.dark .markdown-body a {
  color: #60a5fa;
}

.markdown-body a:hover {
  text-decoration: underline;
}

.markdown-body img {
  max-width: 100%;
  height: auto;
  margin-bottom: 16px;
}
</style>
