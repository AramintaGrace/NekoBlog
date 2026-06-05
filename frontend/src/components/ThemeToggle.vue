<template>
  <button
    @click="toggleTheme"
    class="theme-toggle p-2 rounded-full hover:bg-gray-100 dark:hover:bg-[#222] transition-colors"
    :title="theme === 'dark' ? '切换到亮色模式' : '切换到暗色模式'"
  >
    <span v-if="theme === 'dark'" class="text-xl">☀️</span>
    <span v-else class="text-xl">🌙</span>
  </button>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
const theme = computed(() => themeStore.theme)

function toggleTheme() {
  themeStore.toggleTheme()
}
</script>

<style scoped>
.theme-toggle {
  border: none;
  background: transparent;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>

