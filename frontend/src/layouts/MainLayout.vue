<template>
  <div class="min-h-screen bg-gray-50 dark:bg-black transition-colors flex flex-col">
    <!-- Navigation -->
    <nav class="bg-blue-600 dark:bg-[#111] shadow-md relative z-30 transition-all">
      <div class="px-4 sm:px-6">
        <div class="flex justify-between items-center h-14 sm:h-16">
          <!-- Brand -->
          <router-link to="/" class="text-lg sm:text-xl font-bold text-white hover:text-blue-100 transition-colors flex-shrink-0">
            Araminta Grace的博客
          </router-link>

          <!-- Desktop nav links -->
          <div class="hidden md:flex space-x-4 lg:space-x-8 items-center flex-1 ml-6 lg:ml-8">
            <router-link to="/articles" class="text-white/90 hover:text-white text-sm transition-colors">博客文章</router-link>
            <router-link to="/projects" class="text-white/90 hover:text-white text-sm transition-colors">开源项目</router-link>
            <router-link to="/docs" class="text-white/90 hover:text-white text-sm transition-colors">技术文档</router-link>
            <router-link to="/navigation" class="text-white/90 hover:text-white text-sm transition-colors">网站导航</router-link>
            <router-link to="/about" class="text-white/90 hover:text-white text-sm transition-colors">关于我</router-link>
          </div>

          <!-- Right side: theme + user + hamburger -->
          <div class="flex items-center gap-2 sm:gap-3">
            <ThemeToggle />
            <UserMenu />
            <!-- Mobile hamburger -->
            <button class="md:hidden p-1.5 rounded-lg hover:bg-white/10 transition-colors" @click="mobileOpen = !mobileOpen">
              <svg v-if="!mobileOpen" class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
              </svg>
              <svg v-else class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- Mobile menu -->
      <transition name="mobile-menu">
        <div v-if="mobileOpen" class="md:hidden bg-blue-700 dark:bg-[#1a1a1a] border-t border-white/10">
          <div class="px-4 py-2 space-y-1">
            <router-link
              v-for="link in mobileLinks"
              :key="link.to"
              :to="link.to"
              class="block px-3 py-2.5 text-white/90 hover:text-white hover:bg-white/10 rounded-lg text-sm transition-colors"
              @click="mobileOpen = false"
            >
              {{ link.label }}
            </router-link>
          </div>
        </div>
      </transition>
    </nav>

    <!-- Main content -->
    <main class="flex-1">
      <router-view />
    </main>

    <!-- Footer -->
    <footer class="bg-gray-800 dark:bg-[#111] text-gray-400 py-6 mt-auto">
      <div class="px-4 sm:px-6 text-center text-xs sm:text-sm">
        <p>&copy; {{ new Date().getFullYear() }} Araminta Grace的博客. Powered by Spring Boot &amp; Vue 3. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import UserMenu from '@/components/UserMenu.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'

const mobileOpen = ref(false)

const mobileLinks = [
  { to: '/articles', label: '📝 博客文章' },
  { to: '/projects', label: '🚀 开源项目' },
  { to: '/docs', label: '📄 技术文档' },
  { to: '/navigation', label: '🔗 网站导航' },
  { to: '/about', label: '👤 关于我' }
]
</script>

<style scoped>
.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: all 0.25s ease;
}
.mobile-menu-enter-from,
.mobile-menu-leave-to {
  opacity: 0;
  max-height: 0;
}
.mobile-menu-enter-to,
.mobile-menu-leave-from {
  opacity: 1;
  max-height: 300px;
}
</style>
