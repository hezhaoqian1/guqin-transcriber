<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  SAMPLE_JIANZI_DATA, STANDARD_TUNING, TUNINGS as LOCAL_TUNINGS,
  RIGHT_HAND_TECHNIQUES, LEFT_HAND_TECHNIQUES,
  calculatePitch, midiToNoteName, midiToSolfege
} from '@/data/jianzipu.js'
import { fetchTunings } from '@/api/tuning.js'

const route = useRoute()

const TUNINGS = ref([...LOCAL_TUNINGS])
const currentTuning = ref(STANDARD_TUNING)
const scoreData = ref(JSON.parse(JSON.stringify(SAMPLE_JIANZI_DATA)))

onMounted(async () => {
  // Check if navigated from recognition page with data
  if (route.query.from === 'recognition') {
    try {
      const raw = sessionStorage.getItem('recognitionData')
      if (raw) {
        const parsed = JSON.parse(raw)
        if (Array.isArray(parsed) && parsed.length > 0) {
          // Ensure each item has a duration field (recognition data may not include it)
          scoreData.value = parsed.map(item => ({
            ...item,
            duration: item.duration || 1.0,
          }))
          sessionStorage.removeItem('recognitionData')
        }
      }
    } catch (e) {
      console.error('加载识别数据失败:', e)
    }
  }

  try {
    const res = await fetchTunings()
    if (res.code === 200 && res.data && res.data.length > 0) {
      TUNINGS.value = res.data.map(t => ({
        name: t.name,
        alias: t.alias || '',
        description: t.description || '',
        strings: (t.strings || []).map(s => ({
          number: s.stringNumber,
          openPitch: s.openPitch,
          solfege: s.solfege,
          noteName: s.noteName,
        })),
      }))
      currentTuning.value = TUNINGS.value[0]
    }
  } catch (e) {
    console.error('加载定弦失败，使用本地数据:', e)
  }
})
const selectedIndex = ref(-1)
const outputFormat = ref('jianpu')
const showStructureTree = ref(true)
const editingCell = ref(-1)
const tempEditValue = ref('')
const beatsPerMeasure = ref(4)
const tempo = ref(60)
const defaultDuration = ref(1.0)
const exportFormat = ref('txt')

// 简谱音符渲染
const jianpuNotes = computed(() => {
  return scoreData.value.map(item => {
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

// 五线谱音符位置计算（含时值和累加X坐标）
const staffNotes = computed(() => {
  const notePositions = { 'C': 0, 'D': 1, 'E': 2, 'F': 3, 'G': 4, 'A': 5, 'B': 6 }
  let xAccum = 0
  return scoreData.value.map(item => {
    const midi = item.pitch.midi
    const noteName = midiToNoteName(midi)
    const match = noteName.match(/^([A-G])(#?)(\d)$/)
    const duration = item.duration || 1.0
    const x = xAccum
    xAccum += duration * 50
    if (!match) return { x, y: 50, hasSharp: false, midi, duration, id: item.id }
    const [, note, sharp, octStr] = match
    const oct = parseInt(octStr)
    const pos = notePositions[note] + (oct - 4) * 7
    const y = 85 - pos * 5
    return { x, y, hasSharp: sharp === '#', noteName: note + oct, midi, duration, id: item.id }
  })
})

const staffTotalWidth = computed(() => {
  if (staffNotes.value.length === 0) return 600
  const last = staffNotes.value[staffNotes.value.length - 1]
  return Math.max(600, last.x + (last.duration || 1) * 50 + 100)
})

function selectNote(index) {
  selectedIndex.value = index
}

function startInlineEdit(index) {
  editingCell.value = index
  tempEditValue.value = scoreData.value[index].char
}

function finishInlineEdit(index) {
  if (editingCell.value === index) {
    scoreData.value[index].char = tempEditValue.value
    editingCell.value = -1
  }
}

function deleteNote(index) {
  scoreData.value.splice(index, 1)
  if (selectedIndex.value >= scoreData.value.length) {
    selectedIndex.value = scoreData.value.length - 1
  }
}

function addNote() {
  const newNote = {
    id: Date.now(),
    char: '散勾一',
    components: { rightHand: '勾', string: 1, leftHand: null, hui: null, fen: null, type: 'open' },
    pitch: { solfege: '5', noteName: 'C3', midi: 48 },
    confidence: 1.0,
    duration: defaultDuration.value,
  }
  scoreData.value.push(newNote)
  selectedIndex.value = scoreData.value.length - 1
}

function changeTuning(tuningName) {
  const tuning = TUNINGS.value.find(t => t.name === tuningName)
  if (tuning) {
    currentTuning.value = tuning
    recalculateAllPitches()
  }
}

function recalculateAllPitches() {
  scoreData.value.forEach(item => {
    const result = calculatePitch(
      item.components.string,
      item.components.hui,
      item.components.type,
      currentTuning.value
    )
    if (result) {
      item.pitch = result
    }
  })
}

// MIDI音高转MusicXML音名和八度
function midiToPitchInfo(midi) {
  const noteNames = ['C', 'C', 'D', 'D', 'E', 'F', 'F', 'G', 'G', 'A', 'A', 'B']
  const alters =    [ 0,   1,   0,   1,   0,   0,   1,   0,   1,   0,   1,   0 ]
  const index = midi % 12
  const octave = Math.floor(midi / 12) - 1
  return {
    step: noteNames[index],
    alter: alters[index],
    octave: octave,
  }
}

// 时值转MusicXML type和duration
function durationToMusicXML(dur) {
  const divisions = 4 // 每四分音符4个division
  if (dur >= 4) return { type: 'whole', duration: divisions * 4 }
  if (dur >= 2) return { type: 'half', duration: divisions * 2 }
  if (dur >= 1) return { type: 'quarter', duration: divisions }
  if (dur >= 0.5) return { type: 'eighth', duration: divisions / 2 }
  return { type: '16th', duration: divisions / 4 }
}

function generateMusicXML() {
  const divisions = 4
  const keyFifths = 0 // C major
  let measures = []
  let currentMeasureNotes = []
  let beatCount = 0

  scoreData.value.forEach((item) => {
    const dur = item.duration || 1.0
    const pitchInfo = midiToPitchInfo(item.pitch.midi)
    const durationInfo = durationToMusicXML(dur)

    let pitchXML = `
          <pitch>
            <step>${pitchInfo.step}</step>${pitchInfo.alter ? `\n            <alter>${pitchInfo.alter}</alter>` : ''}
            <octave>${pitchInfo.octave}</octave>
          </pitch>`

    currentMeasureNotes.push(
      `        <note>${pitchXML}
          <duration>${durationInfo.duration}</duration>
          <type>${durationInfo.type}</type>
        </note>`
    )

    beatCount += dur
    if (beatCount >= beatsPerMeasure.value) {
      measures.push(currentMeasureNotes)
      currentMeasureNotes = []
      beatCount = 0
    }
  })

  // 剩余音符放入最后一小节
  if (currentMeasureNotes.length > 0) {
    measures.push(currentMeasureNotes)
  }

  const measuresXML = measures.map((notes, idx) => {
    let attrXML = ''
    if (idx === 0) {
      attrXML = `
      <attributes>
        <divisions>${divisions}</divisions>
        <key>
          <fifths>${keyFifths}</fifths>
        </key>
        <time>
          <beats>${beatsPerMeasure.value}</beats>
          <beat-type>4</beat-type>
        </time>
        <clef>
          <sign>G</sign>
          <line>2</line>
        </clef>
      </attributes>
      <direction placement="above">
        <direction-type>
          <metronome>
            <beat-unit>quarter</beat-unit>
            <per-minute>${tempo.value}</per-minute>
          </metronome>
        </direction-type>
      </direction>`
    }
    return `    <measure number="${idx + 1}">${attrXML}
${notes.join('\n')}
    </measure>`
  }).join('\n')

  return `<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE score-partwise PUBLIC "-//Recordare//DTD MusicXML 3.1 Partwise//EN"
  "http://www.musicxml.org/dtds/partwise.dtd">
<score-partwise version="3.1">
  <work>
    <work-title>古琴曲 - ${currentTuning.value.name}</work-title>
  </work>
  <identification>
    <encoding>
      <software>古琴减字谱编辑器</software>
      <encoding-date>${new Date().toISOString().split('T')[0]}</encoding-date>
    </encoding>
  </identification>
  <part-list>
    <score-part id="P1">
      <part-name>古琴</part-name>
      <score-instrument id="P1-I1">
        <instrument-name>Guqin</instrument-name>
      </score-instrument>
    </score-part>
  </part-list>
  <part id="P1">
${measuresXML}
  </part>
</score-partwise>`
}

function exportScore() {
  let content = ''
  let filename = ''
  let mimeType = ''

  if (exportFormat.value === 'musicxml') {
    content = generateMusicXML()
    filename = 'guqin_score.musicxml'
    mimeType = 'application/vnd.recordare.musicxml+xml'
  } else if (exportFormat.value === 'json') {
    const exportData = {
      tuning: currentTuning.value.name,
      beatsPerMeasure: beatsPerMeasure.value,
      tempo: tempo.value,
      notes: scoreData.value,
    }
    content = JSON.stringify(exportData, null, 2)
    filename = 'guqin_score.json'
    mimeType = 'application/json'
  } else {
    // txt - 简谱文本
    const lines = scoreData.value.map(n => {
      if (outputFormat.value === 'jianpu') {
        return n.pitch.solfege
      }
      return n.pitch.noteName
    })
    content = outputFormat.value === 'jianpu'
      ? `1=${currentTuning.value.strings[2].noteName} ${beatsPerMeasure.value}/4 ♩=${tempo.value}\n${lines.join(' ')}`
      : lines.join(' ')
    filename = 'guqin_score.txt'
    mimeType = 'text/plain'
  }

  const blob = new Blob([content], { type: mimeType })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success(`乐谱已导出为 ${exportFormat.value.toUpperCase()} 格式`)
}

function printScore() {
  const printWindow = window.open('', '_blank', 'width=800,height=600')
  if (!printWindow) {
    ElMessage.error('无法打开打印窗口，请允许弹出窗口')
    return
  }

  const lines = scoreData.value.map(n => n.pitch.solfege)
  const jianpuText = `1=${currentTuning.value.strings[2].noteName}  ${beatsPerMeasure.value}/4  ♩=${tempo.value}`

  // 按小节分组
  const measures = []
  for (let i = 0; i < lines.length; i += beatsPerMeasure.value) {
    measures.push(lines.slice(i, i + beatsPerMeasure.value).join('  '))
  }

  const jianziChars = scoreData.value.map(n => n.char)
  const jianziMeasures = []
  for (let i = 0; i < jianziChars.length; i += beatsPerMeasure.value) {
    jianziMeasures.push(jianziChars.slice(i, i + beatsPerMeasure.value).join('  '))
  }

  printWindow.document.write(`<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>古琴乐谱打印</title>
  <style>
    body {
      font-family: 'KaiTi', 'SimSun', serif;
      padding: 40px;
      color: #333;
    }
    h1 { text-align: center; font-size: 24px; margin-bottom: 8px; }
    .meta { text-align: center; color: #666; font-size: 14px; margin-bottom: 24px; }
    .section-title { font-size: 16px; font-weight: bold; margin: 20px 0 10px; border-bottom: 1px solid #ccc; padding-bottom: 4px; }
    .jianpu-header { font-size: 14px; color: #555; margin-bottom: 12px; }
    .measure-line { font-size: 22px; letter-spacing: 6px; line-height: 2; font-family: 'SimSun', serif; }
    .jianzi-line { font-size: 18px; letter-spacing: 6px; line-height: 2; }
    .tuning-info { font-size: 12px; color: #888; margin-top: 30px; text-align: center; }
    @media print {
      body { padding: 20px; }
    }
  </style>
</head>
<body>
  <h1>古琴曲</h1>
  <div class="meta">定弦：${currentTuning.value.name} | 散音：${currentTuning.value.strings.map(s => s.solfege).join('-')}</div>

  <div class="section-title">简谱</div>
  <div class="jianpu-header">${jianpuText}</div>
  ${measures.map(m => `<div class="measure-line">${m}  |</div>`).join('\n  ')}

  <div class="section-title">减字谱</div>
  ${jianziMeasures.map(m => `<div class="jianzi-line">${m}  |</div>`).join('\n  ')}

  <div class="tuning-info">
    音名：${currentTuning.value.strings.map(s => s.noteName).join('-')} | 共 ${scoreData.value.length} 音
  </div>
</body>
</html>`)
  printWindow.document.close()
  printWindow.focus()
  setTimeout(() => {
    printWindow.print()
  }, 300)
}

async function shareScore() {
  const lines = scoreData.value.map(n => n.pitch.solfege)
  const jianpuText = `1=${currentTuning.value.strings[2].noteName} ${beatsPerMeasure.value}/4 ♩=${tempo.value}\n${lines.join(' ')}`

  const jianziText = scoreData.value.map(n => n.char).join(' ')

  const shareText = `【古琴曲 - ${currentTuning.value.name}】\n\n` +
    `定弦：${currentTuning.value.name}\n` +
    `散音：${currentTuning.value.strings.map(s => s.solfege).join('-')}\n\n` +
    `简谱：\n${jianpuText}\n\n` +
    `减字谱：\n${jianziText}`

  try {
    await navigator.clipboard.writeText(shareText)
    ElMessage.success('乐谱内容已复制到剪贴板')
  } catch (e) {
    // 降级方案：使用 textarea 复制
    const textarea = document.createElement('textarea')
    textarea.value = shareText
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    document.body.removeChild(textarea)
    ElMessage.success('乐谱内容已复制到剪贴板')
  }
}

const selectedNoteDetail = computed(() => {
  if (selectedIndex.value < 0 || selectedIndex.value >= scoreData.value.length) return null
  return scoreData.value[selectedIndex.value]
})
</script>

<template>
  <div class="max-w-7xl mx-auto space-y-4">
    <!-- Toolbar -->
    <el-card shadow="never" class="border-border-warm">
      <div class="flex items-center justify-between flex-wrap gap-3">
        <div class="flex items-center gap-3">
          <el-select v-model="currentTuning.name" size="small" style="width: 140px" @change="changeTuning">
            <el-option v-for="t in TUNINGS" :key="t.name" :label="t.name" :value="t.name">
              <span>{{ t.name }}</span>
              <span class="text-text-muted text-xs ml-2">{{ t.alias }}</span>
            </el-option>
          </el-select>

          <el-divider direction="vertical" />

          <el-radio-group v-model="outputFormat" size="small">
            <el-radio-button value="jianpu">简谱</el-radio-button>
            <el-radio-button value="staff">五线谱</el-radio-button>
          </el-radio-group>

          <el-divider direction="vertical" />

          <div class="flex items-center gap-2 text-sm">
            <span class="text-text-muted">拍号</span>
            <el-input-number v-model="beatsPerMeasure" :min="2" :max="8" size="small" style="width: 80px" />
            <span class="text-text-muted">/4</span>
          </div>

          <div class="flex items-center gap-2 text-sm">
            <span class="text-text-muted">♩=</span>
            <el-input-number v-model="tempo" :min="30" :max="200" :step="5" size="small" style="width: 90px" />
          </div>
        </div>

        <div class="flex items-center gap-2">
          <el-select v-model="defaultDuration" size="small" style="width: 100px" placeholder="时值">
            <el-option label="全音符" :value="4" />
            <el-option label="二分" :value="2" />
            <el-option label="四分" :value="1" />
            <el-option label="八分" :value="0.5" />
            <el-option label="十六分" :value="0.25" />
          </el-select>
          <el-button size="small" @click="addNote">
            <el-icon class="mr-1"><Plus /></el-icon>
            添加音符
          </el-button>

          <el-divider direction="vertical" />

          <el-select v-model="exportFormat" size="small" style="width: 120px" placeholder="导出格式">
            <el-option label="文本 (TXT)" value="txt" />
            <el-option label="MusicXML" value="musicxml" />
            <el-option label="JSON" value="json" />
          </el-select>
          <el-button size="small" type="primary" @click="exportScore">
            <el-icon class="mr-1"><Download /></el-icon>
            导出
          </el-button>
          <el-button size="small" @click="printScore">
            <el-icon class="mr-1"><Printer /></el-icon>
            打印
          </el-button>
          <el-button size="small" @click="shareScore">
            <el-icon class="mr-1"><Share /></el-icon>
            复制分享
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- Three-view panel layout -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <!-- Panel 1: Jianzipu View (减字谱) -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2 text-sm">
              <div class="w-3 h-3 rounded-full bg-amber-500" />
              <span class="font-semibold">减字谱</span>
            </div>
            <el-tag size="small" type="info">{{ scoreData.length }} 字</el-tag>
          </div>
        </template>

        <div class="grid grid-cols-4 gap-2">
          <div
            v-for="(item, i) in scoreData"
            :key="item.id"
            @click="selectNote(i)"
            @dblclick="startInlineEdit(i)"
            class="relative p-2 rounded-lg border text-center cursor-pointer transition-all"
            :class="[
              selectedIndex === i ? 'border-primary bg-accent-light/30 ring-1 ring-primary/20' : 'border-border-warm hover:border-primary/40',
              item.confidence < 0.7 ? 'border-dashed border-red-300' : ''
            ]"
          >
            <div v-if="editingCell !== i" class="text-xl" style="font-family: 'KaiTi', serif">{{ item.char }}</div>
            <el-input
              v-else
              v-model="tempEditValue"
              size="small"
              @blur="finishInlineEdit(i)"
              @keyup.enter="finishInlineEdit(i)"
              autofocus
              style="font-family: 'KaiTi', serif"
            />
            <div class="text-xs text-text-muted mt-0.5">{{ item.pitch.solfege }}</div>
            <el-button
              v-if="selectedIndex === i"
              class="absolute -top-2 -right-2"
              circle size="small" type="danger"
              @click.stop="deleteNote(i)"
              style="width: 18px; height: 18px; font-size: 10px"
            >
              <el-icon :size="10"><Close /></el-icon>
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- Panel 2: Structure Tree (结构树) -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center gap-2 text-sm">
            <div class="w-3 h-3 rounded-full bg-blue-500" />
            <span class="font-semibold">结构树</span>
          </div>
        </template>

        <div v-if="selectedNoteDetail" class="space-y-4">
          <div class="text-center p-3 rounded-xl bg-bg-paper">
            <div class="text-4xl mb-1" style="font-family: 'KaiTi', serif">{{ selectedNoteDetail.char }}</div>
          </div>

          <!-- Tree structure visualization -->
          <div class="pl-4 border-l-2 border-primary/20 space-y-3">
            <div class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-red-400 border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">右手指法</div>
                <div class="font-semibold text-sm">{{ selectedNoteDetail.components.rightHand }}
                  <span class="text-text-muted font-normal ml-1">
                    {{ RIGHT_HAND_TECHNIQUES[selectedNoteDetail.components.rightHand]?.description || '' }}
                  </span>
                </div>
              </div>
            </div>

            <div class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-blue-400 border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">弦序</div>
                <div class="font-semibold text-sm">第 {{ selectedNoteDetail.components.string }} 弦</div>
              </div>
            </div>

            <div v-if="selectedNoteDetail.components.leftHand" class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-green-400 border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">左手指法</div>
                <div class="font-semibold text-sm">{{ selectedNoteDetail.components.leftHand }}
                  <span class="text-text-muted font-normal ml-1">
                    {{ LEFT_HAND_TECHNIQUES[selectedNoteDetail.components.leftHand]?.description || '' }}
                  </span>
                </div>
              </div>
            </div>

            <div v-if="selectedNoteDetail.components.hui" class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-amber-400 border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">徽位</div>
                <div class="font-semibold text-sm">第 {{ selectedNoteDetail.components.hui }} 徽</div>
              </div>
            </div>

            <div class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-purple-400 border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">发音类型</div>
                <div class="font-semibold text-sm">
                  <el-tag size="small" :type="selectedNoteDetail.components.type === 'harmonic' ? 'success' : selectedNoteDetail.components.type === 'pressed' ? 'warning' : 'info'">
                    {{ selectedNoteDetail.components.type === 'open' ? '散音' : selectedNoteDetail.components.type === 'harmonic' ? '泛音' : '按音' }}
                  </el-tag>
                </div>
              </div>
            </div>

            <div class="relative">
              <div class="absolute -left-[17px] top-1 w-3 h-3 rounded-full bg-primary border-2 border-white" />
              <div class="pl-4">
                <div class="text-xs text-text-muted">音高</div>
                <div class="font-semibold text-sm">
                  {{ selectedNoteDetail.pitch.noteName }}
                  <span class="text-text-muted ml-1">唱名: {{ selectedNoteDetail.pitch.solfege }}</span>
                  <span class="text-text-muted ml-1">MIDI: {{ selectedNoteDetail.pitch.midi }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="text-center py-16 text-text-muted">
          <el-icon :size="36"><Connection /></el-icon>
          <p class="mt-2 text-sm">点击减字谱面板中的谱字<br>查看结构分析</p>
        </div>
      </el-card>

      <!-- Panel 3: Modern Notation (简谱/五线谱) -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center gap-2 text-sm">
            <div class="w-3 h-3 rounded-full bg-green-500" />
            <span class="font-semibold">{{ outputFormat === 'jianpu' ? '简谱' : '五线谱' }}</span>
          </div>
        </template>

        <!-- Jianpu (numbered notation) -->
        <div v-if="outputFormat === 'jianpu'" class="space-y-4">
          <div class="text-center text-sm text-text-muted mb-3">
            1={{ currentTuning.strings[2].noteName }} &nbsp; {{ beatsPerMeasure }}/4 &nbsp; ♩={{ tempo }}
          </div>
          <div class="flex flex-wrap gap-1 justify-center">
            <div
              v-for="(note, i) in jianpuNotes"
              :key="note.id"
              @click="selectNote(i)"
              class="relative px-3 py-4 text-center cursor-pointer rounded transition-all min-w-[36px]"
              :class="selectedIndex === i ? 'bg-accent-light/50 ring-1 ring-primary/30' : 'hover:bg-bg-paper'"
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
              <!-- 小节线 -->
              <div v-if="(i + 1) % beatsPerMeasure === 0 && i < jianpuNotes.length - 1"
                class="absolute right-0 top-2 bottom-2 w-px bg-text-warm/30" />
            </div>
          </div>
          <!-- 减字对照 -->
          <div class="flex flex-wrap gap-1 justify-center border-t border-border-warm pt-3">
            <div
              v-for="(note, i) in jianpuNotes"
              :key="'jz-' + note.id"
              class="px-3 py-1 text-center min-w-[36px] text-xs text-text-muted"
              style="font-family: 'KaiTi', serif"
            >
              {{ note.char }}
            </div>
          </div>
        </div>

        <!-- Staff notation (improved SVG) -->
        <div v-else class="overflow-x-auto">
          <svg :width="staffTotalWidth" height="180" class="mx-auto">
            <!-- Clef area -->
            <text x="15" y="68" font-size="36" fill="#333" font-family="serif">𝄞</text>

            <!-- Staff lines -->
            <line v-for="l in 5" :key="l"
              :x1="50" :y1="40 + (l-1) * 10" :x2="staffTotalWidth - 20" :y2="40 + (l-1) * 10"
              stroke="#999" stroke-width="0.8" />

            <!-- Notes -->
            <g v-for="(note, i) in staffNotes" :key="note.id"
              :transform="`translate(${80 + note.x}, 0)`"
              @click="selectNote(i)"
              class="cursor-pointer"
            >
              <!-- Ledger lines if needed -->
              <line v-if="note.y >= 90" x1="-8" :y1="90" x2="18" :y2="90" stroke="#999" stroke-width="0.8" />
              <line v-if="note.y >= 100" x1="-8" :y1="100" x2="18" :y2="100" stroke="#999" stroke-width="0.8" />
              <line v-if="note.y <= 30" x1="-8" :y1="30" x2="18" :y2="30" stroke="#999" stroke-width="0.8" />

              <!-- Sharp sign -->
              <text v-if="note.hasSharp" :x="-12" :y="note.y + 4" font-size="12" fill="#333">♯</text>

              <!-- Note head: whole note (duration >= 4) -->
              <ellipse v-if="note.duration >= 4" cx="5" :cy="note.y" rx="7" ry="5"
                fill="none" :stroke="selectedIndex === i ? '#8B4513' : '#333'" stroke-width="1.8"
                :transform-origin="`5 ${note.y}`" transform="rotate(-15, 5, 0)"
              />
              <!-- Note head: half note (duration >= 2) -->
              <ellipse v-else-if="note.duration >= 2" cx="5" :cy="note.y" rx="6" ry="4.5"
                fill="none" :stroke="selectedIndex === i ? '#8B4513' : '#333'" stroke-width="1.8"
                :transform-origin="`5 ${note.y}`" transform="rotate(-15, 5, 0)"
              />
              <!-- Note head: quarter/eighth/sixteenth (filled) -->
              <ellipse v-else cx="5" :cy="note.y" rx="6" ry="4.5"
                :fill="selectedIndex === i ? '#8B4513' : '#333'"
                :transform-origin="`5 ${note.y}`" transform="rotate(-15, 5, 0)"
              />

              <!-- Stem (not for whole notes) -->
              <template v-if="note.duration < 4">
                <!-- Stem up (note below middle line y=60) -->
                <line v-if="note.y >= 60" x1="11" :y1="note.y" x2="11" :y2="note.y - 30"
                  stroke="#333" stroke-width="1.2" />
                <!-- Stem down (note above middle line) -->
                <line v-else x1="-1" :y1="note.y" x2="-1" :y2="note.y + 30"
                  stroke="#333" stroke-width="1.2" />
              </template>

              <!-- Flag for eighth note (duration <= 0.5) -->
              <template v-if="note.duration <= 0.5 && note.duration > 0.25">
                <path v-if="note.y >= 60"
                  :d="`M 11 ${note.y - 30} Q 22 ${note.y - 22} 15 ${note.y - 14}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
                <path v-else
                  :d="`M -1 ${note.y + 30} Q -12 ${note.y + 22} -5 ${note.y + 14}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
              </template>

              <!-- Double flag for sixteenth note (duration <= 0.25) -->
              <template v-if="note.duration <= 0.25">
                <path v-if="note.y >= 60"
                  :d="`M 11 ${note.y - 30} Q 22 ${note.y - 22} 15 ${note.y - 14}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
                <path v-if="note.y >= 60"
                  :d="`M 11 ${note.y - 24} Q 22 ${note.y - 16} 15 ${note.y - 8}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
                <path v-if="note.y < 60"
                  :d="`M -1 ${note.y + 30} Q -12 ${note.y + 22} -5 ${note.y + 14}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
                <path v-if="note.y < 60"
                  :d="`M -1 ${note.y + 24} Q -12 ${note.y + 16} -5 ${note.y + 8}`"
                  fill="none" stroke="#333" stroke-width="1.2" />
              </template>

              <!-- Dot for dotted notes (1.5, 0.75, 3.0) -->
              <circle v-if="note.duration === 1.5 || note.duration === 0.75 || note.duration === 3.0"
                cx="14" :cy="note.y" r="1.5" fill="#333" />

              <!-- Note name label below -->
              <text x="5" y="115" text-anchor="middle" font-size="9" fill="#8D6E63">
                {{ scoreData[i]?.pitch.solfege }}
              </text>
            </g>

            <!-- Measure lines (based on beat accumulation) -->
            <template v-for="(note, i) in staffNotes" :key="'bar-' + i">
              <line v-if="(i + 1) % beatsPerMeasure === 0 && i < staffNotes.length - 1"
                :x1="80 + note.x + (note.duration || 1) * 50 - 10" y1="40"
                :x2="80 + note.x + (note.duration || 1) * 50 - 10" y2="80"
                stroke="#666" stroke-width="1" />
            </template>
          </svg>
        </div>
      </el-card>
    </div>

    <!-- Bottom info bar -->
    <el-card shadow="never" class="border-border-warm">
      <div class="flex items-center justify-between text-sm">
        <div class="flex items-center gap-4 text-text-muted">
          <span>定弦: <b class="text-text-warm">{{ currentTuning.name }}</b></span>
          <span>散音: <b class="text-text-warm">{{ currentTuning.strings.map(s => s.solfege).join('-') }}</b></span>
          <span>音名: <b class="text-text-warm">{{ currentTuning.strings.map(s => s.noteName).join('-') }}</b></span>
        </div>
        <div class="text-text-muted">
          <el-icon class="mr-1"><InfoFilled /></el-icon>
          提示: 双击减字谱面板中的谱字可直接编辑，三个面板联动同步更新
        </div>
      </div>
    </el-card>
  </div>
</template>
