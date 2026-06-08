<script setup>
import { ref, computed, onMounted } from 'vue'
import { HUI_POSITIONS } from '@/data/jianzipu.js'
import { fetchTechniques } from '@/api/technique.js'
import { fetchSchools } from '@/api/school.js'
import { fetchTunings } from '@/api/tuning.js'

const activeTab = ref('fingering')
const fingeringType = ref('right')
const searchQuery = ref('')
const selectedTechnique = ref(null)
const selectedSchool = ref(null)
const selectedPiece = ref(null)

const allTechniques = ref([])
const SCHOOLS = ref([])
const TUNINGS = ref([])

onMounted(async () => {
  try {
    const [techRes, schoolRes, tuningRes] = await Promise.all([
      fetchTechniques(),
      fetchSchools(),
      fetchTunings(),
    ])
    if (techRes.code === 200) {
      allTechniques.value = (techRes.data || []).map(t => ({
        ...t,
        char: t.charName,
      }))
    }
    if (schoolRes.code === 200) {
      SCHOOLS.value = schoolRes.data || []
    }
    if (tuningRes.code === 200) {
      TUNINGS.value = (tuningRes.data || []).map(t => ({
        ...t,
        strings: (t.strings || []).map(s => ({
          number: s.stringNumber,
          openPitch: s.openPitch,
          solfege: s.solfege,
          noteName: s.noteName,
        })),
      }))
    }
  } catch (e) {
    console.error('加载知识数据失败:', e)
  }
})

// Fingering data
const rightHandList = computed(() => {
  return allTechniques.value
    .filter(t => t.handType === 'R')
    .filter(item => {
      if (!searchQuery.value) return true
      const q = searchQuery.value.toLowerCase()
      return (item.char && item.char.includes(q)) || (item.pinyin && item.pinyin.includes(q)) || (item.description && item.description.includes(q)) || (item.english && item.english.toLowerCase().includes(q))
    })
})

const leftHandList = computed(() => {
  return allTechniques.value
    .filter(t => t.handType === 'L')
    .filter(item => {
      if (!searchQuery.value) return true
      const q = searchQuery.value.toLowerCase()
      return (item.char && item.char.includes(q)) || (item.pinyin && item.pinyin.includes(q)) || (item.description && item.description.includes(q)) || (item.english && item.english.toLowerCase().includes(q))
    })
})

const currentFingeringList = computed(() => {
  return fingeringType.value === 'right' ? rightHandList.value : leftHandList.value
})

function selectTechnique(tech) {
  selectedTechnique.value = tech
}

// 徽位数据
const huiData = computed(() => {
  return Object.entries(HUI_POSITIONS).map(([num, ratio]) => ({
    number: parseInt(num),
    ratio,
    percentage: (ratio * 100).toFixed(1),
    position: ratio,
  }))
})

// Guqin string visualization
const strings = computed(() => {
  if (TUNINGS.value.length === 0) return []
  return TUNINGS.value[0].strings.map(s => ({
    ...s,
    label: `第${s.number}弦`,
  }))
})
</script>

<template>
  <div class="max-w-7xl mx-auto">
    <!-- Tab Navigation -->
    <el-tabs v-model="activeTab" class="mb-4">
      <el-tab-pane name="fingering">
        <template #label>
          <div class="flex items-center gap-1">
            <el-icon><Pointer /></el-icon>
            <span>指法百科</span>
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane name="hui">
        <template #label>
          <div class="flex items-center gap-1">
            <el-icon><Location /></el-icon>
            <span>弦徽图解</span>
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane name="schools">
        <template #label>
          <div class="flex items-center gap-1">
            <el-icon><OfficeBuilding /></el-icon>
            <span>琴派</span>
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane name="tuning">
        <template #label>
          <div class="flex items-center gap-1">
            <el-icon><Setting /></el-icon>
            <span>定弦</span>
          </div>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- Fingering Tab -->
    <div v-if="activeTab === 'fingering'" class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <!-- Left: Fingering list -->
      <div class="lg:col-span-2 space-y-4">
        <div class="flex items-center gap-3">
          <el-radio-group v-model="fingeringType" size="small">
            <el-radio-button value="right">右手指法 ({{ rightHandList.length }})</el-radio-button>
            <el-radio-button value="left">左手指法 ({{ leftHandList.length }})</el-radio-button>
          </el-radio-group>
          <el-input v-model="searchQuery" placeholder="搜索指法..." size="small" clearable style="width: 200px">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div
            v-for="tech in currentFingeringList"
            :key="tech.char"
            @click="selectTechnique(tech)"
            class="flex items-start gap-4 p-4 rounded-xl border cursor-pointer transition-all"
            :class="selectedTechnique?.char === tech.char
              ? 'border-primary bg-accent-light/20 shadow-sm'
              : 'border-border-warm bg-white hover:border-primary/40 hover:shadow-sm'"
          >
            <div class="w-14 h-14 rounded-xl flex items-center justify-center flex-shrink-0"
              :class="fingeringType === 'right' ? 'bg-red-50' : 'bg-green-50'">
              <span class="text-2xl" style="font-family: 'KaiTi', serif"
                :class="fingeringType === 'right' ? 'text-red-700' : 'text-green-700'">
                {{ tech.char }}
              </span>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-2 mb-1">
                <span class="font-semibold text-sm">{{ tech.char }}</span>
                <span class="text-xs text-text-muted">({{ tech.pinyin }})</span>
                <el-tag v-if="tech.direction" size="small" type="info">{{ tech.direction === 'inward' ? '向内' : tech.direction === 'outward' ? '向外' : tech.direction === 'both' ? '双向' : '混合' }}</el-tag>
              </div>
              <p class="text-sm text-text-muted">{{ tech.description }}</p>
              <p class="text-xs text-text-muted/60 mt-1 italic">{{ tech.english }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right: Detail card -->
      <div>
        <el-card v-if="selectedTechnique" shadow="never" class="border-border-warm sticky top-4">
          <div class="text-center mb-4">
            <div class="w-20 h-20 mx-auto rounded-2xl flex items-center justify-center mb-3"
              :class="fingeringType === 'right' ? 'bg-red-50' : 'bg-green-50'">
              <span class="text-4xl" style="font-family: 'KaiTi', serif"
                :class="fingeringType === 'right' ? 'text-red-700' : 'text-green-700'">
                {{ selectedTechnique.char }}
              </span>
            </div>
            <h3 class="text-xl font-bold" style="font-family: 'KaiTi', serif">{{ selectedTechnique.char }}</h3>
            <p class="text-sm text-text-muted">{{ selectedTechnique.pinyin }}</p>
          </div>

          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="类别">
              <el-tag size="small">{{ fingeringType === 'right' ? '右手' : '左手' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item v-if="selectedTechnique.finger" label="手指/部位">
              {{ selectedTechnique.finger }}
            </el-descriptions-item>
            <el-descriptions-item v-if="selectedTechnique.direction" label="方向">
              {{ selectedTechnique.direction === 'inward' ? '向内（向身体方向）' : selectedTechnique.direction === 'outward' ? '向外（离身体方向）' : selectedTechnique.direction === 'both' ? '双向同时' : '混合' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="selectedTechnique.position" label="技法类型">
              {{ { press: '按弦', vibrato: '吟猱', slide: '走位', harmonic: '泛音' }[selectedTechnique.position] || selectedTechnique.position }}
            </el-descriptions-item>
            <el-descriptions-item label="描述">{{ selectedTechnique.description }}</el-descriptions-item>
            <el-descriptions-item label="English">{{ selectedTechnique.english }}</el-descriptions-item>
          </el-descriptions>

          <div class="mt-4 p-3 rounded-lg bg-bg-paper text-xs text-text-muted">
            <div class="font-medium text-text-warm mb-1">💡 要诀</div>
            <p>{{ fingeringType === 'right' ? '右手弹弦时注意触弦角度和力度，确保音色干净明亮。' : '左手取音需精确按在徽位上，保持手型稳定，走位时注意连贯。' }}</p>
          </div>
        </el-card>

        <div v-else class="text-center py-16 text-text-muted">
          <el-icon :size="40"><InfoFilled /></el-icon>
          <p class="mt-2 text-sm">点击左侧指法卡片<br>查看详细信息</p>
        </div>
      </div>
    </div>

    <!-- Hui Positions Tab -->
    <div v-if="activeTab === 'hui'" class="space-y-6">
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <span class="font-semibold" style="font-family: 'KaiTi', serif">古琴弦徽示意图</span>
        </template>

        <!-- Guqin diagram -->
        <div class="overflow-x-auto">
          <svg width="900" height="280" viewBox="0 0 900 280" class="mx-auto">
            <!-- Background -->
            <rect x="40" y="30" width="820" height="220" rx="8" fill="#F5EDE0" stroke="#D7CCC8" />

            <!-- 岳山 and 龙龈 labels -->
            <text x="30" y="20" font-size="11" fill="#8B4513" text-anchor="middle" font-family="KaiTi, serif">岳山</text>
            <text x="870" y="20" font-size="11" fill="#8B4513" text-anchor="middle" font-family="KaiTi, serif">龙龈</text>

            <!-- Hui markers -->
            <g v-for="hui in huiData" :key="hui.number">
              <circle
                :cx="50 + hui.position * 800"
                :cy="25"
                :r="hui.number === 7 ? 5 : 3"
                :fill="hui.number === 7 ? '#C8A45C' : '#D4A574'"
              />
              <text
                :x="50 + hui.position * 800"
                :y="15"
                font-size="10"
                fill="#8B4513"
                text-anchor="middle"
              >{{ hui.number }}</text>
            </g>

            <!-- Seven strings -->
            <g v-for="(s, i) in strings" :key="s.number">
              <line
                :x1="50" :y1="55 + i * 30"
                :x2="850" :y2="55 + i * 30"
                :stroke="i < 2 ? '#8B4513' : i < 5 ? '#A0522D' : '#B8784A'"
                :stroke-width="2.5 - i * 0.2"
              />
              <!-- String label -->
              <text :x="20" :y="59 + i * 30" font-size="10" fill="#8B4513" text-anchor="middle" font-family="KaiTi, serif">
                {{ s.number }}
              </text>
              <!-- Open pitch -->
              <text :x="875" :y="59 + i * 30" font-size="10" fill="#8D6E63" text-anchor="start">
                {{ s.solfege }}
              </text>
            </g>

            <!-- Hui position lines (vertical) -->
            <g v-for="hui in huiData" :key="'line-' + hui.number">
              <line
                :x1="50 + hui.position * 800"
                :y1="40"
                :x2="50 + hui.position * 800"
                :y2="260"
                stroke="#D7CCC8"
                stroke-width="0.5"
                stroke-dasharray="4,4"
              />
              <text
                :x="50 + hui.position * 800"
                :y="275"
                font-size="8"
                fill="#8D6E63"
                text-anchor="middle"
              >{{ hui.percentage }}%</text>
            </g>
          </svg>
        </div>
      </el-card>

      <!-- Hui position table -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <span class="font-semibold text-sm">十三徽位详表</span>
        </template>
        <el-table :data="huiData" size="small" stripe>
          <el-table-column prop="number" label="徽位" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.number === 7 ? 'warning' : 'info'" size="small">第{{ row.number }}徽</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="弦长比例" width="120" align="center">
            <template #default="{ row }">{{ row.percentage }}%</template>
          </el-table-column>
          <el-table-column label="分数表示" width="100" align="center">
            <template #default="{ row }">
              {{ { 1: '1/8', 2: '1/6', 3: '1/5', 4: '1/4', 5: '1/3', 6: '2/5', 7: '1/2', 8: '3/5', 9: '2/3', 10: '3/4', 11: '4/5', 12: '5/6', 13: '7/8' }[row.number] }}
            </template>
          </el-table-column>
          <el-table-column label="说明">
            <template #default="{ row }">
              <span class="text-xs text-text-muted">
                {{ row.number === 7 ? '最重要的徽位，对应弦长1/2处，泛音为高八度' : row.number === 4 ? '对应弦长1/4处，泛音为高两个八度' : row.number === 5 ? '对应弦长1/3处，泛音为高八度+纯五度' : `从岳山起算${row.percentage}%弦长处` }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- Schools Tab -->
    <div v-if="activeTab === 'schools'" class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <el-card
        v-for="school in SCHOOLS"
        :key="school.name"
        shadow="never"
        class="border-border-warm hover:shadow-md transition-shadow cursor-pointer"
        @click="selectedSchool = school"
      >
        <div class="flex items-start gap-4">
          <div class="w-16 h-16 rounded-xl bg-primary/10 flex items-center justify-center flex-shrink-0">
            <span class="text-2xl font-bold text-primary" style="font-family: 'KaiTi', serif">{{ school.name[0] }}{{ school.name[1] }}</span>
          </div>
          <div class="flex-1">
            <h3 class="text-lg font-bold mb-1" style="font-family: 'KaiTi', serif">{{ school.name }}</h3>
            <div class="grid grid-cols-2 gap-x-4 gap-y-1 text-sm mb-2">
              <div><span class="text-text-muted">地区:</span> {{ school.region }}</div>
              <div><span class="text-text-muted">创始:</span> {{ school.founder }}</div>
              <div><span class="text-text-muted">时期:</span> {{ school.era }}</div>
            </div>
            <p class="text-sm"><span class="text-text-muted">风格:</span> {{ school.style }}</p>
            <p class="text-xs text-text-muted mt-1"><span class="text-text-muted">代表琴谱:</span> {{ school.representative }}</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Tuning Tab -->
    <div v-if="activeTab === 'tuning'" class="space-y-4">
      <el-card
        v-for="tuning in TUNINGS"
        :key="tuning.name"
        shadow="never"
        class="border-border-warm"
      >
        <div class="flex items-start gap-6">
          <div class="text-center">
            <div class="w-16 h-16 rounded-xl bg-amber-50 flex items-center justify-center mb-2">
              <span class="text-xl font-bold text-amber-700" style="font-family: 'KaiTi', serif">{{ tuning.name }}</span>
            </div>
            <el-tag size="small" type="info">{{ tuning.alias }}</el-tag>
          </div>
          <div class="flex-1">
            <h3 class="text-lg font-bold mb-2" style="font-family: 'KaiTi', serif">{{ tuning.name }}</h3>
            <p v-if="tuning.description" class="text-sm text-text-muted mb-3">{{ tuning.description }}</p>
            <div class="grid grid-cols-7 gap-2">
              <div
                v-for="s in tuning.strings"
                :key="s.number"
                class="text-center p-2 rounded-lg bg-bg-paper"
              >
                <div class="text-xs text-text-muted">{{ s.number }}弦</div>
                <div class="text-lg font-bold text-primary">{{ s.solfege }}</div>
                <div class="text-xs text-text-muted">{{ s.noteName }}</div>
                <div class="text-xs text-text-muted/60">{{ s.openPitch }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>
