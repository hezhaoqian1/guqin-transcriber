<script setup>
import { useRouter } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { fetchAllPieces } from '@/api/piece.js'
import { fetchTechniques } from '@/api/technique.js'
import { fetchSchools } from '@/api/school.js'

const router = useRouter()
const pieceCount = ref('...')
const techniqueCount = ref('...')
const schoolCount = ref('...')

onMounted(async () => {
  try {
    const [pRes, tRes, sRes] = await Promise.all([
      fetchAllPieces(),
      fetchTechniques(),
      fetchSchools(),
    ])
    if (pRes.code === 200) pieceCount.value = (pRes.data || []).length + '+'
    if (tRes.code === 200) techniqueCount.value = (tRes.data || []).length + '+'
    if (sRes.code === 200) schoolCount.value = (sRes.data || []).length + '大琴派'
  } catch (e) {
    // fallback to static
    pieceCount.value = '200+'
    techniqueCount.value = '150+'
    schoolCount.value = '6大琴派'
  }
})

const features = [
  {
    icon: 'Camera',
    title: '谱面识别',
    desc: '上传减字谱图片，AI自动定位与识别谱字，输出结构化的指法、弦序、徽位信息',
    path: '/recognition',
    color: '#E74C3C',
    bgColor: '#FDEDEC',
  },
  {
    icon: 'EditPen',
    title: '编辑与转写',
    desc: '所见即所得的减字谱编辑器，支持逐字修正，自动转写为简谱或五线谱',
    path: '/editor',
    color: '#3498DB',
    bgColor: '#EBF5FB',
  },
  {
    icon: 'Collection',
    title: '知识展示',
    desc: '点击任一减字即可查看指法百科、弦徽详情、琴派差异与曲目典故',
    path: '/knowledge',
    color: '#27AE60',
    bgColor: '#EAFAF1',
  },
  {
    icon: 'Microphone',
    title: '音频打谱',
    desc: '上传音频或实时录音，自动估计音高、节拍，生成可编辑的乐谱草案',
    path: '/audio',
    color: '#8E44AD',
    bgColor: '#F5EEF8',
  },
  {
    icon: 'FolderOpened',
    title: '曲库浏览',
    desc: '丰富的古琴曲库，支持搜索、分类、收藏，谱面与音频匹配可视化播放',
    path: '/library',
    color: '#E67E22',
    bgColor: '#FEF5E7',
  },
]

const stats = computed(() => [
  { label: '收录曲目', value: pieceCount.value },
  { label: '指法词条', value: techniqueCount.value },
  { label: '琴派版本', value: schoolCount.value },
  { label: '减字符号', value: '150+' },
])
</script>

<template>
  <div class="max-w-6xl mx-auto">
    <!-- Hero Section -->
    <section class="relative overflow-hidden rounded-2xl mb-8 p-8 md:p-12" style="background: linear-gradient(135deg, #2C1810 0%, #4A2C1A 50%, #6B3A2A 100%)">
      <div class="absolute inset-0 opacity-10">
        <div class="absolute top-4 right-8 text-9xl font-bold text-white/5" style="font-family: 'KaiTi', serif">琴</div>
      </div>
      <div class="relative z-10 max-w-2xl">
        <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-amber-400/20 text-amber-200 text-xs mb-4">
          <el-icon><Star /></el-icon>
          <span>UNESCO 人类非物质文化遗产</span>
        </div>
        <h1 class="text-3xl md:text-4xl font-bold text-white mb-4" style="font-family: 'KaiTi', serif; line-height: 1.3">
          交互式古琴打谱辅助工具
        </h1>
        <p class="text-amber-100 text-base leading-relaxed mb-6" style="opacity: 0.9">
          从减字谱图像识别到现代谱转写，从音频分析到知识图谱展示——<br>
          一站式古琴数字化学习与打谱平台
        </p>
        <div class="flex gap-3 flex-wrap">
          <el-button type="warning" size="large" round @click="router.push('/recognition')" class="hero-btn-primary">
            <el-icon class="mr-1"><Camera /></el-icon>
            开始识谱
          </el-button>
          <el-button size="large" round @click="router.push('/library')" class="hero-btn-secondary">
            <el-icon class="mr-1"><FolderOpened /></el-icon>
            浏览曲库
          </el-button>
        </div>
      </div>

      <!-- Decorative jianzipu characters -->
      <div class="absolute right-8 bottom-6 hidden lg:flex gap-4 opacity-20">
        <div v-for="ch in ['勾','挑','抹','托']" :key="ch" class="text-5xl text-amber-200" style="font-family: 'KaiTi', serif">{{ ch }}</div>
      </div>
    </section>

    <!-- Stats -->
    <section class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
      <div
        v-for="stat in stats"
        :key="stat.label"
        class="text-center p-4 rounded-xl bg-white/80 backdrop-blur border border-border-warm"
      >
        <div class="text-2xl font-bold text-primary" style="font-family: 'KaiTi', serif">{{ stat.value }}</div>
        <div class="text-xs text-text-muted mt-1">{{ stat.label }}</div>
      </div>
    </section>

    <!-- Features Grid -->
    <section class="mb-8">
      <h2 class="text-xl font-bold text-text-warm mb-5" style="font-family: 'KaiTi', serif">核心功能</h2>
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
        <div
          v-for="f in features"
          :key="f.title"
          @click="router.push(f.path)"
          class="group relative p-6 rounded-xl bg-white border border-border-warm cursor-pointer transition-all duration-300 hover:shadow-lg hover:-translate-y-1"
        >
          <div
            class="w-12 h-12 rounded-xl flex items-center justify-center mb-4 transition-transform duration-300 group-hover:scale-110"
            :style="{ backgroundColor: f.bgColor }"
          >
            <el-icon :size="24" :style="{ color: f.color }">
              <component :is="f.icon" />
            </el-icon>
          </div>
          <h3 class="text-base font-semibold text-text-warm mb-2">{{ f.title }}</h3>
          <p class="text-sm text-text-muted leading-relaxed">{{ f.desc }}</p>
          <el-icon class="absolute top-6 right-6 text-border-warm group-hover:text-primary transition-colors"><ArrowRight /></el-icon>
        </div>
      </div>
    </section>

    <!-- Workflow -->
    <section class="mb-8">
      <h2 class="text-xl font-bold text-text-warm mb-5" style="font-family: 'KaiTi', serif">工作流程</h2>
      <div class="flex flex-col md:flex-row items-start gap-4">
        <div
          v-for="(step, i) in [
            { icon: 'Upload', title: '上传谱面/音频', desc: '支持减字谱图片、扫描件或古琴音频文件' },
            { icon: 'Cpu', title: 'AI 识别与解析', desc: '自动检测、识别谱字，提取指法、弦、徽结构' },
            { icon: 'Edit', title: '交互式修正', desc: '所见即所得编辑，置信度标注，三视图联动' },
            { icon: 'Document', title: '导出现代谱', desc: '转写为简谱或五线谱，支持打印与分享' },
          ]"
          :key="i"
          class="flex-1 relative"
        >
          <div class="p-5 rounded-xl bg-white border border-border-warm text-center">
            <div class="w-10 h-10 mx-auto mb-3 rounded-full bg-primary/10 flex items-center justify-center">
              <span class="text-sm font-bold text-primary">{{ i + 1 }}</span>
            </div>
            <h4 class="text-sm font-semibold text-text-warm mb-1">{{ step.title }}</h4>
            <p class="text-xs text-text-muted">{{ step.desc }}</p>
          </div>
          <div v-if="i < 3" class="hidden md:block absolute top-1/2 -right-3 text-border-warm z-10">
            <el-icon :size="16"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </section>

    <!-- Footer info -->
    <section class="text-center py-6 text-xs text-text-muted border-t border-border-warm">
      <p>古琴——联合国教科文组织"人类口述与非物质文化遗产代表作" (2003)</p>
      <p class="mt-1">Interactive Guqin Score-Transcription Assistant · 交互式古琴打谱辅助工具</p>
    </section>
  </div>
</template>

<style scoped>
/* Hero primary button: warm gold with good contrast */
.hero-btn-primary {
  --el-button-bg-color: #D4A04A !important;
  --el-button-border-color: #D4A04A !important;
  --el-button-text-color: #2C1810 !important;
  --el-button-hover-bg-color: #E0B060 !important;
  --el-button-hover-border-color: #E0B060 !important;
  --el-button-hover-text-color: #2C1810 !important;
  font-weight: 600;
  padding: 12px 28px;
  font-size: 15px;
}

/* Hero secondary button: transparent with visible white border and text */
.hero-btn-secondary {
  --el-button-bg-color: transparent !important;
  --el-button-border-color: rgba(255, 255, 255, 0.5) !important;
  --el-button-text-color: #FFFFFF !important;
  --el-button-hover-bg-color: rgba(255, 255, 255, 0.15) !important;
  --el-button-hover-border-color: rgba(255, 255, 255, 0.8) !important;
  --el-button-hover-text-color: #FFFFFF !important;
  background: transparent !important;
  color: #FFFFFF !important;
  border: 1.5px solid rgba(255, 255, 255, 0.5) !important;
  font-weight: 500;
  padding: 12px 28px;
  font-size: 15px;
}
.hero-btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15) !important;
  border-color: rgba(255, 255, 255, 0.8) !important;
}
</style>
