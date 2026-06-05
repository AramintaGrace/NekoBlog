<template>
  <div class="flex h-screen bg-gray-50 dark:bg-black transition-colors">
    <!-- 左侧分类列表 -->
    <div class="w-64 bg-white dark:bg-[#1a1a1a] border-r border-gray-200 dark:border-gray-700 overflow-y-auto transition-colors">
      <div class="p-4">
        <h2 class="text-lg font-semibold mb-4 text-gray-800 dark:text-white">导航分类</h2>
        
        <!-- 加载状态 -->
        <div v-if="loading" class="text-center py-8">
          <div class="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
        </div>
        
        <!-- 分类列表 -->
        <div v-else class="space-y-1">
          <div
            v-for="category in categories"
            :key="category.id"
            @click="selectCategory(category.id)"
            :class="[
              'px-4 py-3 rounded-lg cursor-pointer transition-colors',
              selectedCategoryId === category.id
                ? 'bg-blue-100 dark:bg-blue-900 text-blue-700 dark:text-blue-300 font-semibold'
                : 'text-gray-700 dark:text-gray-200 hover:bg-gray-100 dark:hover:bg-[#222]'
            ]"
          >
            <div class="flex items-center justify-between">
              <span class="text-sm">{{ category.name }}</span>
              <span v-if="getCategoryNavCount(category.id) > 0" class="px-2 py-0.5 bg-blue-500 text-white text-xs rounded-full">
                {{ getCategoryNavCount(category.id) }}
              </span>
            </div>
          </div>
          
          <!-- 未分类 -->
          <div
            v-if="getCategoryNavCount(null) > 0"
            @click="selectCategory(null)"
            :class="[
              'px-4 py-3 rounded-lg cursor-pointer transition-colors',
              selectedCategoryId === null
                ? 'bg-blue-100 dark:bg-blue-900 text-blue-700 dark:text-blue-300 font-semibold'
                : 'text-gray-700 dark:text-gray-200 hover:bg-gray-100 dark:hover:bg-[#222]'
            ]"
          >
            <div class="flex items-center justify-between">
              <span class="text-sm">未分类</span>
              <span class="px-2 py-0.5 bg-blue-500 text-white text-xs rounded-full">
                {{ getCategoryNavCount(null) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧导航内容区 -->
    <div class="flex-1 overflow-y-auto">
      <div class="px-6 py-6">
        <!-- 加载状态 -->
        <div v-if="loading" class="text-center py-12">
          <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
          <p class="mt-4 text-gray-500">加载中...</p>
        </div>
        
        <!-- 空状态 -->
        <div v-else-if="selectedNavigations.length === 0" class="text-center py-12">
        <p class="text-gray-500 dark:text-gray-400 text-lg mb-2">该分类下暂无导航链接</p>
        <p class="text-gray-400 dark:text-gray-500 text-sm">请从左侧选择其他分类</p>
        </div>
        
        <!-- 导航列表 -->
        <div v-else>
          <h1 class="text-3xl font-bold mb-8 text-gray-800 dark:text-white">
            {{ selectedCategoryName }}
          </h1>
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
            <a
              v-for="nav in selectedNavigations"
              :key="nav.id"
              :href="nav.url"
              :target="nav.isExternal === 1 ? '_blank' : '_self'"
              :rel="nav.isExternal === 1 ? 'noopener noreferrer' : ''"
              class="bg-white dark:bg-[#1a1a1a] rounded-lg shadow-md p-6 hover:shadow-lg transition-all group"
            >
              <div class="flex flex-col items-center text-center">
                <h3 class="text-xl font-semibold mb-2 group-hover:text-blue-500 dark:group-hover:text-blue-400 transition-colors dark:text-white">
                  {{ nav.name }}
                </h3>
                <p v-if="nav.description" class="text-gray-600 dark:text-gray-200 text-sm mb-3 line-clamp-2">
                  {{ nav.description }}
                </p>
                <div v-if="nav.tags && nav.tags.length > 0" class="flex flex-wrap justify-center gap-1 mb-3">
                  <span
                    v-for="tag in nav.tags"
                    :key="tag.id"
                    class="text-[10px] px-1.5 py-0.5 rounded"
                    :style="{ backgroundColor: (tag.color || '#409EFF') + '20', color: tag.color || '#409EFF' }"
                  >{{ tag.name }}</span>
                </div>
              </div>
            </a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '@/utils/api'

const navigationsByCategory = ref({})
const categories = ref([])
const selectedCategoryId = ref(null)
const loading = ref(true)

// 计算选中的分类名称
const selectedCategoryName = computed(() => {
  if (selectedCategoryId.value === null) {
    return '未分类'
  }
  const category = categories.value.find(c => c.id === selectedCategoryId.value)
  return category ? category.name : '站点导航'
})

// 计算选中分类下的导航列表
const selectedNavigations = computed(() => {
  if (selectedCategoryId.value === null) {
    return navigationsByCategory.value['未分类'] || []
  }
  const category = categories.value.find(c => c.id === selectedCategoryId.value)
  if (!category) return []
  return navigationsByCategory.value[category.name] || []
})

// 获取分类下的导航数量
function getCategoryNavCount(categoryId) {
  if (categoryId === null) {
    return navigationsByCategory.value['未分类']?.length || 0
  }
  const category = categories.value.find(c => c.id === categoryId)
  if (!category) return 0
  return navigationsByCategory.value[category.name]?.length || 0
}

// 选择分类
function selectCategory(categoryId) {
  selectedCategoryId.value = categoryId
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadNavigations()])
})

async function loadCategories() {
  try {
    const response = await api.get('/navigation-categories/public')
    if (response.data && response.data.code === 200) {
      categories.value = response.data.data || []
      // 默认选择第一个分类
      if (categories.value.length > 0 && selectedCategoryId.value === null) {
        selectedCategoryId.value = categories.value[0].id
      }
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadNavigations() {
  loading.value = true
  try {
    const response = await api.get('/navigations/public/categories')
    if (response.data && response.data.code === 200) {
      navigationsByCategory.value = response.data.data || {}
      
      // 如果没有选中分类，尝试选择第一个有导航的分类
      if (selectedCategoryId.value === null && Object.keys(navigationsByCategory.value).length > 0) {
        // 优先选择有导航的分类
        const firstCategoryWithNavs = categories.value.find(cat => 
          navigationsByCategory.value[cat.name] && navigationsByCategory.value[cat.name].length > 0
        )
        if (firstCategoryWithNavs) {
          selectedCategoryId.value = firstCategoryWithNavs.id
        } else if (navigationsByCategory.value['未分类'] && navigationsByCategory.value['未分类'].length > 0) {
          selectedCategoryId.value = null
        }
      }
    }
  } catch (error) {
    console.error('加载导航失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>

