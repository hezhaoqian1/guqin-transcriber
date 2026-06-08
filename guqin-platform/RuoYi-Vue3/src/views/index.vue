<template>
  <div class="guqin-dashboard">
    <!-- 顶部欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-bg"></div>
      <div class="welcome-content">
        <div class="welcome-text">
          <h1 class="welcome-title">古琴管理系统</h1>
          <p class="welcome-subtitle">传承千年琴韵 · 数字化古琴文化管理平台</p>
        </div>
        <div class="welcome-decoration">
          <div class="ink-circle c1"></div>
          <div class="ink-circle c2"></div>
          <div class="ink-circle c3"></div>
        </div>
      </div>
    </div>

    <!-- 数据统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" v-for="item in statsCards" :key="item.title">
        <div class="stat-card" :style="{ '--card-color': item.color, '--card-bg': item.bg }" @click="$router.push(item.route)">
          <div class="stat-icon-wrapper">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              <span class="stat-number" v-if="!loading">{{ item.value }}</span>
              <el-skeleton v-else :rows="0" animated style="width: 40px; height: 32px" />
            </div>
            <div class="stat-label">{{ item.title }}</div>
          </div>
          <div class="stat-wave"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 中间内容区 -->
    <el-row :gutter="20" class="content-row">
      <!-- 快捷操作 -->
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="module-card shortcuts-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Grid /></el-icon>
                快捷管理
              </span>
            </div>
          </template>
          <div class="shortcuts-grid">
            <div
              v-for="shortcut in shortcuts"
              :key="shortcut.title"
              class="shortcut-item"
              @click="$router.push(shortcut.route)"
            >
              <div class="shortcut-icon" :style="{ background: shortcut.gradient }">
                <el-icon :size="24"><component :is="shortcut.icon" /></el-icon>
              </div>
              <span class="shortcut-title">{{ shortcut.title }}</span>
              <span class="shortcut-desc">{{ shortcut.desc }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 古琴文化 -->
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="module-card culture-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Memo /></el-icon>
                古琴文化
              </span>
            </div>
          </template>
          <div class="culture-content">
            <div class="culture-item" v-for="(item, index) in cultureItems" :key="index">
              <div class="culture-dot" :style="{ background: item.color }"></div>
              <div class="culture-text">
                <h4>{{ item.title }}</h4>
                <p>{{ item.desc }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部曲目列表 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="24">
        <el-card class="module-card pieces-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Headset /></el-icon>
                经典曲目一览
              </span>
              <el-button type="primary" link @click="$router.push('/guqin/piece')">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="pieces-grid">
            <div
              v-for="piece in recentPieces"
              :key="piece.title"
              class="piece-item"
              :style="{ '--piece-color': piece.color }"
            >
              <div class="piece-color-bar"></div>
              <div class="piece-info">
                <h4 class="piece-title">{{ piece.title }}</h4>
                <div class="piece-meta">
                  <el-tag size="small" effect="plain" type="info">{{ piece.dynasty }}</el-tag>
                  <el-tag size="small" effect="plain">难度 {{ '★'.repeat(piece.difficulty) }}</el-tag>
                </div>
                <p class="piece-desc">{{ piece.desc }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Grid, Memo, Headset, ArrowRight, Document, Connection, Opportunity, SetUp } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(true)

// 统计数据
const statsCards = ref([
  { title: '曲目数量', value: 0, icon: 'Document', color: '#8B5E3C', bg: 'linear-gradient(135deg, #F5E6D3 0%, #E8D5C0 100%)', route: '/guqin/piece' },
  { title: '琴派数量', value: 0, icon: 'Connection', color: '#5B7744', bg: 'linear-gradient(135deg, #E8F0E0 0%, #D4E4C8 100%)', route: '/guqin/school' },
  { title: '指法数量', value: 0, icon: 'Opportunity', color: '#8B6E99', bg: 'linear-gradient(135deg, #F0E6F6 0%, #DED0E8 100%)', route: '/guqin/technique' },
  { title: '定弦方式', value: 0, icon: 'SetUp', color: '#5A7D9A', bg: 'linear-gradient(135deg, #E0EBF5 0%, #C8DAE8 100%)', route: '/guqin/tuning' },
])

// 快捷入口
const shortcuts = ref([
  { title: '曲目管理', desc: '管理古琴曲目', icon: 'Document', route: '/guqin/piece', gradient: 'linear-gradient(135deg, #C4A882 0%, #8B5E3C 100%)' },
  { title: '琴派管理', desc: '各流派信息', icon: 'Connection', route: '/guqin/school', gradient: 'linear-gradient(135deg, #8FB570 0%, #5B7744 100%)' },
  { title: '指法管理', desc: '左右手指法', icon: 'Opportunity', route: '/guqin/technique', gradient: 'linear-gradient(135deg, #B89CC8 0%, #8B6E99 100%)' },
  { title: '定弦管理', desc: '定弦与音位', icon: 'SetUp', route: '/guqin/tuning', gradient: 'linear-gradient(135deg, #84A9C4 0%, #5A7D9A 100%)' },
])

// 古琴文化
const cultureItems = ref([
  { title: '三千年历史', desc: '古琴始于上古，距今已有三千多年历史，是中国最古老的弹拨乐器之一。', color: '#8B5E3C' },
  { title: '世界非遗', desc: '2003年被联合国教科文组织列入"人类口头和非物质遗产代表作名录"。', color: '#5B7744' },
  { title: '七弦韵律', desc: '古琴又称七弦琴，以散音、泛音、按音三种音色构成独特的音乐语言。', color: '#8B6E99' },
  { title: '琴棋书画', desc: '古琴位居"琴棋书画"四艺之首，是古代文人修身养性的重要方式。', color: '#5A7D9A' },
])

// 经典曲目 (静态展示)
const recentPieces = ref([
  { title: '梅花三弄', dynasty: '晋', difficulty: 3, color: '#E8B4B8', desc: '以梅花为主题，三次变奏展现梅花傲骨。' },
  { title: '流水', dynasty: '先秦', difficulty: 5, color: '#87CEEB', desc: '伯牙所作，被收录于旅行者金唱片送往太空。' },
  { title: '阳关三叠', dynasty: '唐', difficulty: 2, color: '#DEB887', desc: '根据王维诗意创作，表达依依惜别之情。' },
  { title: '平沙落雁', dynasty: '明', difficulty: 3, color: '#F5DEB3', desc: '描绘秋天雁群降落沙滩，曲调悠扬流畅。' },
  { title: '广陵散', dynasty: '魏晋', difficulty: 5, color: '#CD853F', desc: '嵇康临刑前弹奏，气势磅礴的千古名曲。' },
  { title: '酒狂', dynasty: '魏晋', difficulty: 3, color: '#DDA0DD', desc: '阮籍所作，借酒抒发对世道的不满与愤懑。' },
])

// 获取统计数据
const fetchStats = async () => {
  loading.value = true
  try {
    const [pieces, schools, techniques, tunings] = await Promise.allSettled([
      request({ url: '/guqin/piece/list', method: 'get', params: { pageNum: 1, pageSize: 1 } }),
      request({ url: '/guqin/school/list', method: 'get', params: { pageNum: 1, pageSize: 1 } }),
      request({ url: '/guqin/technique/list', method: 'get', params: { pageNum: 1, pageSize: 1 } }),
      request({ url: '/guqin/tuning/list', method: 'get', params: { pageNum: 1, pageSize: 1 } }),
    ])
    if (pieces.status === 'fulfilled') statsCards.value[0].value = pieces.value.total || 0
    if (schools.status === 'fulfilled') statsCards.value[1].value = schools.value.total || 0
    if (techniques.status === 'fulfilled') statsCards.value[2].value = techniques.value.total || 0
    if (tunings.status === 'fulfilled') statsCards.value[3].value = tunings.value.total || 0
  } catch (e) {
    console.warn('统计数据加载失败:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
/* ===== 全局 ===== */
.guqin-dashboard {
  padding: 20px;
  min-height: calc(100vh - 84px);
  background: linear-gradient(180deg, #FAF7F2 0%, #F0EDE6 100%);
}

/* ===== 欢迎区域 ===== */
.welcome-section {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 20px;
  height: 180px;
}

.welcome-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #3C2415 0%, #5C3D2E 30%, #8B6E5A 60%, #A68B6B 100%);
}

.welcome-bg::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 80% 50%, rgba(196, 168, 130, 0.3) 0%, transparent 60%);
}

.welcome-bg::after {
  content: '';
  position: absolute;
  right: -40px;
  top: -40px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, transparent 70%);
}

.welcome-content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 40px;
}

.welcome-title {
  font-size: 32px;
  font-weight: 700;
  color: #F5E6D3;
  margin: 0 0 8px 0;
  letter-spacing: 6px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.3);
}

.welcome-subtitle {
  font-size: 16px;
  color: rgba(245, 230, 211, 0.75);
  margin: 0;
  letter-spacing: 3px;
  font-weight: 300;
}

.welcome-decoration {
  position: relative;
  width: 120px;
  height: 120px;
}

.ink-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
  animation: float 6s ease-in-out infinite;
}

.ink-circle.c1 {
  width: 100px;
  height: 100px;
  background: #F5E6D3;
  top: 10px;
  left: 10px;
  animation-delay: 0s;
}

.ink-circle.c2 {
  width: 70px;
  height: 70px;
  background: #C4A882;
  top: 30px;
  left: 40px;
  animation-delay: -2s;
}

.ink-circle.c3 {
  width: 50px;
  height: 50px;
  background: #DEB887;
  top: 5px;
  left: 60px;
  animation-delay: -4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) scale(1); }
  50% { transform: translateY(-10px) scale(1.05); }
}

/* ===== 统计卡片 ===== */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  background: var(--card-bg);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.04);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.08);
}

.stat-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,255,255,0.7);
  color: var(--card-color);
  flex-shrink: 0;
  backdrop-filter: blur(4px);
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: var(--card-color);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: rgba(0,0,0,0.45);
  margin-top: 4px;
}

.stat-wave {
  position: absolute;
  bottom: -20px;
  right: -20px;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255,255,255,0.3);
}

/* ===== 内容区卡片 ===== */
.content-row {
  margin-bottom: 20px;
}

.module-card {
  border-radius: 12px;
  border: none;
  margin-bottom: 0;
}

.module-card :deep(.el-card__header) {
  border-bottom: 1px solid #F0EDE6;
  padding: 16px 20px;
}

.module-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #3C2415;
}

/* ===== 快捷操作 ===== */
.shortcuts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 12px;
  border-radius: 12px;
  background: #FAFAF8;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.shortcut-item:hover {
  background: #fff;
  border-color: #E8D5C0;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 94, 60, 0.1);
}

.shortcut-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 10px;
}

.shortcut-title {
  font-size: 14px;
  font-weight: 600;
  color: #3C2415;
  margin-bottom: 4px;
}

.shortcut-desc {
  font-size: 12px;
  color: #999;
}

/* ===== 古琴文化 ===== */
.culture-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.culture-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  border-radius: 10px;
  background: #FAFAF8;
  transition: all 0.3s ease;
}

.culture-item:hover {
  background: #F5F0EB;
}

.culture-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 6px;
}

.culture-text h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #3C2415;
}

.culture-text p {
  margin: 0;
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

/* ===== 曲目列表 ===== */
.pieces-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

@media (max-width: 1200px) {
  .pieces-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .pieces-grid {
    grid-template-columns: 1fr;
  }
  .shortcuts-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .welcome-title {
    font-size: 24px;
    letter-spacing: 3px;
  }
  .welcome-subtitle {
    font-size: 13px;
  }
  .welcome-content {
    padding: 0 20px;
  }
  .welcome-decoration {
    display: none;
  }
}

.piece-item {
  position: relative;
  border-radius: 10px;
  background: #fff;
  border: 1px solid #F0EDE6;
  overflow: hidden;
  padding: 16px 16px 16px 20px;
  cursor: default;
  transition: all 0.3s ease;
}

.piece-item:hover {
  border-color: #E8D5C0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
}

.piece-color-bar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: var(--piece-color);
}

.piece-title {
  margin: 0 0 8px 0;
  font-size: 15px;
  font-weight: 600;
  color: #3C2415;
}

.piece-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.piece-desc {
  margin: 0;
  font-size: 12px;
  color: #999;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
