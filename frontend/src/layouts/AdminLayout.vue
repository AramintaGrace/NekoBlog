<template>
  <div class="min-h-screen bg-gray-100 dark:bg-gray-900">
    <el-container class="h-screen">
      <!-- Mobile overlay -->
      <div
        v-if="sidebarOpen"
        class="fixed inset-0 bg-black/50 z-40 lg:hidden"
        @click="sidebarOpen = false"
      />

      <!-- Sidebar -->
      <el-aside
        :class="[
          'bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700 flex flex-col transition-all duration-300 z-50',
          sidebarOpen ? 'fixed left-0 top-0 bottom-0 w-[240px] shadow-2xl' : 'fixed -left-64 lg:static lg:left-0',
          'lg:w-[220px]'
        ]"
        :width="'220px'"
      >
        <div class="p-4 border-b border-gray-200 dark:border-gray-700 flex items-center justify-between">
          <router-link to="/" class="text-lg font-bold text-blue-600 hover:opacity-80 transition-opacity">⚡ 博客管理</router-link>
          <button class="lg:hidden p-1 rounded hover:bg-gray-100 dark:hover:bg-gray-700" @click="sidebarOpen = false">
            <svg class="w-5 h-5 text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
        <el-menu :default-active="activeMenu" router class="flex-1 border-r-0" background-color="transparent">
          <el-menu-item index="/admin/dashboard"><span>📊 系统概览</span></el-menu-item>
          <el-menu-item index="/admin/home"><span>🏠 首页管理</span></el-menu-item>
          <el-menu-item index="/admin/articles"><span>📝 文章管理</span></el-menu-item>
          <el-menu-item index="/admin/projects"><span>🚀 项目管理</span></el-menu-item>
          <el-menu-item index="/admin/documents"><span>📄 文档管理</span></el-menu-item>
          <el-menu-item index="/admin/navigations"><span>🔗 导航管理</span></el-menu-item>
          <el-menu-item index="/admin/about"><span>👤 关于我</span></el-menu-item>
          <el-menu-item index="/admin/files"><span>📁 文件管理</span></el-menu-item>
        </el-menu>
        <div class="border-t border-gray-200 dark:border-gray-700">
          <el-menu :default-active="activeMenu" router class="border-r-0" background-color="transparent">
            <el-menu-item index="/admin/settings"><span>⚙️ 系统设置</span></el-menu-item>
          </el-menu>
          <div class="px-4 py-2">
            <button class="w-full text-left px-3 py-1.5 text-sm text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-lg transition-colors" @click="handleLogout">
              退出登录
            </button>
          </div>
        </div>
      </el-aside>

      <!-- Main content -->
      <el-main class="overflow-auto bg-gray-100 dark:bg-gray-900">
        <!-- Mobile header bar -->
        <div class="lg:hidden flex items-center gap-3 mb-4 pb-3 border-b border-gray-200 dark:border-gray-700">
          <button class="p-2 rounded-lg hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors" @click="sidebarOpen = true">
            <svg class="w-5 h-5 text-gray-600 dark:text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
            </svg>
          </button>
          <span class="text-sm font-medium text-gray-600 dark:text-gray-400">博客管理</span>
        </div>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)
const sidebarOpen = ref(false)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
:deep(.el-menu) { background-color: transparent; border-right: none; }
:deep(.el-menu-item) { color: #303133; }
:deep(.el-menu-item:hover) { background-color: #ecf5ff; }
:deep(.el-menu-item.is-active) { color: #409eff; background-color: #ecf5ff; }

/* Dark mode for el-menu */
:global(.dark) :deep(.el-menu-item) { color: #d1d5db; }
:global(.dark) :deep(.el-menu-item:hover) { background-color: #374151; }
:global(.dark) :deep(.el-menu-item.is-active) { color: #60a5fa; background-color: #1f2937; }
</style>
