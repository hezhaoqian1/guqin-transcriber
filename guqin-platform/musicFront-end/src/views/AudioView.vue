<script setup>
import { ref, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  AudioAnalyzer, generateDemoAudio,
  midiToNoteName, midiToSolfege, estimateTempo, estimateKey
} from '@/utils/audioAnalyzer.js'

const activeMode = ref('upload')
const audioFile = ref(null)
const audioUrl = ref('')
const isRecording = ref(false)
const isAnalyzing = ref(false)
const analysisDone = ref(false)
const playbackProgress = ref(0)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)

// Analysis results
const analysisResult = ref(null)
const detectedNotes = ref([])
const detectedBeats = ref([])
const currentNoteIndex = ref(-1)

// Recorder state
const mediaRecorder = ref(null)
const audioChunks = ref([])
const recordingDuration = ref(0)
let recordingTimer = null

// Audio playback state
let analyzer = null
let sourceNode = null
let playStartTime = 0
let playStartOffset = 0
let animFrameId = null

function handleAudioUpload(file) {
  audioFile.value = file.raw
  audioUrl.value = URL.createObjectURL(file.raw)
  analysisDone.value = false
  return false
}

async function useDemoAudio() {
  try {
    ElMessage.info('正在生成示例音频...')
    const blob = await generateDemoAudio()
    audioFile.value = blob
    audioUrl.value = URL.createObjectURL(blob)
    analysisDone.value = false
    ElMessage.success('示例音频已生成 (C4-D4-F4-G4-A4)')
  } catch (err) {
    console.error('生成示例音频失败:', err)
    ElMessage.error('生成示例音频失败')
  }
}

async function startRecording() {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    mediaRecorder.value = new MediaRecorder(stream)
    audioChunks.value = []

    mediaRecorder.value.ondataavailable = (e) => {
      audioChunks.value.push(e.data)
    }

    mediaRecorder.value.onstop = () => {
      const blob = new Blob(audioChunks.value, { type: 'audio/webm' })
      audioFile.value = blob
      audioUrl.value = URL.createObjectURL(blob)
      stream.getTracks().forEach(t => t.stop())
    }

    mediaRecorder.value.start()
    isRecording.value = true
    recordingDuration.value = 0
    recordingTimer = setInterval(() => {
      recordingDuration.value++
    }, 1000)
  } catch (err) {
    console.error('Recording failed:', err)
    ElMessage.error('无法访问麦克风')
  }
}

function stopRecording() {
  if (mediaRecorder.value && isRecording.value) {
    mediaRecorder.value.stop()
    isRecording.value = false
    clearInterval(recordingTimer)
  }
}

async function startAnalysis() {
  if (!audioFile.value) return
  isAnalyzing.value = true

  try {
    analyzer = new AudioAnalyzer()
    await analyzer.loadAudio(audioFile.value)
    const notes = analyzer.analyzeFullAudio()
    const totalDuration = analyzer.getDuration()

    // Map analysis results to display format
    detectedNotes.value = notes.map((n, i) => ({
      id: i,
      noteName: midiToNoteName(n.midi),
      solfege: midiToSolfege(n.midi),
      startTime: n.startTime,
      endTime: n.endTime,
      duration: n.duration,
      confidence: n.confidence,
      edited: false,
    }))

    duration.value = totalDuration

    // Generate beats
    detectedBeats.value = []
    const beatInterval = notes.length >= 3 ? 60 / estimateTempo(notes) : 0.5
    for (let t = 0; t < totalDuration; t += beatInterval) {
      detectedBeats.value.push({
        time: t,
        isMeasureStart: Math.round(t / beatInterval) % 4 === 0,
      })
    }

    analysisResult.value = {
      estimatedTempo: estimateTempo(notes),
      estimatedKey: estimateKey(notes),
      totalNotes: notes.length,
      totalDuration: totalDuration.toFixed(1),
    }

    analysisDone.value = true

    if (notes.length === 0) {
      ElMessage.warning('未检测到有效音符，请确认音频质量')
    } else {
      ElMessage.success(`分析完成，检测到 ${notes.length} 个音符`)
    }
  } catch (err) {
    console.error('音频分析失败:', err)
    ElMessage.error('音频分析失败: ' + err.message)
  } finally {
    isAnalyzing.value = false
  }
}

function togglePlayback() {
  if (isPlaying.value) {
    stopPlayback()
  } else {
    startPlayback()
  }
}

function startPlayback() {
  if (!analyzer || !analyzer.audioBuffer) return
  isPlaying.value = true
  playStartOffset = currentTime.value
  sourceNode = analyzer.play(playStartOffset)
  playStartTime = analyzer.audioContext.currentTime

  sourceNode.onended = () => {
    if (isPlaying.value) {
      stopPlayback()
      currentTime.value = 0
      playbackProgress.value = 0
      currentNoteIndex.value = -1
    }
  }

  updatePlaybackPosition()
}

function stopPlayback() {
  isPlaying.value = false
  if (sourceNode) {
    try { sourceNode.stop() } catch (e) { /* already stopped */ }
    sourceNode = null
  }
  if (animFrameId) {
    cancelAnimationFrame(animFrameId)
    animFrameId = null
  }
}

function updatePlaybackPosition() {
  if (!isPlaying.value || !analyzer) return

  const elapsed = analyzer.audioContext.currentTime - playStartTime
  currentTime.value = playStartOffset + elapsed
  playbackProgress.value = (currentTime.value / duration.value) * 100

  // Update current note highlight
  const idx = detectedNotes.value.findIndex(
    n => currentTime.value >= n.startTime && currentTime.value < n.endTime
  )
  currentNoteIndex.value = idx

  if (currentTime.value >= duration.value) {
    stopPlayback()
    currentTime.value = 0
    playbackProgress.value = 0
    currentNoteIndex.value = -1
    return
  }

  animFrameId = requestAnimationFrame(updatePlaybackPosition)
}

function resetPlayback() {
  stopPlayback()
  currentTime.value = 0
  playbackProgress.value = 0
  currentNoteIndex.value = -1
}

function editNote(index) {
  detectedNotes.value[index].editing = !detectedNotes.value[index].editing
}

function getConfColor(conf) {
  if (conf >= 0.9) return '#27AE60'
  if (conf >= 0.75) return '#F39C12'
  return '#E74C3C'
}

function formatTime(seconds) {
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

onUnmounted(() => {
  stopPlayback()
  if (recordingTimer) clearInterval(recordingTimer)
  if (isRecording.value) stopRecording()
  if (analyzer) analyzer.close()
})
</script>

<template>
  <div class="max-w-7xl mx-auto space-y-4">
    <!-- Mode Selection -->
    <el-card shadow="never" class="border-border-warm" v-if="!analysisDone">
      <div class="flex items-center gap-4 mb-4">
        <el-radio-group v-model="activeMode" size="default">
          <el-radio-button value="upload">
            <el-icon class="mr-1"><Upload /></el-icon>
            上传音频
          </el-radio-button>
          <el-radio-button value="record">
            <el-icon class="mr-1"><Microphone /></el-icon>
            实时录音
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- Upload Mode -->
      <div v-if="activeMode === 'upload'">
        <div v-if="!audioUrl" class="border-2 border-dashed border-border-warm rounded-xl p-12 text-center hover:border-primary/40 transition-colors">
          <el-upload
            :auto-upload="false"
            :show-file-list="false"
            accept="audio/*"
            :on-change="handleAudioUpload"
            drag
          >
            <div class="space-y-3">
              <el-icon :size="48" class="text-text-muted"><Headset /></el-icon>
              <p class="text-text-muted">将古琴音频文件拖拽至此处，或 <span class="text-primary">点击上传</span></p>
              <p class="text-xs text-text-muted/60">支持 WAV、MP3、FLAC、OGG 格式</p>
            </div>
          </el-upload>
        </div>

        <div v-else class="space-y-4">
          <div class="flex items-center gap-4 p-4 rounded-xl bg-bg-paper">
            <div class="w-12 h-12 rounded-xl bg-purple-50 flex items-center justify-center">
              <el-icon :size="24" class="text-purple-600"><Headset /></el-icon>
            </div>
            <div class="flex-1">
              <div class="font-medium text-sm">{{ audioFile?.name || '音频文件' }}</div>
              <div class="text-xs text-text-muted">{{ audioUrl === 'demo' ? '示例音频 · 约10秒' : '已加载' }}</div>
            </div>
            <el-button text size="small" @click="audioUrl = ''; audioFile = null">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="flex items-center gap-3 mt-4">
          <el-button text type="primary" size="small" @click="useDemoAudio">
            <el-icon class="mr-1"><VideoCamera /></el-icon>
            使用示例音频
          </el-button>
        </div>
      </div>

      <!-- Record Mode -->
      <div v-if="activeMode === 'record'" class="text-center py-8">
        <div
          class="w-24 h-24 mx-auto rounded-full flex items-center justify-center mb-4 transition-all cursor-pointer"
          :class="isRecording ? 'bg-red-100 pulse-gold' : 'bg-bg-paper hover:bg-accent-light/30'"
          @click="isRecording ? stopRecording() : startRecording()"
        >
          <el-icon :size="36" :class="isRecording ? 'text-red-500' : 'text-primary'">
            <component :is="isRecording ? 'VideoPause' : 'Microphone'" />
          </el-icon>
        </div>
        <p class="text-sm text-text-muted mb-2">
          {{ isRecording ? '录音中...' : '点击开始录音' }}
        </p>
        <p v-if="isRecording" class="text-lg font-mono text-red-500">
          {{ formatTime(recordingDuration) }}
        </p>
        <p v-if="audioUrl && !isRecording" class="text-sm text-green-600">
          <el-icon class="mr-1"><CircleCheck /></el-icon>
          录音完成
        </p>
      </div>

      <!-- Analyze Button -->
      <div v-if="audioUrl" class="flex justify-center mt-6">
        <el-button type="primary" size="large" :loading="isAnalyzing" @click="startAnalysis">
          <el-icon class="mr-1"><DataAnalysis /></el-icon>
          {{ isAnalyzing ? '分析中...' : '开始音频分析' }}
        </el-button>
      </div>

      <!-- Analysis pipeline info -->
      <div v-if="isAnalyzing" class="mt-6">
        <el-steps :active="1" align-center size="small">
          <el-step title="音高检测" description="Pitch Estimation" />
          <el-step title="起讫点检测" description="Onset/Offset" />
          <el-step title="节拍分析" description="Beat Tracking" />
          <el-step title="生成乐谱" description="Score Generation" />
        </el-steps>
      </div>
    </el-card>

    <!-- Analysis Results -->
    <template v-if="analysisDone">
      <!-- Stats Bar -->
      <el-card shadow="never" class="border-border-warm">
        <div class="flex items-center justify-between flex-wrap gap-4">
          <div class="flex items-center gap-6">
            <div class="text-center">
              <div class="text-xs text-text-muted">估计速度</div>
              <div class="text-lg font-bold text-primary">♩={{ analysisResult.estimatedTempo }}</div>
            </div>
            <el-divider direction="vertical" />
            <div class="text-center">
              <div class="text-xs text-text-muted">调式</div>
              <div class="text-lg font-bold text-primary">{{ analysisResult.estimatedKey }}</div>
            </div>
            <el-divider direction="vertical" />
            <div class="text-center">
              <div class="text-xs text-text-muted">音符数</div>
              <div class="text-lg font-bold text-primary">{{ analysisResult.totalNotes }}</div>
            </div>
            <el-divider direction="vertical" />
            <div class="text-center">
              <div class="text-xs text-text-muted">时长</div>
              <div class="text-lg font-bold text-primary">{{ analysisResult.totalDuration }}s</div>
            </div>
          </div>
          <div class="flex items-center gap-2">
            <el-button @click="analysisDone = false; audioUrl = ''; audioFile = null" text size="small">
              <el-icon class="mr-1"><Back /></el-icon>
              重新分析
            </el-button>
            <el-button type="primary" size="small">
              <el-icon class="mr-1"><Download /></el-icon>
              导出乐谱
            </el-button>
          </div>
        </div>
      </el-card>

      <!-- Playback + Waveform -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2 text-sm font-semibold">
              <el-icon class="text-primary"><VideoPlay /></el-icon>
              播放与定位
            </div>
            <span class="text-xs text-text-muted">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>
          </div>
        </template>

        <!-- Playback controls -->
        <div class="flex items-center gap-4 mb-4">
          <el-button circle @click="resetPlayback">
            <el-icon><RefreshLeft /></el-icon>
          </el-button>
          <el-button circle type="primary" @click="togglePlayback">
            <el-icon><component :is="isPlaying ? 'VideoPause' : 'VideoPlay'" /></el-icon>
          </el-button>
          <el-slider v-model="playbackProgress" :show-tooltip="false" class="flex-1" />
        </div>

        <!-- Waveform visualization (simplified) -->
        <div class="waveform-container p-4 relative overflow-x-auto">
          <svg :width="Math.max(800, detectedNotes.length * 60)" height="80" class="w-full">
            <!-- Background grid -->
            <g v-for="beat in detectedBeats" :key="beat.time">
              <line
                :x1="beat.time * 80" y1="0" :x2="beat.time * 80" y2="80"
                :stroke="beat.isMeasureStart ? '#D7CCC8' : '#EEEEEE'"
                :stroke-width="beat.isMeasureStart ? 1 : 0.5"
              />
            </g>

            <!-- Notes as bars -->
            <g v-for="(note, i) in detectedNotes" :key="note.id">
              <rect
                :x="note.startTime * 80 + 2"
                :y="10"
                :width="Math.max(note.duration * 80 - 4, 8)"
                height="40"
                :rx="4"
                :fill="currentNoteIndex === i ? '#8B4513' : getConfColor(note.confidence)"
                :opacity="currentNoteIndex === i ? 1 : 0.6"
                class="cursor-pointer transition-all"
                @click="currentNoteIndex = i"
              />
              <text
                :x="note.startTime * 80 + note.duration * 40"
                y="35"
                text-anchor="middle"
                font-size="12"
                fill="white"
                font-weight="bold"
              >{{ note.solfege }}</text>
              <text
                :x="note.startTime * 80 + note.duration * 40"
                y="68"
                text-anchor="middle"
                font-size="9"
                fill="#8D6E63"
              >{{ note.noteName }}</text>
            </g>

            <!-- Playback cursor -->
            <line
              :x1="currentTime * 80" y1="0" :x2="currentTime * 80" y2="80"
              stroke="#E74C3C" stroke-width="2"
            />
          </svg>
        </div>
      </el-card>

      <!-- Generated Score (Jianpu) -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2 text-sm font-semibold">
              <el-icon class="text-primary"><Document /></el-icon>
              生成的简谱草案
            </div>
            <el-tag type="warning" size="small">可编辑</el-tag>
          </div>
        </template>

        <div class="text-center text-sm text-text-muted mb-3">
          1=F &nbsp; 4/4 &nbsp; ♩={{ analysisResult?.estimatedTempo }}
        </div>

        <div class="flex flex-wrap gap-1 justify-center">
          <div
            v-for="(note, i) in detectedNotes"
            :key="note.id"
            @click="currentNoteIndex = i"
            class="relative px-3 py-4 rounded-lg text-center cursor-pointer transition-all min-w-[40px]"
            :class="[
              currentNoteIndex === i ? 'bg-primary/10 ring-1 ring-primary/30' : 'hover:bg-bg-paper',
              note.confidence < 0.8 ? 'border border-dashed border-orange-300' : ''
            ]"
          >
            <div class="text-xl font-bold" style="font-family: 'SimSun', serif">
              {{ note.solfege }}
            </div>
            <div v-if="note.duration >= 1" class="text-xs text-text-muted mt-0.5">
              {{ note.duration >= 2 ? '—' : '' }}
            </div>
            <div v-if="note.duration <= 0.25" class="absolute bottom-2 left-1/2 -translate-x-1/2 w-4 h-px bg-text-warm" />
            <div
              v-if="note.confidence < 0.8"
              class="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-orange-400 text-white text-xs flex items-center justify-center"
              title="置信度较低，建议核对"
            >!</div>
            <!-- Measure line -->
            <div v-if="(i + 1) % 4 === 0 && i < detectedNotes.length - 1"
              class="absolute right-0 top-3 bottom-3 w-px bg-text-warm/40" />
          </div>
        </div>

        <div class="mt-4 p-3 rounded-lg bg-amber-50 text-xs text-amber-800 flex items-start gap-2">
          <el-icon class="mt-0.5"><WarningFilled /></el-icon>
          <div>
            <b>提示：</b>带有 <span class="inline-block w-3 h-3 rounded-full bg-orange-400 text-white text-xs text-center" style="font-size: 8px; line-height: 12px">!</span>
            标记的音符置信度较低，可能需要人工核对。古琴音色泛音丰富、起音柔和，低置信度区域建议结合原音频反复聆听确认。
          </div>
        </div>
      </el-card>

      <!-- Practice Mode Teaser -->
      <el-card shadow="never" class="border-border-warm">
        <template #header>
          <div class="flex items-center gap-2 text-sm font-semibold">
            <el-icon class="text-primary"><Trophy /></el-icon>
            练习模式
          </div>
        </template>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div class="p-4 rounded-xl bg-bg-paper text-center">
            <div class="w-10 h-10 mx-auto rounded-full bg-blue-50 flex items-center justify-center mb-2">
              <el-icon class="text-blue-500"><Headset /></el-icon>
            </div>
            <h4 class="text-sm font-semibold mb-1">边听边打</h4>
            <p class="text-xs text-text-muted">播放音频同时显示乐谱位置，辅助打谱校对</p>
          </div>
          <div class="p-4 rounded-xl bg-bg-paper text-center">
            <div class="w-10 h-10 mx-auto rounded-full bg-green-50 flex items-center justify-center mb-2">
              <el-icon class="text-green-500"><Microphone /></el-icon>
            </div>
            <h4 class="text-sm font-semibold mb-1">跟弹模式</h4>
            <p class="text-xs text-text-muted">实时检测弹奏音高，与乐谱对比，显示正确率</p>
          </div>
          <div class="p-4 rounded-xl bg-bg-paper text-center">
            <div class="w-10 h-10 mx-auto rounded-full bg-purple-50 flex items-center justify-center mb-2">
              <el-icon class="text-purple-500"><Refresh /></el-icon>
            </div>
            <h4 class="text-sm font-semibold mb-1">逐句练习</h4>
            <p class="text-xs text-text-muted">按乐句分段练习，可循环播放、调速、提示节拍错误</p>
          </div>
        </div>
      </el-card>
    </template>
  </div>
</template>
