<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchAllPieces } from '@/api/piece.js'
import request from '@/api/request'

const router = useRouter()

const CATEGORIES = [
  { key: 'all', label: '全部', icon: 'Grid' },
  { key: '山水', label: '山水', icon: 'Sunrise' },
  { key: '花木', label: '花木', icon: 'Cherry' },
  { key: '送别', label: '送别', icon: 'Guide' },
  { key: '自然', label: '自然', icon: 'Cloudy' },
  { key: '人物', label: '人物', icon: 'User' },
  { key: '边塞', label: '边塞', icon: 'Flag' },
  { key: '叙事', label: '叙事', icon: 'Notebook' },
  { key: '修身', label: '修身', icon: 'Reading' },
]

const DIFFICULTY_OPTIONS = [
  { value: 1, label: '入门' },
  { value: 2, label: '初级' },
  { value: 3, label: '中级' },
  { value: 4, label: '中高级' },
  { value: 5, label: '高级' },
]

const searchQuery = ref('')
const activeCategory = ref('all')
const sortBy = ref('title')
const viewMode = ref('grid')
const selectedPiece = ref(null)
const detailVisible = ref(false)
const PIECES = ref([])
const loading = ref(false)

// localStorage-backed favorites
const favorites = ref(new Set())

function loadFavoritesFromStorage() {
  try {
    const stored = localStorage.getItem('guqin_favorites')
    if (stored) {
      const arr = JSON.parse(stored)
      if (Array.isArray(arr)) {
        favorites.value = new Set(arr)
      }
    }
  } catch (e) {
    console.error('加载收藏数据失败:', e)
  }
}

function saveFavoritesToStorage() {
  try {
    const arr = Array.from(favorites.value)
    localStorage.setItem('guqin_favorites', JSON.stringify(arr))
  } catch (e) {
    console.error('保存收藏数据失败:', e)
  }
}

// Upload dialog state
const uploadDialogVisible = ref(false)
const uploadSubmitting = ref(false)
const uploadFormRef = ref(null)
const uploadForm = reactive({
  title: '',
  author: '',
  dynasty: '',
  category: '',
  difficulty: 3,
  tags: '',
  description: '',
  audioFile: null,
})

const uploadRules = {
  title: [{ required: true, message: '请输入曲目名称', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
}

onMounted(async () => {
  // 从 localStorage 加载收藏
  loadFavoritesFromStorage()

  loading.value = true
  try {
    const res = await fetchAllPieces()
    if (res.code === 200 && res.data) {
      PIECES.value = res.data.map(p => ({
        ...p,
        id: p.pieceId,
        tags: p.tags ? p.tags.split(',') : [],
        versions: p.versions || [],
      }))
    }
  } catch (e) {
    console.error('加载曲目失败:', e)
  } finally {
    loading.value = false
  }
})

const filteredPieces = computed(() => {
  let list = [...PIECES.value]

  // Filter by category
  if (activeCategory.value !== 'all') {
    list = list.filter(p => p.category === activeCategory.value)
  }

  // Filter by search
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    list = list.filter(p =>
      (p.title || '').includes(q) ||
      (p.author || '').includes(q) ||
      (p.dynasty || '').includes(q) ||
      (p.tags || []).some(t => t.includes(q)) ||
      (p.description || '').includes(q)
    )
  }

  // Sort
  if (sortBy.value === 'title') {
    list.sort((a, b) => a.title.localeCompare(b.title, 'zh'))
  } else if (sortBy.value === 'difficulty') {
    list.sort((a, b) => a.difficulty - b.difficulty)
  } else if (sortBy.value === 'dynasty') {
    const order = ['先秦', '汉', '魏晋', '唐', '宋', '明', '清', '近代']
    list.sort((a, b) => order.indexOf(a.dynasty) - order.indexOf(b.dynasty))
  }

  return list
})

function toggleFavorite(id) {
  if (favorites.value.has(id)) {
    favorites.value.delete(id)
  } else {
    favorites.value.add(id)
  }
  favorites.value = new Set(favorites.value)
  saveFavoritesToStorage()
}

function openDetail(piece) {
  selectedPiece.value = piece
  detailVisible.value = true
}

function openInEditor(piece) {
  // 将曲目信息存入 sessionStorage 供编辑器加载
  const editorData = {
    pieceId: piece.id,
    title: piece.title,
    tuning: piece.tuning,
    dynasty: piece.dynasty,
    author: piece.author,
  }
  sessionStorage.setItem('editorPieceData', JSON.stringify(editorData))
  detailVisible.value = false
  router.push('/editor?from=library')
}

function playDemo(piece) {
  if (piece.audioUrl) {
    // 如果有音频URL，播放音频
    const audio = new Audio(piece.audioUrl)
    audio.play().catch(() => {
      ElMessage.warning('音频播放失败，请检查浏览器是否允许自动播放')
    })
    ElMessage.success('正在播放：' + piece.title)
  } else {
    ElMessage.info('该曲目暂无示范音频，敬请期待')
  }
}

function getDifficultyStars(level) {
  return '★'.repeat(level) + '☆'.repeat(5 - level)
}

function getDifficultyLabel(level) {
  const labels = ['', '入门', '初级', '中级', '中高级', '高级']
  return labels[level] || ''
}

function getDifficultyColor(level) {
  if (level <= 1) return '#27AE60'
  if (level <= 2) return '#2ECC71'
  if (level <= 3) return '#F39C12'
  if (level <= 4) return '#E67E22'
  return '#E74C3C'
}

function showUploadDialog() {
  // 重置表单
  uploadForm.title = ''
  uploadForm.author = ''
  uploadForm.dynasty = ''
  uploadForm.category = ''
  uploadForm.difficulty = 3
  uploadForm.tags = ''
  uploadForm.description = ''
  uploadForm.audioFile = null
  uploadDialogVisible.value = true
}

function handleAudioChange(file) {
  uploadForm.audioFile = file.raw
}

function handleAudioRemove() {
  uploadForm.audioFile = null
}

async function submitUpload() {
  // 校验表单
  if (uploadFormRef.value) {
    try {
      await uploadFormRef.value.validate()
    } catch (e) {
      return
    }
  }

  uploadSubmitting.value = true
  try {
    const payload = {
      title: uploadForm.title,
      author: uploadForm.author,
      dynasty: uploadForm.dynasty,
      category: uploadForm.category,
      difficulty: uploadForm.difficulty,
      tags: uploadForm.tags,
      description: uploadForm.description,
    }

    const res = await request('/piece', {
      method: 'POST',
      data: payload,
    })

    if (res.code === 200) {
      ElMessage.success('作品上传成功！')
      uploadDialogVisible.value = false

      // 添加到本地列表
      if (res.data) {
        PIECES.value.push({
          ...res.data,
          id: res.data.pieceId,
          tags: res.data.tags ? res.data.tags.split(',') : uploadForm.tags.split(',').map(t => t.trim()).filter(Boolean),
          versions: res.data.versions || [],
        })
      }
    } else {
      ElMessage.error(res.message || '上传失败，请稍后重试')
    }
  } catch (e) {
    console.error('上传作品失败:', e)
    ElMessage.error('上传失败，请检查网络连接后重试')
  } finally {
    uploadSubmitting.value = false
  }
}
</script>

<template>
  <div class="max-w-7xl mx-auto space-y-4">
    <!-- Search & Filter Bar -->
    <el-card shadow="never" class="border-border-warm">
      <div class="flex items-center justify-between flex-wrap gap-3">
        <div class="flex items-center gap-3 flex-1">
          <el-input
            v-model="searchQuery"
            placeholder="搜索曲目、作者、朝代..."
            clearable
            size="default"
            style="max-width: 300px"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>

          <el-select v-model="sortBy" size="default" style="width: 130px">
            <el-option label="按名称排序" value="title" />
            <el-option label="按难度排序" value="difficulty" />
            <el-option label="按朝代排序" value="dynasty" />
          </el-select>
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

          <el-button type="primary" size="default" @click="showUploadDialog">
            <el-icon class="mr-1"><Upload /></el-icon>
            上传作品
          </el-button>
        </div>
      </div>
    </el-card>

    <div class="flex gap-4">
      <!-- Category Sidebar -->
      <div class="w-[160px] flex-shrink-0 hidden md:block">
        <div class="space-y-1">
          <button
            v-for="cat in CATEGORIES"
            :key="cat.key"
            @click="activeCategory = cat.key"
            class="w-full flex items-center gap-2 px-3 py-2 rounded-lg text-sm transition-all"
            :class="activeCategory === cat.key
              ? 'bg-primary/10 text-primary font-medium'
              : 'text-text-muted hover:bg-bg-paper hover:text-text-warm'"
          >
            <el-icon :size="16"><component :is="cat.icon" /></el-icon>
            <span>{{ cat.label }}</span>
          </button>
        </div>

        <!-- Stats -->
        <div class="mt-6 p-3 rounded-xl bg-bg-paper text-center">
          <div class="text-2xl font-bold text-primary">{{ PIECES.length || 0 }}</div>
          <div class="text-xs text-text-muted">曲目总数</div>
        </div>
      </div>

      <!-- Main Content -->
      <div class="flex-1">
        <!-- Mobile Category Pills -->
        <div class="flex gap-2 overflow-x-auto pb-3 md:hidden">
          <el-tag
            v-for="cat in CATEGORIES"
            :key="cat.key"
            :type="activeCategory === cat.key ? '' : 'info'"
            :effect="activeCategory === cat.key ? 'dark' : 'plain'"
            class="cursor-pointer flex-shrink-0"
            @click="activeCategory = cat.key"
          >{{ cat.label }}</el-tag>
        </div>

        <div class="text-sm text-text-muted mb-3">
          共 <b class="text-text-warm">{{ filteredPieces.length }}</b> 首曲目
        </div>

        <!-- Grid View -->
        <div v-if="viewMode === 'grid'" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          <div
            v-for="piece in filteredPieces"
            :key="piece.id"
            @click="openDetail(piece)"
            class="group bg-white rounded-xl border border-border-warm overflow-hidden cursor-pointer transition-all duration-300 hover:shadow-lg hover:-translate-y-1"
          >
            <!-- Cover -->
            <div class="h-28 relative flex items-center justify-center" :style="{ backgroundColor: piece.coverColor + '40' }">
              <div class="text-4xl font-bold opacity-30" style="font-family: 'KaiTi', serif">{{ piece.title.slice(0, 2) }}</div>
              <div class="absolute top-2 right-2 flex gap-1">
                <el-tag size="small" effect="dark" :color="getDifficultyColor(piece.difficulty)" style="border: none">
                  {{ getDifficultyLabel(piece.difficulty) }}
                </el-tag>
              </div>
              <button
                class="absolute top-2 left-2 w-7 h-7 rounded-full bg-white/80 flex items-center justify-center transition-colors"
                :class="favorites.has(piece.id) ? 'text-red-500' : 'text-text-muted'"
                @click.stop="toggleFavorite(piece.id)"
              >
                <el-icon :size="14">
                  <component :is="favorites.has(piece.id) ? 'StarFilled' : 'Star'" />
                </el-icon>
              </button>
            </div>

            <!-- Info -->
            <div class="p-4">
              <h3 class="text-base font-bold mb-1" style="font-family: 'KaiTi', serif">{{ piece.title }}</h3>
              <div class="flex items-center gap-2 text-xs text-text-muted mb-2">
                <span>{{ piece.dynasty }}</span>
                <span>·</span>
                <span>{{ piece.author }}</span>
              </div>
              <div class="flex items-center justify-between">
                <div class="flex gap-1 flex-wrap">
                  <el-tag v-for="tag in piece.tags.slice(0, 2)" :key="tag" size="small" type="info" effect="plain">{{ tag }}</el-tag>
                </div>
                <span class="text-xs text-text-muted">{{ piece.duration }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- List View -->
        <div v-else class="space-y-2">
          <div
            v-for="piece in filteredPieces"
            :key="piece.id"
            @click="openDetail(piece)"
            class="flex items-center gap-4 p-4 bg-white rounded-xl border border-border-warm cursor-pointer hover:shadow-sm transition-all"
          >
            <div class="w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0"
              :style="{ backgroundColor: piece.coverColor + '40' }">
              <span class="text-lg font-bold" style="font-family: 'KaiTi', serif; opacity: 0.5">{{ piece.title[0] }}</span>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-2">
                <h3 class="font-semibold text-sm truncate" style="font-family: 'KaiTi', serif">{{ piece.title }}</h3>
                <el-tag size="small" :color="getDifficultyColor(piece.difficulty)" effect="dark" style="border: none; font-size: 10px">
                  {{ getDifficultyLabel(piece.difficulty) }}
                </el-tag>
              </div>
              <div class="text-xs text-text-muted">{{ piece.dynasty }} · {{ piece.author }} · {{ piece.tuning }}</div>
            </div>
            <div class="flex items-center gap-3 flex-shrink-0">
              <div class="text-xs text-text-muted text-right">
                <div>{{ piece.duration }}</div>
                <div>{{ piece.versions.length }} 个版本</div>
              </div>
              <button
                :class="favorites.has(piece.id) ? 'text-red-500' : 'text-text-muted'"
                @click.stop="toggleFavorite(piece.id)"
              >
                <el-icon><component :is="favorites.has(piece.id) ? 'StarFilled' : 'Star'" /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Piece Detail Drawer -->
    <el-drawer v-model="detailVisible" :title="selectedPiece?.title" size="500px" direction="rtl">
      <template v-if="selectedPiece">
        <!-- Cover -->
        <div class="h-32 -mx-5 -mt-2 mb-4 flex items-center justify-center relative" :style="{ backgroundColor: selectedPiece.coverColor + '30' }">
          <div class="text-6xl font-bold opacity-20" style="font-family: 'KaiTi', serif">{{ selectedPiece.title }}</div>
          <div class="absolute bottom-3 right-4">
            <el-tag effect="dark" :color="getDifficultyColor(selectedPiece.difficulty)" style="border: none">
              {{ getDifficultyStars(selectedPiece.difficulty) }} {{ getDifficultyLabel(selectedPiece.difficulty) }}
            </el-tag>
          </div>
        </div>

        <!-- Basic info -->
        <el-descriptions :column="2" border size="small" class="mb-4">
          <el-descriptions-item label="朝代">{{ selectedPiece.dynasty }}</el-descriptions-item>
          <el-descriptions-item label="作者">{{ selectedPiece.author }}</el-descriptions-item>
          <el-descriptions-item label="定弦">{{ selectedPiece.tuning }}</el-descriptions-item>
          <el-descriptions-item label="时长">{{ selectedPiece.duration }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ selectedPiece.category }}</el-descriptions-item>
          <el-descriptions-item label="标签">
            <el-tag v-for="tag in selectedPiece.tags" :key="tag" size="small" class="mr-1">{{ tag }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- Description -->
        <div class="mb-4">
          <h4 class="text-sm font-semibold mb-2">曲目简介</h4>
          <p class="text-sm text-text-muted leading-relaxed">{{ selectedPiece.description }}</p>
        </div>

        <!-- Versions -->
        <div class="mb-4">
          <h4 class="text-sm font-semibold mb-2">版本与琴派</h4>
          <div class="space-y-2">
            <div
              v-for="ver in selectedPiece.versions"
              :key="ver.versionName || ver.name"
              class="flex items-center justify-between p-3 rounded-lg bg-bg-paper"
            >
              <div>
                <div class="text-sm font-medium">{{ ver.versionName || ver.name }}</div>
                <div class="text-xs text-text-muted">
                  {{ (ver.school && ver.school !== '—') ? ver.school : '' }}
                  {{ (ver.publishYear || ver.year) && (ver.publishYear || ver.year) !== '—' ? ' · ' + (ver.publishYear || ver.year) + '年' : '' }}
                </div>
              </div>
              <el-button text size="small" type="primary">
                <el-icon class="mr-1"><View /></el-icon>
                查看
              </el-button>
            </div>
          </div>
        </div>

        <!-- Action buttons -->
        <div class="flex gap-2 mt-6">
          <el-button type="primary" class="flex-1" @click="openInEditor(selectedPiece)">
            <el-icon class="mr-1"><EditPen /></el-icon>
            打开编辑器
          </el-button>
          <el-button class="flex-1" @click="playDemo(selectedPiece)">
            <el-icon class="mr-1"><Headset /></el-icon>
            播放示范
          </el-button>
          <el-button :type="favorites.has(selectedPiece.id) ? 'danger' : 'default'" @click="toggleFavorite(selectedPiece.id)">
            <el-icon><component :is="favorites.has(selectedPiece.id) ? 'StarFilled' : 'Star'" /></el-icon>
          </el-button>
        </div>
      </template>
    </el-drawer>

    <!-- Upload Dialog -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传作品"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="uploadFormRef"
        :model="uploadForm"
        :rules="uploadRules"
        label-width="80px"
        label-position="right"
      >
        <el-form-item label="曲目名称" prop="title">
          <el-input v-model="uploadForm.title" placeholder="请输入曲目名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="作者" prop="author">
          <el-input v-model="uploadForm.author" placeholder="请输入作者名称" maxlength="30" />
        </el-form-item>

        <div class="flex gap-4">
          <el-form-item label="朝代" class="flex-1">
            <el-select v-model="uploadForm.dynasty" placeholder="选择朝代" style="width: 100%">
              <el-option label="先秦" value="先秦" />
              <el-option label="汉" value="汉" />
              <el-option label="魏晋" value="魏晋" />
              <el-option label="唐" value="唐" />
              <el-option label="宋" value="宋" />
              <el-option label="明" value="明" />
              <el-option label="清" value="清" />
              <el-option label="近代" value="近代" />
              <el-option label="当代" value="当代" />
            </el-select>
          </el-form-item>

          <el-form-item label="分类" prop="category" class="flex-1">
            <el-select v-model="uploadForm.category" placeholder="选择分类" style="width: 100%">
              <el-option
                v-for="cat in CATEGORIES.filter(c => c.key !== 'all')"
                :key="cat.key"
                :label="cat.label"
                :value="cat.key"
              />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="难度" prop="difficulty">
          <el-select v-model="uploadForm.difficulty" placeholder="选择难度" style="width: 200px">
            <el-option
              v-for="opt in DIFFICULTY_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="标签">
          <el-input v-model="uploadForm.tags" placeholder="多个标签用逗号分隔，如：古曲,名曲,经典" />
        </el-form-item>

        <el-form-item label="曲目简介">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入曲目简介..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="音频文件">
          <el-upload
            action="#"
            :auto-upload="false"
            :limit="1"
            accept="audio/*"
            :on-change="handleAudioChange"
            :on-remove="handleAudioRemove"
          >
            <el-button size="small">
              <el-icon class="mr-1"><Upload /></el-icon>
              选择音频文件
            </el-button>
            <template #tip>
              <div class="text-xs text-text-muted mt-1">支持 mp3、wav、flac 格式，大小不超过 50MB</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="uploadDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="uploadSubmitting" @click="submitUpload">
            {{ uploadSubmitting ? '上传中...' : '提交上传' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
