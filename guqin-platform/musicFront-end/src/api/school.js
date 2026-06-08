import request from './request'

// 获取全部琴派列表
export function fetchSchools() {
  return request('/schools')
}
