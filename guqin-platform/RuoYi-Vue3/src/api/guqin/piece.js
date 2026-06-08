import request from '@/utils/request'

// 查询曲目列表
export function listPiece(query) {
  return request({
    url: '/guqin/piece/list',
    method: 'get',
    params: query
  })
}

// 查询曲目详细
export function getPiece(pieceId) {
  return request({
    url: '/guqin/piece/' + pieceId,
    method: 'get'
  })
}

// 新增曲目
export function addPiece(data) {
  return request({
    url: '/guqin/piece',
    method: 'post',
    data: data
  })
}

// 修改曲目
export function updatePiece(data) {
  return request({
    url: '/guqin/piece',
    method: 'put',
    data: data
  })
}

// 删除曲目
export function delPiece(pieceId) {
  return request({
    url: '/guqin/piece/' + pieceId,
    method: 'delete'
  })
}
