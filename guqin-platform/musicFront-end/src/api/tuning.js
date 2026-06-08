import request from './request'

// 获取全部定弦列表（含弦位）
export function fetchTunings() {
  return request('/tunings')
}

// 获取定弦详情
export function fetchTuningById(tuningId) {
  return request('/tunings/' + tuningId)
}
