/**
 * 音频分析工具 - 基于 Web Audio API 的音高检测
 * 使用自相关算法 (ACF) 进行基频估计，适配古琴音域 (C2~C6, 65Hz~1047Hz)
 */

const NOTE_NAMES = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B']

// 正调唱名映射 (F=1)
const SOLFEGE_MAP = { 0: '5', 1: '#5', 2: '6', 3: 'b7', 4: '7', 5: '1', 6: '#1', 7: '2', 8: 'b3', 9: '3', 10: '4', 11: '#4' }

export function freqToMidi(freq) {
  return Math.round(12 * Math.log2(freq / 440) + 69)
}

export function midiToNoteName(midi) {
  const octave = Math.floor(midi / 12) - 1
  const noteIndex = midi % 12
  return NOTE_NAMES[noteIndex] + octave
}

export function midiToSolfege(midi) {
  return SOLFEGE_MAP[midi % 12] || '?'
}

/**
 * 自相关函数音高检测 (Autocorrelation)
 * @param {Float32Array} buffer - 音频帧数据
 * @param {number} sampleRate - 采样率
 * @returns {number} 检测到的频率 (Hz)，未检测到返回 -1
 */
function detectPitchACF(buffer, sampleRate) {
  const SIZE = buffer.length
  // 古琴音域: C2(65Hz) ~ C6(1047Hz)
  const minPeriod = Math.floor(sampleRate / 1047) // 最高频率对应的最小周期
  const maxPeriod = Math.floor(sampleRate / 65)    // 最低频率对应的最大周期

  // 检查信号能量，过低则视为静音
  let energy = 0
  for (let i = 0; i < SIZE; i++) {
    energy += buffer[i] * buffer[i]
  }
  const rms = Math.sqrt(energy / SIZE)
  if (rms < 0.01) return -1 // 静音阈值

  // 归一化自相关
  let bestCorrelation = 0
  let bestPeriod = -1

  for (let period = minPeriod; period <= Math.min(maxPeriod, SIZE / 2); period++) {
    let correlation = 0
    let norm1 = 0
    let norm2 = 0

    for (let i = 0; i < SIZE - period; i++) {
      correlation += buffer[i] * buffer[i + period]
      norm1 += buffer[i] * buffer[i]
      norm2 += buffer[i + period] * buffer[i + period]
    }

    const normFactor = Math.sqrt(norm1 * norm2)
    if (normFactor > 0) {
      correlation /= normFactor
    }

    if (correlation > bestCorrelation) {
      bestCorrelation = correlation
      bestPeriod = period
    }
  }

  // 置信度阈值
  if (bestCorrelation < 0.5 || bestPeriod <= 0) return -1

  return sampleRate / bestPeriod
}

/**
 * 将逐帧检测结果合并为离散音符
 */
function segmentNotes(frames) {
  if (frames.length === 0) return []

  const notes = []
  let currentMidi = frames[0].midi
  let startTime = frames[0].time
  let endTime = frames[0].time
  let freqSum = frames[0].frequency
  let count = 1

  for (let i = 1; i < frames.length; i++) {
    const frame = frames[i]
    if (frame.midi === currentMidi) {
      endTime = frame.time
      freqSum += frame.frequency
      count++
    } else {
      // 结束当前音符
      const duration = endTime - startTime + 0.046 // 加上一帧长度
      if (duration >= 0.08) { // 最短音符80ms
        notes.push({
          midi: currentMidi,
          frequency: freqSum / count,
          startTime,
          endTime: endTime + 0.046,
          duration,
          confidence: Math.min(0.95, 0.7 + duration * 0.1),
        })
      }
      currentMidi = frame.midi
      startTime = frame.time
      endTime = frame.time
      freqSum = frame.frequency
      count = 1
    }
  }

  // 最后一个音符
  const duration = endTime - startTime + 0.046
  if (duration >= 0.08) {
    notes.push({
      midi: currentMidi,
      frequency: freqSum / count,
      startTime,
      endTime: endTime + 0.046,
      duration,
      confidence: Math.min(0.95, 0.7 + duration * 0.1),
    })
  }

  return notes
}

/**
 * 估算速度 (BPM)
 */
export function estimateTempo(notes) {
  if (notes.length < 3) return 60
  const intervals = []
  for (let i = 1; i < notes.length; i++) {
    intervals.push(notes[i].startTime - notes[i - 1].startTime)
  }
  const median = intervals.sort((a, b) => a - b)[Math.floor(intervals.length / 2)]
  if (median <= 0) return 60
  return Math.round(60 / median)
}

/**
 * 估算调式
 */
export function estimateKey(notes) {
  if (notes.length === 0) return '未知'
  const pitchClasses = new Array(12).fill(0)
  notes.forEach(n => { pitchClasses[n.midi % 12]++ })
  const maxIndex = pitchClasses.indexOf(Math.max(...pitchClasses))
  const keyNames = ['C', 'C#', 'D', 'Eb', 'E', 'F', 'F#', 'G', 'Ab', 'A', 'Bb', 'B']
  return keyNames[maxIndex] + '宫'
}

/**
 * 音频分析器
 */
export class AudioAnalyzer {
  constructor() {
    this.audioContext = null
    this.audioBuffer = null
  }

  /**
   * 从 File/Blob 加载并解码音频
   */
  async loadAudio(file) {
    this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
    const arrayBuffer = await file.arrayBuffer()
    this.audioBuffer = await this.audioContext.decodeAudioData(arrayBuffer)
  }

  /**
   * 对整个音频进行逐帧音高检测
   * @returns {Array} 离散音符数组
   */
  analyzeFullAudio() {
    if (!this.audioBuffer) throw new Error('请先调用 loadAudio() 加载音频')

    const channelData = this.audioBuffer.getChannelData(0)
    const sampleRate = this.audioBuffer.sampleRate
    const frameSize = 4096
    const hopSize = 2048
    const frames = []

    for (let i = 0; i + frameSize < channelData.length; i += hopSize) {
      const frame = channelData.slice(i, i + frameSize)
      const freq = detectPitchACF(frame, sampleRate)
      const time = i / sampleRate

      if (freq > 0) {
        frames.push({
          time,
          frequency: freq,
          midi: freqToMidi(freq),
        })
      }
    }

    return segmentNotes(frames)
  }

  /**
   * 播放音频
   */
  play(startOffset = 0) {
    if (!this.audioBuffer || !this.audioContext) return null
    const source = this.audioContext.createBufferSource()
    source.buffer = this.audioBuffer
    source.connect(this.audioContext.destination)
    source.start(0, startOffset)
    return source
  }

  /**
   * 获取音频时长
   */
  getDuration() {
    return this.audioBuffer ? this.audioBuffer.duration : 0
  }

  /**
   * 关闭上下文
   */
  close() {
    if (this.audioContext && this.audioContext.state !== 'closed') {
      this.audioContext.close()
    }
  }
}

/**
 * 使用 OfflineAudioContext 生成测试音频 (正弦波序列)
 * @returns {Promise<Blob>} WAV 格式的 Blob
 */
export async function generateDemoAudio() {
  const sampleRate = 44100
  const noteDuration = 0.8
  const gap = 0.2
  // C4, D4, F4, G4, A4 - 五声音阶
  const frequencies = [261.63, 293.66, 349.23, 392.00, 440.00]
  const totalDuration = frequencies.length * (noteDuration + gap)

  const ctx = new OfflineAudioContext(1, sampleRate * totalDuration, sampleRate)

  frequencies.forEach((freq, i) => {
    const osc = ctx.createOscillator()
    const gain = ctx.createGain()
    osc.frequency.value = freq
    osc.type = 'sine'
    osc.connect(gain)
    gain.connect(ctx.destination)

    const startTime = i * (noteDuration + gap)
    // 渐入渐出避免爆音
    gain.gain.setValueAtTime(0, startTime)
    gain.gain.linearRampToValueAtTime(0.5, startTime + 0.02)
    gain.gain.setValueAtTime(0.5, startTime + noteDuration - 0.05)
    gain.gain.linearRampToValueAtTime(0, startTime + noteDuration)

    osc.start(startTime)
    osc.stop(startTime + noteDuration)
  })

  const renderedBuffer = await ctx.startRendering()
  return audioBufferToWav(renderedBuffer)
}

/**
 * AudioBuffer 转 WAV Blob
 */
function audioBufferToWav(buffer) {
  const numChannels = 1
  const sampleRate = buffer.sampleRate
  const format = 1 // PCM
  const bitDepth = 16
  const channelData = buffer.getChannelData(0)
  const dataLength = channelData.length * (bitDepth / 8)
  const headerLength = 44
  const totalLength = headerLength + dataLength

  const arrayBuffer = new ArrayBuffer(totalLength)
  const view = new DataView(arrayBuffer)

  // WAV header
  writeString(view, 0, 'RIFF')
  view.setUint32(4, totalLength - 8, true)
  writeString(view, 8, 'WAVE')
  writeString(view, 12, 'fmt ')
  view.setUint32(16, 16, true) // chunk size
  view.setUint16(20, format, true)
  view.setUint16(22, numChannels, true)
  view.setUint32(24, sampleRate, true)
  view.setUint32(28, sampleRate * numChannels * (bitDepth / 8), true)
  view.setUint16(32, numChannels * (bitDepth / 8), true)
  view.setUint16(34, bitDepth, true)
  writeString(view, 36, 'data')
  view.setUint32(40, dataLength, true)

  // PCM data
  let offset = 44
  for (let i = 0; i < channelData.length; i++) {
    const sample = Math.max(-1, Math.min(1, channelData[i]))
    view.setInt16(offset, sample < 0 ? sample * 0x8000 : sample * 0x7FFF, true)
    offset += 2
  }

  return new Blob([arrayBuffer], { type: 'audio/wav' })
}

function writeString(view, offset, string) {
  for (let i = 0; i < string.length; i++) {
    view.setUint8(offset + i, string.charCodeAt(i))
  }
}
