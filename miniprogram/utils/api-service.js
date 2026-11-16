const { baseUrl, development } = require('./api-config')
const TOKEN_KEY = 'stylelab_access_token'
const USER_KEY = 'stylelab_user'

function token() { return wx.getStorageSync(TOKEN_KEY) || '' }
function getUser() { return wx.getStorageSync(USER_KEY) || null }
function authHeaders() { return token() ? { Authorization: `Bearer ${token()}` } : {} }

function request(path, options = {}) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${baseUrl}${path}`,
      method: options.method || 'GET',
      data: options.data,
      header: { 'content-type': 'application/json', ...authHeaders(), ...(options.header || {}) },
      timeout: 15000,
      success: response => {
        const body = response.data || {}
        if (response.statusCode === 401) { logout(); return reject(new Error('请先登录')) }
        if (response.statusCode >= 400 || body.code !== 0) return reject(new Error(body.message || `请求失败（${response.statusCode}）`))
        resolve(body.data)
      },
      fail: error => reject(new Error(error.errMsg || '无法连接服务器'))
    })
  })
}

function uploadImage(filePath, resourceType) {
  return new Promise((resolve, reject) => wx.uploadFile({
    url: `${baseUrl}/api/v1/files/images`, filePath, name: 'file', formData: { resourceType }, header: authHeaders(), timeout: 30000,
    success: response => {
      let body
      try { body = JSON.parse(response.data) } catch { return reject(new Error('上传响应格式错误')) }
      if (response.statusCode >= 400 || body.code !== 0) return reject(new Error(body.message || '图片上传失败'))
      resolve(body.data)
    },
    fail: error => reject(new Error(error.errMsg || '图片上传失败'))
  }))
}

const privateImageCache = new Map()
function privatePath(path, cacheKey = path) {
  if (!path) return Promise.resolve('')
  if (privateImageCache.has(cacheKey)) return Promise.resolve(privateImageCache.get(cacheKey))
  return new Promise((resolve, reject) => wx.downloadFile({
    url: `${baseUrl}${path}`,
    header: authHeaders(), timeout: 30000,
    success: response => {
      if (response.statusCode === 401) { logout(); return reject(new Error('请先登录')) }
      if (response.statusCode >= 400) return reject(new Error(`图片读取失败（${response.statusCode}）`))
      privateImageCache.set(cacheKey, response.tempFilePath); resolve(response.tempFilePath)
    },
    fail: error => reject(new Error(error.errMsg || '图片读取失败'))
  }))
}
function privateImage(id) { return id ? privatePath(`/api/v1/files/${id}`, id) : Promise.resolve('') }
function publicImage(workId) { return workId ? `${baseUrl}/api/public/works/${workId}/image` : '' }
function toTime(value) { return value ? new Date(value).getTime() : 0 }
async function mapTask(row) {
  if (!row) return row
  const [contentImage, styleImage, resultImage] = await Promise.all([privateImage(row.contentImageId), privateImage(row.styleImageId), privateImage(row.resultImageId)])
  return { ...row, contentImage, styleImage, resultImage, createdAt: toTime(row.createdAt), startedAt: toTime(row.startedAt), finishedAt: toTime(row.finishedAt), modeLabel: row.mode === 'custom' ? '自定义风格' : '官方模板', strengthLabel: { weak: '轻柔', medium: '均衡', strong: '浓郁' }[row.strength] || row.strength, statusLabel: { waiting: '等待处理', processing: '生成中', success: '生成完成', failed: '生成失败' }[row.status] || row.status, tone: row.mode === 'custom' ? 'rose' : 'amber', icon: row.mode === 'custom' ? '私' : '画', modelVersion: 'StyleID-0.1' }
}
function mapWork(row) {
  if (!row) return row
  return { ...row, resultImage: publicImage(row.id), createdAt: toTime(row.createdAt), publishedAt: toTime(row.publishedAt), reviewedAt: toTime(row.reviewedAt), source: 'server', icon: row.mode === 'custom' ? '私' : '画', tone: row.mode === 'custom' ? 'rose' : 'amber', strengthLabel: { weak: '轻柔', medium: '均衡', strong: '浓郁' }[row.strength] || row.strength }
}
async function mapOwnWork(row) { const work = mapWork(row); if (work?.resultImageId) work.resultImage = await privateImage(work.resultImageId); return work }

async function login(code, profile = {}) {
  let loginCode = code
  if (development) { loginCode = wx.getStorageSync('stylelab_development_identity'); if (!loginCode) { loginCode = `dev-${Date.now()}-${Math.floor(Math.random() * 1000000)}`; wx.setStorageSync('stylelab_development_identity', loginCode) } }
  const data = await request('/api/v1/auth/wechat-login', { method: 'POST', data: { code: loginCode, nickname: profile.nickName || 'StyleLab 用户', avatarUrl: profile.avatarUrl || '' } })
  const user = { ...data.user, nickName: data.user.nickname, avatarText: (data.user.nickname || 'S').slice(0, 1) }
  wx.setStorageSync(TOKEN_KEY, data.accessToken); wx.setStorageSync(USER_KEY, user)
  return user
}
function logout() { privateImageCache.clear(); wx.removeStorageSync(TOKEN_KEY); wx.removeStorageSync(USER_KEY) }
async function getTemplates() { return request('/api/v1/templates') }
async function getTasks() { return Promise.all((await request('/api/v1/tasks')).map(mapTask)) }
async function getTask(id) { return mapTask(await request(`/api/v1/tasks/${id}`)) }
async function createTask(data) { return mapTask(await request('/api/v1/tasks', { method: 'POST', data })) }
async function retryTask(id) { return mapTask(await request(`/api/v1/tasks/${id}/retry`, { method: 'POST' })) }
async function getOriginalTaskImage(id, refresh = false) { const key = `original-${id}`; if (refresh) privateImageCache.delete(key); return privatePath(`/api/v1/tasks/${id}/original-image`, key) }
async function restoreOriginalTaskImage(id) { privateImageCache.clear(); return mapTask(await request(`/api/v1/tasks/${id}/restore-original`, { method: 'POST' })) }
function uploadEditedResult(taskId, sourceImageId, filePath, editSnapshot) { return new Promise((resolve, reject) => wx.uploadFile({ url: `${baseUrl}/api/v1/tasks/${taskId}/edited-images`, filePath, name: 'file', formData: { sourceImageId, editSnapshot: JSON.stringify(editSnapshot) }, header: authHeaders(), timeout: 60000, success: async response => { let body; try { body = JSON.parse(response.data) } catch { return reject(new Error('编辑图片响应格式错误')) } if (response.statusCode >= 400 || body.code !== 0) return reject(new Error(body.message || '编辑图片保存失败')); privateImageCache.clear(); try { resolve(await mapTask(body.data)) } catch (error) { reject(error) } }, fail: error => reject(new Error(error.errMsg || '编辑图片保存失败')) })) }
async function deleteTask(id) { return request(`/api/v1/tasks/${id}`, { method: 'DELETE' }) }
async function toggleFavorite(id) { return mapTask(await request(`/api/v1/tasks/${id}/favorite`, { method: 'POST' })) }
async function publishTask(taskId, title, description = '') { return mapOwnWork(await request('/api/v1/works', { method: 'POST', data: { taskId, title, description } })) }
async function getUserWorks() { return Promise.all((await request('/api/v1/works/mine')).map(mapOwnWork)) }
async function getOwnWork(id) { return mapOwnWork(await request(`/api/v1/works/${id}`)) }
async function withdrawWork(id) { return mapOwnWork(await request(`/api/v1/works/${id}/withdraw`, { method: 'POST' })) }
async function resubmitWork(id) { return mapOwnWork(await request(`/api/v1/works/${id}/resubmit`, { method: 'POST' })) }
async function deleteWork(id) { return request(`/api/v1/works/${id}`, { method: 'DELETE' }) }
async function toggleLike(id) { return mapWork(await request(`/api/v1/works/${id}/like`, { method: 'POST' })) }
async function queryWorks(options = {}) {
  const query = Object.entries({ keyword: options.keyword || '', templateId: options.templateId || 'all', sort: options.sort || 'latest', page: options.page || 1, pageSize: options.pageSize || 6 }).map(([k, v]) => `${k}=${encodeURIComponent(v)}`).join('&')
  const result = await request(`/api/public/works?${query}`)
  return { ...result, items: result.items.map(mapWork) }
}
async function getPublicWork(id) { return mapWork(await request(`/api/public/works/${id}`)) }
async function getComments(id) { return (await request(`/api/public/works/${id}/comments`)).map(item => ({ ...item, createdAt: toTime(item.createdAt), avatarText: (item.author || 'S').slice(0, 1) })) }
async function addComment(id, content) { return request(`/api/v1/works/${id}/comments`, { method: 'POST', data: { content } }) }
async function deleteComment(id) { return request(`/api/v1/works/comments/${id}`, { method: 'DELETE' }) }

module.exports = { baseUrl, token, getUser, login, logout, getTemplates, uploadImage, getTasks, getTask, createTask, retryTask, getOriginalTaskImage, restoreOriginalTaskImage, uploadEditedResult, deleteTask, toggleFavorite, publishTask, getUserWorks, getOwnWork, withdrawWork, resubmitWork, deleteWork, toggleLike, queryWorks, getPublicWork, getComments, addComment, deleteComment }
