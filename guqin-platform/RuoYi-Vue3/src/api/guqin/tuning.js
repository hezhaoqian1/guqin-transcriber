import request from '@/utils/request'

// 查询定弦列表
export function listTuning(query) {
  return request({
    url: '/guqin/tuning/list',
    method: 'get',
    params: query
  })
}

// 查询定弦详细
export function getTuning(tuningId) {
  return request({
    url: '/guqin/tuning/' + tuningId,
    method: 'get'
  })
}

// 新增定弦
export function addTuning(data) {
  return request({
    url: '/guqin/tuning',
    method: 'post',
    data: data
  })
}

// 修改定弦
export function updateTuning(data) {
  return request({
    url: '/guqin/tuning',
    method: 'put',
    data: data
  })
}

// 删除定弦
export function delTuning(tuningId) {
  return request({
    url: '/guqin/tuning/' + tuningId,
    method: 'delete'
  })
}
