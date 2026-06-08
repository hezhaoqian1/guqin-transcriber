import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: '首页' },
  },
  {
    path: '/recognition',
    name: 'Recognition',
    component: () => import('@/views/RecognitionView.vue'),
    meta: { title: '谱面识别' },
  },
  {
    path: '/editor',
    name: 'Editor',
    component: () => import('@/views/EditorView.vue'),
    meta: { title: '编辑与转写' },
  },
  {
    path: '/knowledge',
    name: 'Knowledge',
    component: () => import('@/views/KnowledgeView.vue'),
    meta: { title: '知识展示' },
  },
  {
    path: '/audio',
    name: 'Audio',
    component: () => import('@/views/AudioView.vue'),
    meta: { title: '音频打谱' },
  },
  {
    path: '/library',
    name: 'Library',
    component: () => import('@/views/LibraryView.vue'),
    meta: { title: '曲库' },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to) => {
  document.title = `${to.meta.title || '古琴打谱'} - 古琴打谱辅助工具`
})

export default router
