import request from './request'

// 获取全部指法列表
export function fetchTechniques(handType) {
  return request('/techniques', { params: { handType } })
}

// 获取指法详情
export function fetchTechniqueById(techniqueId) {
  return request('/techniques/' + techniqueId)
}
