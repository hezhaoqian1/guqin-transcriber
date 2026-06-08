import request from '@/utils/request'

// 查询琴派列表
export function listSchool(query) {
  return request({
    url: '/guqin/school/list',
    method: 'get',
    params: query
  })
}

// 查询琴派详细
export function getSchool(schoolId) {
  return request({
    url: '/guqin/school/' + schoolId,
    method: 'get'
  })
}

// 新增琴派
export function addSchool(data) {
  return request({
    url: '/guqin/school',
    method: 'post',
    data: data
  })
}

// 修改琴派
export function updateSchool(data) {
  return request({
    url: '/guqin/school',
    method: 'put',
    data: data
  })
}

// 删除琴派
export function delSchool(schoolId) {
  return request({
    url: '/guqin/school/' + schoolId,
    method: 'delete'
  })
}
