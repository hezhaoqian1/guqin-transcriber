<template>
  <div class="app-container recognition-page">
    <el-card v-if="!recognitionDone" shadow="never" class="upload-card">
      <template #header>
        <div class="card-header">
          <span>音谱 AI 识别</span>
          <span class="upload-tip">上传《神奇秘谱3.pdf》即可测试当前识别链路</span>
        </div>
      </template>

      <el-upload
        drag
        :auto-upload="false"
        :show-file-list="false"
        accept=".pdf,image/png,image/jpeg,image/jpg,image/bmp"
        :on-change="handleFileChange"
      >
        <div class="upload-inner">
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="upload-title">拖拽 PDF 或减字谱图片到这里，或点击上传</div>
          <div class="upload-tip">当前支持 PDF、PNG、JPG、JPEG、BMP</div>
        </div>
      </el-upload>

      <div v-if="selectedFile" class="selected-file">
        <div class="file-meta">
          <el-icon class="file-icon">
            <Document v-if="isPdf" />
            <Picture v-else />
          </el-icon>
          <div>
            <div class="file-name">{{ selectedFile.name }}</div>
            <div class="file-tip">{{ formatFileSize(selectedFile.size) }} · {{ isPdf ? 'PDF 文献' : '图片谱例' }}</div>
          </div>
        </div>

        <div v-if="imagePreview && !isPdf" class="image-preview">
          <img :src="imagePreview" alt="preview" />
        </div>

        <div class="action-row">
          <el-button type="primary" :loading="isProcessing" @click="startRecognition">
            {{ isProcessing ? '识别中...' : '开始识别' }}
          </el-button>
          <el-button @click="resetUpload">重新选择</el-button>
        </div>
      </div>
    </el-card>

    <div v-else class="result-layout">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-button text @click="resetAll">
            <el-icon><Back /></el-icon>
            重新上传
          </el-button>
          <span class="toolbar-text">共识别 {{ recognizedChars.length }} 个谱字</span>
        </div>
        <div class="toolbar-right">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="grid" value="grid">网格</el-radio-button>
            <el-radio-button label="list" value="list">列表</el-radio-button>
          </el-radio-group>
          <el-button type="primary" @click="exportResult">导出结果</el-button>
        </div>
      </div>

      <el-row :gutter="16">
        <el-col :lg="8" :xs="24">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <span>识别概览</span>
            </template>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="文件">{{ recognitionResult.fileName }}</el-descriptions-item>
              <el-descriptions-item label="类型">{{ recognitionResult.fileType }}</el-descriptions-item>
              <el-descriptions-item label="模式">{{ recognitionResult.detectionMode }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="recognitionResult.matched ? 'success' : 'warning'">
                  {{ recognitionResult.matched ? '已命中模板' : '未命中模板' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <div class="summary-block">
              <div class="summary-title">识别说明</div>
              <div class="summary-text">{{ recognitionResult.summary }}</div>
              <div class="summary-text muted">{{ recognitionResult.sourceHint }}</div>
            </div>

            <div v-if="recognitionResult.warnings?.length" class="warning-list">
              <el-alert
                v-for="warning in recognitionResult.warnings"
                :key="warning"
                :title="warning"
                type="warning"
                :closable="false"
                show-icon
                class="warning-item"
              />
            </div>

            <div v-if="recognitionResult.pieceCandidates?.length" class="candidate-section">
              <div class="summary-title">候选曲目</div>
              <div
                v-for="item in recognitionResult.pieceCandidates"
                :key="`${item.pieceId}-${item.versionName}`"
                class="candidate-item"
              >
                <div class="candidate-title">{{ item.title }}</div>
                <div class="candidate-meta">{{ item.versionName }} · {{ item.tuning }}</div>
                <div class="candidate-reason">{{ item.reason }}</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :lg="8" :xs="24">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <span>识别结果</span>
            </template>

            <div v-if="viewMode === 'grid'" class="char-grid">
              <div
                v-for="(item, index) in recognizedChars"
                :key="item.id"
                class="char-card"
                :class="{ selected: selectedCharIndex === index, uncertain: item.confidence < 0.7 }"
                @click="selectChar(index)"
              >
                <div class="char-text">{{ item.char }}</div>
                <div class="char-note">{{ item.pitch?.solfege }}</div>
                <div class="confidence-track">
                  <div
                    class="confidence-bar"
                    :style="{ width: `${(item.confidence || 0) * 100}%`, backgroundColor: getConfidenceColor(item.confidence) }"
                  />
                </div>
              </div>
            </div>

            <div v-else class="char-list">
              <div
                v-for="(item, index) in recognizedChars"
                :key="item.id"
                class="char-row"
                :class="{ selected: selectedCharIndex === index }"
                @click="selectChar(index)"
              >
                <div class="char-row-text">{{ item.char }}</div>
                <div class="char-row-meta">
                  <div>{{ item.components?.rightHand }} · {{ getTypeLabel(item.components?.type) }}</div>
                  <div class="muted">
                    弦 {{ item.components?.string }}
                    <span v-if="item.components?.hui"> · 徽 {{ item.components?.hui }}</span>
                  </div>
                </div>
                <div class="char-row-confidence" :style="{ color: getConfidenceColor(item.confidence) }">
                  {{ ((item.confidence || 0) * 100).toFixed(0) }}%
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :lg="8" :xs="24">
          <el-card shadow="never" class="panel-card">
            <template #header>
              <span>谱字详情</span>
            </template>

            <div v-if="selectedChar" class="detail-panel">
              <div class="detail-char">{{ selectedChar.char }}</div>
              <el-tag :type="selectedChar.confidence >= 0.9 ? 'success' : selectedChar.confidence >= 0.7 ? 'warning' : 'danger'">
                置信度 {{ ((selectedChar.confidence || 0) * 100).toFixed(1) }}%
              </el-tag>

              <el-descriptions :column="1" border size="small" class="detail-desc">
                <el-descriptions-item label="右手">{{ selectedChar.components?.rightHand || '-' }}</el-descriptions-item>
                <el-descriptions-item label="左手">{{ selectedChar.components?.leftHand || '-' }}</el-descriptions-item>
                <el-descriptions-item label="弦位">{{ selectedChar.components?.string || '-' }}</el-descriptions-item>
                <el-descriptions-item label="徽位">{{ selectedChar.components?.hui || '-' }}</el-descriptions-item>
                <el-descriptions-item label="类型">{{ getTypeLabel(selectedChar.components?.type) }}</el-descriptions-item>
                <el-descriptions-item label="唱名">{{ selectedChar.pitch?.solfege || '-' }}</el-descriptions-item>
                <el-descriptions-item label="音名">{{ selectedChar.pitch?.noteName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="MIDI">{{ selectedChar.pitch?.midi ?? '-' }}</el-descriptions-item>
              </el-descriptions>
            </div>

            <el-empty v-else description="点击左侧谱字查看详情" />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup name="Recognition">
import { computed, onBeforeUnmount, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { analyzeRecognition } from '@/api/guqin/recognition'

const selectedFile = ref(null)
const imagePreview = ref('')
const isProcessing = ref(false)
const recognitionDone = ref(false)
const recognitionResult = ref({})
const recognizedChars = ref([])
const selectedCharIndex = ref(-1)
const viewMode = ref('grid')

const isPdf = computed(() => {
  const name = selectedFile.value?.name || ''
  return name.toLowerCase().endsWith('.pdf')
})

const selectedChar = computed(() => {
  if (selectedCharIndex.value < 0 || selectedCharIndex.value >= recognizedChars.value.length) {
    return null
  }
  return recognizedChars.value[selectedCharIndex.value]
})

function handleFileChange(file) {
  clearPreview()
  selectedFile.value = file.raw
  if (!selectedFile.value) {
    return false
  }
  if (!selectedFile.value.name.toLowerCase().endsWith('.pdf')) {
    imagePreview.value = URL.createObjectURL(selectedFile.value)
  }
  return false
}

async function startRecognition() {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择要识别的文件')
    return
  }
  isProcessing.value = true
  try {
    const response = await analyzeRecognition(selectedFile.value)
    recognitionResult.value = response.data || {}
    recognizedChars.value = recognitionResult.value.recognizedChars || []
    selectedCharIndex.value = recognizedChars.value.length ? 0 : -1
    recognitionDone.value = true
  } catch (error) {
    console.error(error)
  } finally {
    isProcessing.value = false
  }
}

function selectChar(index) {
  selectedCharIndex.value = index
}

function resetUpload() {
  selectedFile.value = null
  clearPreview()
}

function resetAll() {
  recognitionDone.value = false
  recognitionResult.value = {}
  recognizedChars.value = []
  selectedCharIndex.value = -1
  resetUpload()
}

function exportResult() {
  const data = {
    exportTime: new Date().toISOString(),
    recognition: recognitionResult.value,
    results: recognizedChars.value
  }
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `guqin-recognition-${Date.now()}.json`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

function clearPreview() {
  if (imagePreview.value) {
    URL.revokeObjectURL(imagePreview.value)
    imagePreview.value = ''
  }
}

function formatFileSize(size = 0) {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(2)} MB`
}

function getConfidenceColor(confidence = 0) {
  if (confidence >= 0.9) return '#67c23a'
  if (confidence >= 0.7) return '#e6a23c'
  return '#f56c6c'
}

function getTypeLabel(type) {
  if (type === 'open') return '散音'
  if (type === 'harmonic') return '泛音'
  if (type === 'pressed') return '按音'
  return '-'
}

onBeforeUnmount(() => {
  clearPreview()
})
</script>

<style scoped>
.recognition-page {
  min-height: calc(100vh - 120px);
}

.upload-card,
.panel-card {
  border-radius: 12px;
}

.card-header,
.toolbar,
.toolbar-left,
.toolbar-right,
.file-meta,
.action-row {
  display: flex;
  align-items: center;
}

.card-header,
.toolbar {
  justify-content: space-between;
}

.upload-inner {
  padding: 36px 0;
  text-align: center;
}

.upload-icon {
  font-size: 44px;
  color: #409eff;
}

.upload-title {
  margin-top: 12px;
  font-size: 16px;
  font-weight: 600;
}

.upload-tip,
.muted,
.file-tip,
.candidate-meta,
.candidate-reason,
.summary-text {
  color: #909399;
}

.selected-file {
  margin-top: 20px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  background: #fafafa;
}

.file-meta {
  gap: 12px;
}

.file-icon {
  font-size: 28px;
  color: #409eff;
}

.file-name,
.summary-title,
.candidate-title {
  font-weight: 600;
}

.image-preview {
  margin-top: 16px;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  border: 1px solid #ebeef5;
}

.image-preview img {
  display: block;
  width: 100%;
  max-height: 360px;
  object-fit: contain;
}

.action-row {
  gap: 12px;
  margin-top: 16px;
}

.result-layout {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar-text {
  margin-left: 12px;
  color: #606266;
}

.toolbar-right {
  gap: 12px;
}

.summary-block,
.candidate-section {
  margin-top: 16px;
}

.summary-text + .summary-text {
  margin-top: 8px;
}

.warning-list {
  margin-top: 16px;
}

.warning-item + .warning-item {
  margin-top: 10px;
}

.candidate-item + .candidate-item {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #ebeef5;
}

.char-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.char-card,
.char-row {
  border: 1px solid #ebeef5;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.char-card {
  padding: 12px;
  text-align: center;
}

.char-card.selected,
.char-row.selected {
  border-color: #409eff;
  background: #ecf5ff;
}

.char-card.uncertain {
  border-style: dashed;
}

.char-text,
.detail-char,
.char-row-text {
  font-family: 'KaiTi', serif;
}

.char-text {
  font-size: 24px;
}

.char-note {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.confidence-track {
  height: 4px;
  margin-top: 8px;
  border-radius: 999px;
  background: #ebeef5;
  overflow: hidden;
}

.confidence-bar {
  height: 100%;
}

.char-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.char-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
}

.char-row-text {
  width: 44px;
  text-align: center;
  font-size: 20px;
}

.char-row-meta {
  flex: 1;
  font-size: 12px;
}

.char-row-confidence {
  font-family: monospace;
  font-size: 13px;
}

.detail-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-char {
  font-size: 48px;
  text-align: center;
}

.detail-desc {
  margin-top: 4px;
}

@media (max-width: 1200px) {
  .char-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .toolbar-right {
    width: 100%;
    justify-content: space-between;
  }

  .char-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
