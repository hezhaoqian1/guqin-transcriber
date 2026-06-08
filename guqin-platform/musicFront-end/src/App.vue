<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const isCollapsed = ref(false)

const menuItems = [
  { path: '/', name: '首页', icon: 'HomeFilled' },
  { path: '/recognition', name: '谱面识别', icon: 'Camera' },
  { path: '/editor', name: '编辑与转写', icon: 'EditPen' },
  { path: '/knowledge', name: '知识展示', icon: 'Collection' },
  { path: '/audio', name: '音频打谱', icon: 'Microphone' },
  { path: '/library', name: '曲库', icon: 'FolderOpened' },
]

const activeMenu = computed(() => route.path)

function navigateTo(path) {
  router.push(path)
}
</script>

<template>
  <div class="flex h-screen overflow-hidden bg-bg-warm">
    <!-- Sidebar -->
    <aside
      class="flex flex-col transition-all duration-300 ease-in-out"
      :class="isCollapsed ? 'w-[68px]' : 'w-[240px]'"
      style="background: linear-gradient(180deg, #2C1810 0%, #1a0f09 100%)"
    >
      <!-- Logo -->
      <div class="flex items-center px-4 h-16 border-b border-white/10">
        <div class="text-2xl flex-shrink-0">🏔</div>
        <transition name="fade">
          <div v-if="!isCollapsed" class="ml-3 overflow-hidden whitespace-nowrap">
            <div class="text-white font-bold text-base tracking-wide" style="font-family: 'KaiTi', serif">古琴打谱</div>
            <div class="text-amber-200/60 text-xs mt-0.5">Guqin Transcriber</div>
          </div>
        </transition>
      </div>

      <!-- Navigation -->
      <nav class="flex-1 py-4 px-2 space-y-1 overflow-y-auto">
        <button
          v-for="item in menuItems"
          :key="item.path"
          @click="navigateTo(item.path)"
          class="w-full flex items-center px-3 py-2.5 rounded-lg transition-all duration-200 group"
          :class="activeMenu === item.path
            ? 'bg-amber-900/50 text-amber-200'
            : 'text-white/60 hover:bg-white/5 hover:text-white/90'"
        >
          <el-icon :size="20" class="flex-shrink-0">
            <component :is="item.icon" />
          </el-icon>
          <transition name="fade">
            <span
              v-if="!isCollapsed"
              class="ml-3 text-sm whitespace-nowrap overflow-hidden"
            >{{ item.name }}</span>
          </transition>
          <div
            v-if="activeMenu === item.path"
            class="absolute left-0 w-[3px] h-6 bg-amber-400 rounded-r-full"
          />
        </button>
      </nav>

      <!-- Collapse Toggle -->
      <button
        @click="isCollapsed = !isCollapsed"
        class="flex items-center justify-center h-12 border-t border-white/10 text-white/40 hover:text-white/80 transition-colors"
      >
        <el-icon :size="18">
          <component :is="isCollapsed ? 'DArrowRight' : 'DArrowLeft'" />
        </el-icon>
      </button>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 flex flex-col overflow-hidden">
      <!-- Top Header -->
      <header class="h-14 flex items-center justify-between px-6 bg-white/70 backdrop-blur border-b border-border-warm">
        <div class="flex items-center gap-3">
          <h2 class="text-lg font-semibold text-text-warm" style="font-family: 'KaiTi', serif">
            {{ route.meta.title || '古琴打谱辅助工具' }}
          </h2>
        </div>
        <div class="flex items-center gap-3">
          <el-button text circle>
            <el-icon><QuestionFilled /></el-icon>
          </el-button>
          <el-button text circle>
            <el-icon><Setting /></el-icon>
          </el-button>
          <el-avatar :size="32" class="bg-primary text-white cursor-pointer">琴</el-avatar>
        </div>
      </header>

      <!-- Page Content -->
      <div class="flex-1 overflow-auto p-6">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.page-enter-active,
.page-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.page-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
