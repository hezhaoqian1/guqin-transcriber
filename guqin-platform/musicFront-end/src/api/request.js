/**
 * 封装axios请求工具
 */
const BASE_URL = '/api/guqin'

async function request(url, options = {}) {
  const { method = 'GET', params, data } = options

  let fullUrl = BASE_URL + url

  // 处理 GET 请求的查询参数
  if (params) {
    const searchParams = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        searchParams.append(key, value)
      }
    })
    const queryString = searchParams.toString()
    if (queryString) {
      fullUrl += '?' + queryString
    }
  }

  const fetchOptions = {
    method,
    headers: {
      'Content-Type': 'application/json',
    },
  }

  if (data) {
    fetchOptions.body = JSON.stringify(data)
  }

  try {
    const response = await fetch(fullUrl, fetchOptions)
    const result = await response.json()
    return result
  } catch (error) {
    console.error('请求失败:', error)
    throw error
  }
}

export default request
