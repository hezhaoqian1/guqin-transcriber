<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { SAMPLE_JIANZI_DATA, RIGHT_HAND_TECHNIQUES, LEFT_HAND_TECHNIQUES, STRING_NAMES, midiToNoteName } from '@/data/jianzipu.js'
import { analyzeScore } from '@/api/recognition.js'

const router = useRouter()

const uploadedImage = ref(null)
const imagePreview = ref('')
const isProcessing = ref(false)
const recognitionDone = ref(false)
const recognizedChars = ref([])
const selectedCharIndex = ref(-1)
const editDialogVisible = ref(false)
const editForm = ref({})
const viewMode = ref('grid')
const previewFormat = ref('jianpu')

function handleImageUpload(file) {
  uploadedImage.value = file.raw
  if (file.raw.type === 'application/pdf') {
    // PDF 无法直接预览为图片，使用占位图
    imagePreview.value = 'data:image/svg+xml,' + encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="400" height="300" viewBox="0 0 400 300"><rect fill="#F5EDE0" width="400" height="300" rx="12"/><text x="50%" y="120" text-anchor="middle" font-size="48" fill="#8B4513">PDF</text><text x="50%" y="170" text-anchor="middle" font-size="16" fill="#8D6E63" font-family="KaiTi,serif">${file.name || '已上传PDF文件'}</text><text x="50%" y="200" text-anchor="middle" font-size="12" fill="#BCAAA4">点击"开始识别"进行分析</text></svg>`)
  } else {
    imagePreview.value = URL.createObjectURL(file.raw)
  }
  return false
}

async function startRecognition() {
  if (!uploadedImage.value) return
  isProcessing.value = true
  try {
    const res = await analyzeScore(uploadedImage.value)
    if (res.code === 200 && res.data) {
      recognizedChars.value = res.data.recognizedChars || []
      if (res.data.warnings && res.data.warnings.length > 0) {
        res.data.warnings.forEach(w => ElMessage.warning(w))
      }
      if (res.data.summary) {
        ElMessage.success(res.data.summary)
      }
    } else {
      ElMessage.error(res.msg || '识别失败，使用本地示例数据')
      recognizedChars.value = JSON.parse(JSON.stringify(SAMPLE_JIANZI_DATA))
    }
  } catch (err) {
    console.error('识别请求失败:', err)
    ElMessage.warning('网络错误，使用本地示例数据')
    recognizedChars.value = JSON.parse(JSON.stringify(SAMPLE_JIANZI_DATA))
  } finally {
    isProcessing.value = false
    recognitionDone.value = true
  }
}

function selectChar(index) {
  selectedCharIndex.value = index
}

function openEditDialog(index) {
  selectedCharIndex.value = index
  editForm.value = JSON.parse(JSON.stringify(recognizedChars.value[index]))
  editDialogVisible.value = true
}

function saveEdit() {
  recognizedChars.value[selectedCharIndex.value] = JSON.parse(JSON.stringify(editForm.value))
  editDialogVisible.value = false
}

function getConfidenceColor(conf) {
  if (conf >= 0.9) return '#27AE60'
  if (conf >= 0.7) return '#F39C12'
  return '#E74C3C'
}

function getConfidenceLabel(conf) {
  if (conf >= 0.9) return '高'
  if (conf >= 0.7) return '中'
  return '低'
}

const selectedChar = computed(() => {
  if (selectedCharIndex.value >= 0 && selectedCharIndex.value < recognizedChars.value.length) {
    return recognizedChars.value[selectedCharIndex.value]
  }
  return null
})

function useDemoImage() {
  // Simulate having uploaded an image
  imagePreview.value = 'data:image/svg+xml,' + encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="600" height="400" viewBox="0 0 600 400"><rect fill="#F5EDE0" width="600" height="400"/><text x="50%" y="30" text-anchor="middle" font-size="16" fill="#8B4513" font-family="KaiTi,serif">减字谱示例 · 梅花三弄（节选）</text><line x1="50" y1="50" x2="550" y2="50" stroke="#D7CCC8" stroke-width="0.5"/>${[['散勾四','80,120'],['挑七','180,120'],['大九勾三','280,120'],['名十挑五','380,120'],['泛七勾一','480,120'],['大七抹二','80,240'],['中九勾五','180,240'],['散托一','280,240']].map(([t,p])=>`<rect x="${parseInt(p)- 30}" y="${parseInt(p.split(',')[1])-40}" width="60" height="80" rx="4" fill="none" stroke="#D7CCC8"/><text x="${parseInt(p)}" y="${parseInt(p.split(',')[1])+10}" text-anchor="middle" font-size="28" fill="#2C1810" font-family="KaiTi,serif">${t}</text>`).join('')}</svg>`)
  uploadedImage.value = new Blob(['demo'], { type: 'image/svg+xml' })
}

// 简谱预览音符渲染
const jianpuPreviewNotes = computed(() => {
  return recognizedChars.value.map(item => {
    const midi = item.pitch.midi
    const solfege = item.pitch.solfege
    const octave = Math.floor(midi / 12) - 1
    const baseOctave = 4 // 中央C所在八度
    const octaveDiff = octave - baseOctave

    return {
      id: item.id,
      solfege,
      noteName: item.pitch.noteName,
      midi,
      octaveDots: octaveDiff, // 正=上方加点, 负=下方加点
      char: item.char,
      type: item.components.type,
      confidence: item.confidence,
    }
  })
})

// 五线谱预览音符位置计算
const staffPreviewNotes = computed(() => {
  const notePositions = { 'C': 0, 'D': 1, 'E': 2, 'F': 3, 'G': 4, 'A': 5, 'B': 6 }
  return recognizedChars.value.map((item, i) => {
    const midi = item.pitch.midi
    const noteName = midiToNoteName(midi)
    const match = noteName.match(/^([A-G])(#?)(\d)$/)
    const x = i * 50
    if (!match) return { x, y: 50, hasSharp: false, midi, id: item.id }
    const [, note, sharp, octStr] = match
    const oct = parseInt(octStr)
    const pos = notePositions[note] + (oct - 4) * 7
    const y = 85 - pos * 5
    return { x, y, hasSharp: sharp === '#', noteName: note + oct, midi, id: item.id }
  })
})

const staffPreviewTotalWidth = computed(() => {
  if (staffPreviewNotes.value.length === 0) return 600
  const last = staffPreviewNotes.value[staffPreviewNotes.value.length - 1]
  return Math.max(600, last.x + 100 + 80)
})

function sendToEditor() {
  if (recognizedChars.value.length === 0) {
    ElMessage.warning('没有可发送的识别数据')
    return
  }
  sessionStorage.setItem('recognitionData', JSON.stringify(recognizedChars.value))
  router.push('/editor?from=recognition')
}

function exportResult() {
  if (recognizedChars.value.length === 0) {
    ElMessage.warning('没有可导出的识别数据')
    return
  }
  const content = JSON.stringify(recognizedChars.value, null, 2)
  const blob = new Blob([content], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'recognition_result.json'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('识别结果已导出')
}

const rightHandOptions = Object.keys(RIGHT_HAND_TECHNIQUES)
const leftHandOptions = ['无', ...Object.keys(LEFT_HAND_TECHNIQUES)]
</script>

<template>
  <div class="max-w-7xl mx-auto">
    <!-- Upload Area -->
    <div v-if="!recognitionDone" class="space-y-6">
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2">
              <el-icon :size="20" class="text-primary"><Camera /></el-icon>
              <span class="font-semibold" style="font-family: 'KaiTi', serif">上传减字谱图片或PDF</span>
            </div>
            <el-button text type="primary" size="small" @click="useDemoImage">
              <el-icon class="mr-1"><Picture /></el-icon>
              使用示例图片
            </el-button>
          </div>
        </template>

        <div v-if="!imagePreview" class="border-2 border-dashed border-border-warm rounded-xl p-12 text-center hover:border-primary/40 transition-colors">
          <el-upload
            :auto-upload="false"
            :show-file-list="false"
            accept="image/*,.pdf"
            :on-change="handleImageUpload"
            drag
          >
            <div class="space-y-3">
              <el-icon :size="48" class="text-text-muted"><UploadFilled /></el-icon>
              <p class="text-text-muted">将减字谱图片拖拽至此处，或 <span class="text-primary">点击上传</span></p>
              <p class="text-xs text-text-muted/60">支持 JPG、PNG、BMP、PDF 格式，建议分辨率 300dpi 以上</p>
            </div>
          </el-upload>
        </div>

        <div v-else class="space-y-4">
          <div class="relative rounded-xl overflow-hidden bg-bg-paper border border-border-warm">
            <img :src="imagePreview" class="w-full max-h-[400px] object-contain" alt="uploaded score" />
            <el-button
              class="absolute top-3 right-3"
              circle size="small"
              @click="imagePreview = ''; uploadedImage = null"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>

          <div class="flex items-center gap-4">
            <el-button type="primary" :loading="isProcessing" @click="startRecognition" size="large">
              <el-icon class="mr-1"><Cpu /></el-icon>
              {{ isProcessing ? '识别中...' : '开始识别' }}
            </el-button>
            <div v-if="isProcessing" class="flex items-center gap-2 text-sm text-text-muted">
              <el-icon class="is-loading"><Loading /></el-icon>
              正在检测与识别谱字...
            </div>
          </div>
        </div>
      </el-card>

      <!-- Recognition Tips -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <span class="font-semibold text-sm">识别说明</span>
        </template>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
          <div class="flex gap-3">
            <div class="w-8 h-8 rounded-lg bg-blue-50 flex items-center justify-center flex-shrink-0">
              <el-icon class="text-blue-500"><Search /></el-icon>
            </div>
            <div>
              <div class="font-medium mb-1">检测定位</div>
              <div class="text-text-muted text-xs">基于图像区域分析的谱字检测，自动定位每个减字的位置区域</div>
            </div>
          </div>
          <div class="flex gap-3">
            <div class="w-8 h-8 rounded-lg bg-green-50 flex items-center justify-center flex-shrink-0">
              <el-icon class="text-green-500"><DocumentChecked /></el-icon>
            </div>
            <div>
              <div class="font-medium mb-1">结构识别</div>
              <div class="text-text-muted text-xs">分解减字的合字/叠字结构，提取指法、弦序、徽位部件</div>
            </div>
          </div>
          <div class="flex gap-3">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center flex-shrink-0">
              <el-icon class="text-orange-500"><MagicStick /></el-icon>
            </div>
            <div>
              <div class="font-medium mb-1">语义解析</div>
              <div class="text-text-muted text-xs">将结构化减字映射为音高/时值，标注置信度与不确定性</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Recognition Results -->
    <div v-else class="space-y-4">
      <!-- Toolbar -->
      <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
          <el-button @click="recognitionDone = false; imagePreview = ''; uploadedImage = null" text>
            <el-icon class="mr-1"><Back /></el-icon>
            重新上传
          </el-button>
          <el-divider direction="vertical" />
          <span class="text-sm text-text-muted">共识别 <b class="text-text-warm">{{ recognizedChars.length }}</b> 个谱字</span>
        </div>
        <div class="flex items-center gap-2">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button value="grid">
              <el-icon><Grid /></el-icon>
            </el-radio-button>
            <el-radio-button value="list">
              <el-icon><List /></el-icon>
            </el-radio-button>
          </el-radio-group>
          <el-button type="primary" size="small" @click="exportResult">
            <el-icon class="mr-1"><Download /></el-icon>
            导出结果
          </el-button>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
        <!-- Original Image Panel -->
        <el-card shadow="never" class="border-border-warm">
          <template #header>
            <div class="flex items-center gap-2 text-sm">
              <el-icon class="text-primary"><Picture /></el-icon>
              <span class="font-semibold">原图</span>
            </div>
          </template>
          <div class="rounded-lg overflow-hidden bg-bg-paper">
            <img :src="imagePreview" class="w-full object-contain" alt="original" />
          </div>
        </el-card>

        <!-- Recognition Grid -->
        <el-card shadow="never" class="border-border-warm">
          <template #header>
            <div class="flex items-center gap-2 text-sm">
              <el-icon class="text-primary"><Grid /></el-icon>
              <span class="font-semibold">识别结果</span>
            </div>
          </template>

          <div v-if="viewMode === 'grid'" class="grid grid-cols-4 gap-3">
            <div
              v-for="(ch, i) in recognizedChars"
              :key="ch.id"
              @click="selectChar(i)"
              @dblclick="openEditDialog(i)"
              class="relative p-3 rounded-lg border text-center cursor-pointer transition-all duration-200"
              :class="[
                selectedCharIndex === i ? 'border-primary bg-accent-light/30 shadow-sm' : 'border-border-warm hover:border-primary/40',
                ch.confidence < 0.7 ? 'jianzi-char uncertain' : ''
              ]"
            >
              <div class="text-2xl mb-1" style="font-family: 'KaiTi', serif">{{ ch.char }}</div>
              <div class="text-xs text-text-muted">{{ ch.pitch.solfege }}</div>
              <div
                class="confidence-bar mt-1 w-full"
                :style="{
                  width: (ch.confidence * 100) + '%',
                  backgroundColor: getConfidenceColor(ch.confidence)
                }"
              />
            </div>
          </div>

          <div v-else class="space-y-2">
            <div
              v-for="(ch, i) in recognizedChars"
              :key="ch.id"
              @click="selectChar(i)"
              @dblclick="openEditDialog(i)"
              class="flex items-center gap-3 p-2 rounded-lg cursor-pointer transition-colors"
              :class="selectedCharIndex === i ? 'bg-accent-light/30' : 'hover:bg-bg-paper'"
            >
              <div class="text-xl w-10 text-center" style="font-family: 'KaiTi', serif">{{ ch.char }}</div>
              <div class="flex-1 text-xs">
                <div>{{ ch.components.rightHand }} · {{ ch.components.type === 'open' ? '散音' : ch.components.type === 'harmonic' ? '泛音' : '按音' }}</div>
                <div class="text-text-muted">弦{{ ch.components.string }}{{ ch.components.hui ? ' · 徽' + ch.components.hui : '' }}</div>
              </div>
              <div class="text-sm font-mono" :style="{ color: getConfidenceColor(ch.confidence) }">
                {{ (ch.confidence * 100).toFixed(0) }}%
              </div>
              <el-button text size="small" @click.stop="openEditDialog(i)">
                <el-icon><Edit /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>

        <!-- Detail Panel -->
        <el-card shadow="never" class="border-border-warm">
          <template #header>
            <div class="flex items-center gap-2 text-sm">
              <el-icon class="text-primary"><InfoFilled /></el-icon>
              <span class="font-semibold">详细信息</span>
            </div>
          </template>

          <div v-if="selectedChar" class="space-y-4">
            <!-- Character display -->
            <div class="text-center p-4 rounded-xl bg-bg-paper">
              <div class="text-5xl mb-2" style="font-family: 'KaiTi', serif">{{ selectedChar.char }}</div>
              <el-tag
                :type="selectedChar.confidence >= 0.9 ? 'success' : selectedChar.confidence >= 0.7 ? 'warning' : 'danger'"
                size="small"
              >
                置信度: {{ (selectedChar.confidence * 100).toFixed(1) }}% ({{ getConfidenceLabel(selectedChar.confidence) }})
              </el-tag>
            </div>

            <!-- Structure breakdown -->
            <div class="space-y-2">
              <h4 class="text-sm font-semibold text-text-warm">结构分析</h4>
              <el-descriptions :column="1" size="small" border>
                <el-descriptions-item label="右手指法">
                  <el-tag size="small" type="info">{{ selectedChar.components.rightHand }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="弦序">
                  第{{ selectedChar.components.string }}弦
                </el-descriptions-item>
                <el-descriptions-item label="左手指法">
                  {{ selectedChar.components.leftHand || '—' }}
                </el-descriptions-item>
                <el-descriptions-item label="徽位">
                  {{ selectedChar.components.hui ? '第' + selectedChar.components.hui + '徽' : '—' }}
                </el-descriptions-item>
                <el-descriptions-item label="类型">
                  <el-tag size="small" :type="selectedChar.components.type === 'harmonic' ? 'success' : selectedChar.components.type === 'pressed' ? 'warning' : ''">
                    {{ selectedChar.components.type === 'open' ? '散音' : selectedChar.components.type === 'harmonic' ? '泛音' : '按音' }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- Pitch info -->
            <div class="space-y-2">
              <h4 class="text-sm font-semibold text-text-warm">音高信息</h4>
              <div class="grid grid-cols-3 gap-2 text-center">
                <div class="p-2 rounded-lg bg-bg-paper">
                  <div class="text-xs text-text-muted">唱名</div>
                  <div class="text-lg font-bold text-primary">{{ selectedChar.pitch.solfege }}</div>
                </div>
                <div class="p-2 rounded-lg bg-bg-paper">
                  <div class="text-xs text-text-muted">音名</div>
                  <div class="text-lg font-bold text-primary">{{ selectedChar.pitch.noteName }}</div>
                </div>
                <div class="p-2 rounded-lg bg-bg-paper">
                  <div class="text-xs text-text-muted">MIDI</div>
                  <div class="text-lg font-bold text-primary">{{ selectedChar.pitch.midi }}</div>
                </div>
              </div>
            </div>

            <el-button type="primary" class="w-full" @click="openEditDialog(selectedCharIndex)">
              <el-icon class="mr-1"><Edit /></el-icon>
              编辑此谱字
            </el-button>
          </div>

          <div v-else class="text-center py-12 text-text-muted">
            <el-icon :size="40" class="mb-2"><InfoFilled /></el-icon>
            <p class="text-sm">点击左侧谱字查看详情<br>双击可编辑</p>
          </div>
        </el-card>
      </div>

      <!-- 谱面预览 -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2 text-sm">
              <el-icon class="text-primary"><View /></el-icon>
              <span class="font-semibold" style="font-family: 'KaiTi', serif">谱面预览</span>
            </div>
            <el-radio-group v-model="previewFormat" size="small">
              <el-radio-button value="jianpu">简谱</el-radio-button>
              <el-radio-button value="staff">五线谱</el-radio-button>
            </el-radio-group>
          </div>
        </template>

        <!-- 简谱预览 (Jianpu numbered notation) -->
        <div v-if="previewFormat === 'jianpu'" class="space-y-4">
          <div class="flex flex-wrap gap-1 justify-center">
            <div
              v-for="(note, i) in jianpuPreviewNotes"
              :key="note.id"
              @click="selectChar(i)"
              class="relative px-3 py-4 text-center cursor-pointer rounded transition-all min-w-[36px]"
              :class="selectedCharIndex === i ? 'bg-accent-light/50 ring-1 ring-primary/30' : 'hover:bg-bg-paper'"
            >
              <!-- 上方加点 (高八度) -->
              <div v-if="note.octaveDots > 0" class="absolute top-1 left-1/2 -translate-x-1/2 flex gap-0.5">
                <div v-for="d in note.octaveDots" :key="d" class="w-1 h-1 rounded-full bg-text-warm" />
              </div>
              <!-- 音符数字 -->
              <div class="text-xl font-bold" style="font-family: 'SimSun', serif"
                :class="note.type === 'harmonic' ? 'text-green-600' : note.type === 'pressed' ? 'text-amber-700' : 'text-text-warm'">
                {{ note.solfege }}
              </div>
              <!-- 下方加点 (低八度) -->
              <div v-if="note.octaveDots < 0" class="absolute bottom-1 left-1/2 -translate-x-1/2 flex gap-0.5">
                <div v-for="d in Math.abs(note.octaveDots)" :key="d" class="w-1 h-1 rounded-full bg-text-warm" />
              </div>
            </div>
          </div>
          <!-- 减字对照 -->
          <div class="flex flex-wrap gap-1 justify-center border-t border-border-warm pt-3">
            <div
              v-for="note in jianpuPreviewNotes"
              :key="'jz-' + note.id"
              class="px-3 py-1 text-center min-w-[36px] text-xs text-text-muted"
              style="font-family: 'KaiTi', serif"
            >
              {{ note.char }}
            </div>
          </div>
        </div>

        <!-- 五线谱预览 (Staff notation SVG) -->
        <div v-else class="overflow-x-auto">
          <svg :width="staffPreviewTotalWidth" height="160" class="mx-auto">
            <!-- Clef area -->
            <text x="15" y="68" font-size="36" fill="#333" font-family="serif">𝄞</text>

            <!-- Staff lines (5 lines from y=40 to y=80, 10px spacing) -->
            <line v-for="l in 5" :key="l"
              :x1="50" :y1="40 + (l-1) * 10" :x2="staffPreviewTotalWidth - 20" :y2="40 + (l-1) * 10"
              stroke="#999" stroke-width="0.8" />

            <!-- Notes -->
            <g v-for="(note, i) in staffPreviewNotes" :key="note.id"
              :transform="`translate(${80 + note.x}, 0)`"
              @click="selectChar(i)"
              class="cursor-pointer"
            >
              <!-- Ledger lines if needed -->
              <line v-if="note.y >= 90" x1="-8" :y1="90" x2="18" :y2="90" stroke="#999" stroke-width="0.8" />
              <line v-if="note.y >= 100" x1="-8" :y1="100" x2="18" :y2="100" stroke="#999" stroke-width="0.8" />
              <line v-if="note.y <= 30" x1="-8" :y1="30" x2="18" :y2="30" stroke="#999" stroke-width="0.8" />

              <!-- Sharp sign -->
              <text v-if="note.hasSharp" :x="-12" :y="note.y + 4" font-size="12" fill="#333">♯</text>

              <!-- Note head (filled quarter note style) -->
              <ellipse cx="5" :cy="note.y" rx="6" ry="4.5"
                :fill="selectedCharIndex === i ? '#8B4513' : '#333'"
                :transform-origin="`5 ${note.y}`" transform="rotate(-15, 5, 0)"
              />

              <!-- Stem -->
              <line v-if="note.y >= 60" x1="11" :y1="note.y" x2="11" :y2="note.y - 30"
                stroke="#333" stroke-width="1.2" />
              <line v-else x1="-1" :y1="note.y" x2="-1" :y2="note.y + 30"
                stroke="#333" stroke-width="1.2" />

              <!-- Solfege label below -->
              <text x="5" y="115" text-anchor="middle" font-size="9" fill="#8D6E63">
                {{ recognizedChars[i]?.pitch.solfege }}
              </text>
            </g>
          </svg>
        </div>

        <!-- Action buttons -->
        <div class="flex items-center justify-end gap-3 mt-4 pt-4 border-t border-border-warm">
          <el-button @click="exportResult">
            <el-icon class="mr-1"><Download /></el-icon>
            导出JSON
          </el-button>
          <el-button type="primary" @click="sendToEditor">
            <el-icon class="mr-1"><Right /></el-icon>
            发送到编辑器
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="editDialogVisible" title="编辑谱字" width="480px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="80px" size="default">
        <el-form-item label="谱字">
          <el-input v-model="editForm.char" style="font-family: 'KaiTi', serif; font-size: 1.2rem" />
        </el-form-item>
        <el-form-item label="右手指法">
          <el-select v-model="editForm.components.rightHand" placeholder="选择指法">
            <el-option v-for="rh in rightHandOptions" :key="rh" :label="rh" :value="rh" />
          </el-select>
        </el-form-item>
        <el-form-item label="弦序">
          <el-select v-model="editForm.components.string" placeholder="选择弦">
            <el-option v-for="s in 7" :key="s" :label="'第' + s + '弦'" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="左手指法">
          <el-select v-model="editForm.components.leftHand" placeholder="选择指法" clearable>
            <el-option label="无" :value="null" />
            <el-option v-for="lh in leftHandOptions.filter(x => x !== '无')" :key="lh" :label="lh" :value="lh" />
          </el-select>
        </el-form-item>
        <el-form-item label="徽位">
          <el-select v-model="editForm.components.hui" placeholder="选择徽位" clearable>
            <el-option label="无" :value="null" />
            <el-option v-for="h in 13" :key="h" :label="'第' + h + '徽'" :value="h" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="editForm.components.type">
            <el-radio value="open">散音</el-radio>
            <el-radio value="pressed">按音</el-radio>
            <el-radio value="harmonic">泛音</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
