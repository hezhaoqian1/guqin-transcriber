/**
 * 谱面识别 API
 */

const BASE_URL = '/api/guqin'

/**
 * 上传文件进行谱面识别
 * @param {File|Blob} file 图片或PDF文件
 * @returns {Promise<object>} 识别结果
 */
export async function analyzeScore(file) {
  const formData = new FormData()
  formData.append('file', file)

  const response = await fetch(BASE_URL + '/recognition/analyze', {
    method: 'POST',
    body: formData,
    // 不设置 Content-Type，让浏览器自动设置 multipart/form-data boundary
  })

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`)
  }
  return response.json()
}
