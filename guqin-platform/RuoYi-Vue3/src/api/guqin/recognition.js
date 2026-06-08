import request from '@/utils/request'

export function analyzeRecognition(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/api/guqin/recognition/analyze',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data',
      isToken: false
    }
  })
}
