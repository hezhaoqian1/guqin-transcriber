import request from './request'

// 获取全部曲目列表（不分页）
export function fetchAllPieces(params) {
  return request('/pieces/all', { params })
}

// 获取曲目列表（分页）
export function fetchPieces(params) {
  return request('/pieces', { params })
}

// 获取曲目详情
export function fetchPieceById(pieceId) {
  return request('/pieces/' + pieceId)
}
