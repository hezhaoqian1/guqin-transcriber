import request from '@/utils/request'

// 查询指法列表
export function listTechnique(query) {
  return request({
    url: '/guqin/technique/list',
    method: 'get',
    params: query
  })
}

// 查询指法详细
export function getTechnique(techniqueId) {
  return request({
    url: '/guqin/technique/' + techniqueId,
    method: 'get'
  })
}

// 新增指法
export function addTechnique(data) {
  return request({
    url: '/guqin/technique',
    method: 'post',
    data: data
  })
}

// 修改指法
export function updateTechnique(data) {
  return request({
    url: '/guqin/technique',
    method: 'put',
    data: data
  })
}

// 删除指法
export function delTechnique(techniqueId) {
  return request({
    url: '/guqin/technique/' + techniqueId,
    method: 'delete'
  })
}
