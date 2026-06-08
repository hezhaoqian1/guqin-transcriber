/**
 * 古琴减字谱数据与映射
 * Jianzipu notation data and mappings
 */

// 正调 (Standard tuning) 弦→散音映射
// 七弦从外到内: C D F G A c d
// 首调唱名: 5 6 1 2 3 5 6
export const STANDARD_TUNING = {
  name: '正调',
  alias: 'F宫调',
  strings: [
    { number: 1, openPitch: 'C3', solfege: '5', noteName: 'C' },
    { number: 2, openPitch: 'D3', solfege: '6', noteName: 'D' },
    { number: 3, openPitch: 'F3', solfege: '1', noteName: 'F' },
    { number: 4, openPitch: 'G3', solfege: '2', noteName: 'G' },
    { number: 5, openPitch: 'A3', solfege: '3', noteName: 'A' },
    { number: 6, openPitch: 'C4', solfege: '5', noteName: 'c' },
    { number: 7, openPitch: 'D4', solfege: '6', noteName: 'd' },
  ],
}

// 常用定弦 (Common tunings)
export const TUNINGS = [
  STANDARD_TUNING,
  {
    name: '慢三弦',
    alias: '降B宫调 / 紧五弦',
    description: '三弦降低半音至E',
    strings: [
      { number: 1, openPitch: 'C3', solfege: '5', noteName: 'C' },
      { number: 2, openPitch: 'D3', solfege: '6', noteName: 'D' },
      { number: 3, openPitch: 'E3', solfege: '7', noteName: 'E' },
      { number: 4, openPitch: 'G3', solfege: '2', noteName: 'G' },
      { number: 5, openPitch: 'A3', solfege: '3', noteName: 'A' },
      { number: 6, openPitch: 'C4', solfege: '5', noteName: 'c' },
      { number: 7, openPitch: 'D4', solfege: '6', noteName: 'd' },
    ],
  },
  {
    name: '慢一三弦',
    alias: '降E宫调',
    description: '一弦、三弦各降半音',
    strings: [
      { number: 1, openPitch: 'B2', solfege: '#4', noteName: 'B' },
      { number: 2, openPitch: 'D3', solfege: '6', noteName: 'D' },
      { number: 3, openPitch: 'E3', solfege: '7', noteName: 'E' },
      { number: 4, openPitch: 'G3', solfege: '2', noteName: 'G' },
      { number: 5, openPitch: 'A3', solfege: '3', noteName: 'A' },
      { number: 6, openPitch: 'C4', solfege: '5', noteName: 'c' },
      { number: 7, openPitch: 'D4', solfege: '6', noteName: 'd' },
    ],
  },
  {
    name: '紧五弦',
    alias: 'C宫调',
    description: '五弦升高半音至Bb',
    strings: [
      { number: 1, openPitch: 'C3', solfege: '1', noteName: 'C' },
      { number: 2, openPitch: 'D3', solfege: '2', noteName: 'D' },
      { number: 3, openPitch: 'F3', solfege: '4', noteName: 'F' },
      { number: 4, openPitch: 'G3', solfege: '5', noteName: 'G' },
      { number: 5, openPitch: 'Bb3', solfege: 'b7', noteName: 'Bb' },
      { number: 6, openPitch: 'C4', solfege: '1', noteName: 'c' },
      { number: 7, openPitch: 'D4', solfege: '2', noteName: 'd' },
    ],
  },
]

// 十三徽位置（弦长比例）
// 徽位号 → 弦长比例(从岳山到龙龈)
export const HUI_POSITIONS = {
  1: 1 / 8,
  2: 1 / 6,
  3: 1 / 5,
  4: 1 / 4,
  5: 1 / 3,
  6: 2 / 5,
  7: 1 / 2,
  8: 3 / 5,
  9: 2 / 3,
  10: 3 / 4,
  11: 4 / 5,
  12: 5 / 6,
  13: 7 / 8,
}

// 徽位→音程关系(以散音为基准, 单位:半音)
// 按音: 缩短有效弦长 → 音高升高
// 泛音: 在节点处轻触
export const HUI_INTERVALS = {
  // 按音 (pressed) - 从散音到该徽的半音数
  pressed: {
    1: 24, // 两个八度
    2: 19, // 八度+纯五度
    3: 17, // 八度+大三度 (近似)
    4: 12, // 八度
    5: 7,  // 纯五度
    6: 5,  // 纯四度
    7: 0,  // 散音同音 (实际是八度below)
    // 7-13 对称
    8: 5,
    9: 7,
    10: 12,
    11: 17,
    12: 19,
    13: 24,
  },
  // 泛音 (harmonics)
  harmonic: {
    1: 36,
    2: 31,
    3: 28,
    4: 24,
    5: 19,
    6: 17, // 近似
    7: 12,
    8: 17,
    9: 19,
    10: 24,
    11: 28,
    12: 31,
    13: 36,
  },
}

// 右手指法
export const RIGHT_HAND_TECHNIQUES = {
  '擘': { pinyin: 'bò', finger: '大指向外弹', direction: 'outward', description: '大指向外拨弦，指甲触弦', english: 'Thumb outward pluck' },
  '托': { pinyin: 'tuō', finger: '大指向内弹', direction: 'inward', description: '大指向内拨弦，指肉触弦', english: 'Thumb inward pluck' },
  '抹': { pinyin: 'mǒ', finger: '食指向内弹', direction: 'inward', description: '食指向内拨弦', english: 'Index finger inward' },
  '挑': { pinyin: 'tiāo', finger: '食指向外弹', direction: 'outward', description: '食指向外拨弦', english: 'Index finger outward' },
  '勾': { pinyin: 'gōu', finger: '中指向内弹', direction: 'inward', description: '中指向内拨弦', english: 'Middle finger inward' },
  '剔': { pinyin: 'tī', finger: '中指向外弹', direction: 'outward', description: '中指向外拨弦', english: 'Middle finger outward' },
  '打': { pinyin: 'dǎ', finger: '名指向内弹', direction: 'inward', description: '名指（无名指）向内拨弦', english: 'Ring finger inward' },
  '摘': { pinyin: 'zhāi', finger: '名指向外弹', direction: 'outward', description: '名指向外拨弦', english: 'Ring finger outward' },
  '历': { pinyin: 'lì', finger: '食指连挑数弦', direction: 'outward', description: '食指连续向外快速拨两三根弦', english: 'Rapid sequential outward pluck' },
  '撮': { pinyin: 'cuō', finger: '同时弹两弦', direction: 'both', description: '大指与中指同时弹相隔的两根弦', english: 'Simultaneous two-string pluck' },
  '滚': { pinyin: 'gǔn', finger: '名指连弹', direction: 'inward', description: '名指从外向内连续拨多弦', english: 'Rolling inward across strings' },
  '拂': { pinyin: 'fú', finger: '食指连弹', direction: 'outward', description: '食指从内向外连续拨多弦', english: 'Sweeping outward across strings' },
  '轮': { pinyin: 'lún', finger: '名中食连弹', direction: 'mixed', description: '名指、中指、食指依次向内弹同一弦', english: 'Tremolo with three fingers' },
}

// 左手指法
export const LEFT_HAND_TECHNIQUES = {
  '大': { pinyin: 'dà', finger: '大指', position: 'press', description: '大指按弦', english: 'Thumb press' },
  '食': { pinyin: 'shí', finger: '食指', position: 'press', description: '食指按弦', english: 'Index press' },
  '中': { pinyin: 'zhōng', finger: '中指', position: 'press', description: '中指按弦', english: 'Middle press' },
  '名': { pinyin: 'míng', finger: '名指', position: 'press', description: '名指（无名指）按弦', english: 'Ring press' },
  '吟': { pinyin: 'yín', finger: '左手', position: 'vibrato', description: '左手在徽位做细微往复振动', english: 'Fine vibrato' },
  '猱': { pinyin: 'náo', finger: '左手', position: 'vibrato', description: '左手在徽位做较大幅度往复振动', english: 'Wide vibrato' },
  '绰': { pinyin: 'chāo', finger: '左手', position: 'slide', description: '从下方滑向目标音', english: 'Slide up to note' },
  '注': { pinyin: 'zhù', finger: '左手', position: 'slide', description: '从上方滑向目标音', english: 'Slide down to note' },
  '上': { pinyin: 'shàng', finger: '左手', position: 'slide', description: '弹后左手向上滑', english: 'Ascending slide after pluck' },
  '下': { pinyin: 'xià', finger: '左手', position: 'slide', description: '弹后左手向下滑', english: 'Descending slide after pluck' },
  '进': { pinyin: 'jìn', finger: '左手', position: 'slide', description: '按弦后向岳山方向移动一个音位', english: 'Shift up one position' },
  '退': { pinyin: 'tuì', finger: '左手', position: 'slide', description: '按弦后向龙龈方向移动一个音位', english: 'Shift down one position' },
  '泛': { pinyin: 'fàn', finger: '左手', position: 'harmonic', description: '轻触弦面产生泛音', english: 'Harmonic' },
  '按': { pinyin: 'àn', finger: '左手', position: 'press', description: '指按弦至琴面', english: 'Press to fingerboard' },
}

// 弦序中文数字映射
export const STRING_NAMES = {
  1: '一', 2: '二', 3: '三', 4: '四',
  5: '五', 6: '六', 7: '七',
}

// 示例减字谱数据 (模拟识别结果)
export const SAMPLE_JIANZI_DATA = [
  {
    id: 1,
    char: '散',
    components: { rightHand: '勾', string: 4, leftHand: null, hui: null, fen: null, type: 'open' },
    pitch: { solfege: '2', noteName: 'G3', midi: 55 },
    confidence: 0.95,
    duration: 1.0,
  },
  {
    id: 2,
    char: '挑七',
    components: { rightHand: '挑', string: 7, leftHand: null, hui: null, fen: null, type: 'open' },
    pitch: { solfege: '6', noteName: 'D4', midi: 62 },
    confidence: 0.92,
    duration: 0.5,
  },
  {
    id: 3,
    char: '大九徽勾三',
    components: { rightHand: '勾', string: 3, leftHand: '大', hui: 9, fen: 0, type: 'pressed' },
    pitch: { solfege: '5', noteName: 'C4', midi: 60 },
    confidence: 0.88,
    duration: 1.0,
  },
  {
    id: 4,
    char: '名十徽挑五',
    components: { rightHand: '挑', string: 5, leftHand: '名', hui: 10, fen: 0, type: 'pressed' },
    pitch: { solfege: '3', noteName: 'A4', midi: 69 },
    confidence: 0.72,
    duration: 0.5,
  },
  {
    id: 5,
    char: '泛七徽勾一',
    components: { rightHand: '勾', string: 1, leftHand: '泛', hui: 7, fen: 0, type: 'harmonic' },
    pitch: { solfege: '5', noteName: 'C4', midi: 60 },
    confidence: 0.90,
    duration: 2.0,
  },
  {
    id: 6,
    char: '大七徽抹二',
    components: { rightHand: '抹', string: 2, leftHand: '大', hui: 7, fen: 0, type: 'pressed' },
    pitch: { solfege: '6', noteName: 'D4', midi: 62 },
    confidence: 0.85,
    duration: 1.0,
  },
  {
    id: 7,
    char: '中九徽勾五',
    components: { rightHand: '勾', string: 5, leftHand: '中', hui: 9, fen: 0, type: 'pressed' },
    pitch: { solfege: '6', noteName: 'E4', midi: 64 },
    confidence: 0.60,
    duration: 0.5,
  },
  {
    id: 8,
    char: '散托一',
    components: { rightHand: '托', string: 1, leftHand: null, hui: null, fen: null, type: 'open' },
    pitch: { solfege: '5', noteName: 'C3', midi: 48 },
    confidence: 0.97,
    duration: 4.0,
  },
]

// 音名→简谱对照 (正调 F宫)
export const NOTE_TO_JIANPU = {
  'C': '5', 'D': '6', 'E': '7', 'F': '1', 'G': '2', 'A': '3', 'B': '#4',
  'Bb': '4', 'Eb': 'b7', 'Ab': 'b3',
}

/**
 * 根据弦号、徽位、类型计算音高
 * @param {number} stringNum 弦号 1-7
 * @param {number|null} hui 徽位 1-13
 * @param {string} type 'open'|'pressed'|'harmonic'
 * @param {object} tuning 定弦对象
 * @returns {object} { solfege, noteName, midi }
 */
export function calculatePitch(stringNum, hui, type, tuning = STANDARD_TUNING) {
  const stringInfo = tuning.strings.find(s => s.number === stringNum)
  if (!stringInfo) return null

  if (type === 'open' || !hui) {
    return {
      solfege: stringInfo.solfege,
      noteName: stringInfo.openPitch,
      midi: pitchToMidi(stringInfo.openPitch),
    }
  }

  const intervals = type === 'harmonic' ? HUI_INTERVALS.harmonic : HUI_INTERVALS.pressed
  const interval = intervals[hui]
  if (interval === undefined) return null

  const baseMidi = pitchToMidi(stringInfo.openPitch)
  const resultMidi = baseMidi + interval

  return {
    solfege: midiToSolfege(resultMidi, tuning),
    noteName: midiToNoteName(resultMidi),
    midi: resultMidi,
  }
}

// MIDI工具函数
const NOTE_NAMES = ['C', 'C#', 'D', 'D#', 'E', 'F', 'F#', 'G', 'G#', 'A', 'A#', 'B']

export function pitchToMidi(pitch) {
  const match = pitch.match(/^([A-Ga-g])(#|b)?(\d)$/)
  if (!match) return 60
  let note = match[1].toUpperCase()
  const accidental = match[2]
  const octave = parseInt(match[3])
  let noteIndex = NOTE_NAMES.indexOf(note)
  if (accidental === '#') noteIndex++
  if (accidental === 'b') noteIndex--
  return (octave + 1) * 12 + noteIndex
}

export function midiToNoteName(midi) {
  const octave = Math.floor(midi / 12) - 1
  const noteIndex = midi % 12
  return NOTE_NAMES[noteIndex] + octave
}

export function midiToSolfege(midi) {
  // 简化映射 (正调 F=1)
  const solfegeMap = { 0: '5', 1: '#5', 2: '6', 3: 'b7', 4: '7', 5: '1', 6: '#1', 7: '2', 8: 'b3', 9: '3', 10: '4', 11: '#4' }
  const noteIndex = midi % 12
  return solfegeMap[noteIndex] || '?'
}
