const KEYS = {
  tasks: 'stylelab_tasks',
  works: 'stylelab_works',
  user: 'stylelab_user',
  userIdentity: 'stylelab_user_identity'
}

const seedWorks = [
  { id: 'seed-1', title: '雨后的旧街', author: '林间风', tone: 'amber', icon: '雨', likes: 128, liked: false, templateId: 'oil', template: '经典油画', strength: 'medium', strengthLabel: '均衡', reviewStatus: 'approved', source: 'seed' },
  { id: 'seed-2', title: '山色有无中', author: '一页山水', tone: 'ink', icon: '山', likes: 96, liked: true, templateId: 'ink', template: '东方水墨', strength: 'weak', strengthLabel: '轻柔', reviewStatus: 'approved', source: 'seed' },
  { id: 'seed-3', title: '午后的风', author: '柚子汽水', tone: 'sky', icon: '✦', likes: 74, liked: false, templateId: 'anime', template: '清新动漫', strength: 'strong', strengthLabel: '浓郁', reviewStatus: 'approved', source: 'seed' },
  { id: 'seed-4', title: '花园来信', author: '小满', tone: 'rose', icon: '花', likes: 53, liked: false, templateId: 'watercolor', template: '柔和水彩', strength: 'medium', strengthLabel: '均衡', reviewStatus: 'approved', source: 'seed' }
]

function ensureStorage() {
  if (!wx.getStorageSync(KEYS.tasks)) wx.setStorageSync(KEYS.tasks, [])
  if (!wx.getStorageSync(KEYS.works)) wx.setStorageSync(KEYS.works, seedWorks)
}

function settleTasks() {
  ensureStorage()
  const now = Date.now()
  const tasks = wx.getStorageSync(KEYS.tasks) || []
  let changed = false
  tasks.forEach(task => {
    if (typeof task.favorite !== 'boolean') { task.favorite = false; changed = true }
    if (!task.publicationStatus) { task.publicationStatus = 'private'; changed = true }
    if (!task.modelVersion) { task.modelVersion = 'StyleID-prototype-0.1'; changed = true }
    if (!task.paramSnapshot) { task.paramSnapshot = { templateVersion: 'legacy-0.1', strength: task.strength, parameters: {} }; changed = true }
    if (!['waiting', 'processing'].includes(task.status)) return
    const elapsed = now - (task.startedAt || task.createdAt)
    const duration = task.mockDuration || 9000
    if (elapsed >= duration) {
      task.status = task.simulateFailure ? 'failed' : 'success'
      task.statusLabel = task.simulateFailure ? '生成失败' : '生成完成'
      task.progress = task.simulateFailure ? 72 : 100
      task.finishedAt = now
      task.durationMs = Math.max(0, now - (task.startedAt || task.createdAt))
      if (!task.simulateFailure) task.resultImage = task.resultImage || task.contentImage
      if (task.simulateFailure) {
        task.errorCode = 'MODEL_TIMEOUT'
        task.errorMessage = '模拟推理服务响应超时，可重新提交任务。'
      }
      changed = true
    } else {
      const progress = Math.max(8, Math.min(92, Math.round((elapsed / duration) * 92)))
      task.progress = progress
      task.status = progress < 18 ? 'waiting' : 'processing'
      task.statusLabel = progress < 18 ? '等待处理' : '生成中'
      changed = true
    }
  })
  if (changed) wx.setStorageSync(KEYS.tasks, tasks)
  return tasks
}

function getTasks() {
  return settleTasks().sort((a, b) => b.createdAt - a.createdAt)
}

function getTask(id) {
  return getTasks().find(item => item.id === id)
}

function createTask(payload) {
  ensureStorage()
  const tasks = wx.getStorageSync(KEYS.tasks) || []
  if (payload.clientRequestId) {
    const existing = tasks.find(item => item.clientRequestId === payload.clientRequestId)
    if (existing) return existing
  }
  const now = Date.now()
  const id = `${now}-${Math.floor(Math.random() * 1000)}`
  const task = {
    ...payload,
    id,
    clientRequestId: payload.clientRequestId || `req-${id}`,
    ownerId: getUser() ? getUser().id : '',
    createdAt: now,
    startedAt: now,
    mockDuration: 8500,
    status: 'waiting',
    statusLabel: '等待处理',
    progress: 8,
    favorite: false,
    publicationStatus: 'private',
    modelVersion: 'StyleID-prototype-0.1'
  }
  tasks.unshift(task)
  wx.setStorageSync(KEYS.tasks, tasks)
  return task
}

function patchTask(id, patch) {
  const tasks = wx.getStorageSync(KEYS.tasks) || []
  const index = tasks.findIndex(item => item.id === id)
  if (index < 0) return null
  tasks[index] = { ...tasks[index], ...patch }
  wx.setStorageSync(KEYS.tasks, tasks)
  return tasks[index]
}

function retryTask(id) {
  const original = getTask(id)
  if (!original) return null
  return createTask({
    mode: original.mode,
    modeLabel: original.modeLabel,
    templateId: original.templateId,
    templateName: original.templateName,
    tone: original.tone,
    icon: original.icon,
    strength: original.strength,
    strengthLabel: original.strengthLabel,
    contentImage: original.contentImage,
    styleImage: original.styleImage,
    contentImageInfo: original.contentImageInfo,
    styleImageInfo: original.styleImageInfo,
    paramSnapshot: original.paramSnapshot,
    retryOf: original.id,
    simulateFailure: false
  })
}

function deleteTask(id) {
  const tasks = (wx.getStorageSync(KEYS.tasks) || []).filter(item => item.id !== id)
  const works = (wx.getStorageSync(KEYS.works) || []).filter(item => item.taskId !== id)
  wx.setStorageSync(KEYS.tasks, tasks)
  wx.setStorageSync(KEYS.works, works)
}

function toggleFavorite(id) {
  const task = getTask(id)
  return task ? patchTask(id, { favorite: !task.favorite }) : null
}

function getWorks(includePending = false) {
  ensureStorage()
  const works = wx.getStorageSync(KEYS.works) || []
  return includePending ? works : works.filter(item => item.reviewStatus === 'approved')
}

function getWork(id) {
  return getWorks(true).find(item => item.id === id)
}

function publishTask(id, title) {
  const task = getTask(id)
  if (!task || task.status !== 'success') return null
  const works = getWorks(true)
  const existing = works.find(item => item.taskId === id)
  if (existing) return existing
  const user = getUser()
  const work = {
    id: `work-${Date.now()}`,
    taskId: id,
    title: title || `${task.templateName}作品`,
    author: user ? user.nickName : 'StyleLab 用户',
    tone: task.tone,
    icon: task.icon,
    likes: 0,
    liked: false,
    templateId: task.templateId,
    template: task.templateName,
    strength: task.strength,
    strengthLabel: task.strengthLabel,
    mode: task.mode,
    contentImage: task.contentImage,
    resultImage: task.contentImage,
    reviewStatus: 'pending',
    publicationStatus: 'pending',
    submittedAt: Date.now(),
    createdAt: Date.now(),
    source: 'user'
  }
  works.unshift(work)
  wx.setStorageSync(KEYS.works, works)
  patchTask(id, { publicationStatus: 'pending', workId: work.id })
  return work
}

function simulateApproveWork(id) {
  const works = getWorks(true)
  const index = works.findIndex(item => item.id === id)
  if (index < 0) return null
  works[index] = { ...works[index], reviewStatus: 'approved', reviewedAt: Date.now() }
  wx.setStorageSync(KEYS.works, works)
  if (works[index].taskId) patchTask(works[index].taskId, { publicationStatus: 'approved' })
  return works[index]
}

function toggleLike(id) {
  const works = getWorks(true)
  const index = works.findIndex(item => item.id === id)
  if (index < 0) return null
  const liked = !works[index].liked
  works[index] = { ...works[index], liked, likes: Math.max(0, works[index].likes + (liked ? 1 : -1)) }
  wx.setStorageSync(KEYS.works, works)
  return works[index]
}

function getUser() {
  return wx.getStorageSync(KEYS.user) || null
}

function mockLogin(profile = {}) {
  const existing = getUser()
  if (existing) {
    if (!wx.getStorageSync(KEYS.userIdentity)) wx.setStorageSync(KEYS.userIdentity, existing.id)
    const user = { ...existing, ...profile }
    wx.setStorageSync(KEYS.user, user)
    return user
  }
  let identity = wx.getStorageSync(KEYS.userIdentity)
  if (!identity) {
    identity = `user-${Date.now()}`
    wx.setStorageSync(KEYS.userIdentity, identity)
  }
  const user = {
    id: identity,
    nickName: profile.nickName || 'StyleLab 用户',
    avatarText: (profile.nickName || 'S').slice(0, 1),
    avatarUrl: profile.avatarUrl || '',
    loginAt: Date.now(),
    sessionToken: `mock-session-${Date.now()}`
  }
  wx.setStorageSync(KEYS.user, user)
  return user
}

function updateUserProfile(profile) {
  const user = getUser()
  if (!user) return null
  const updated = { ...user, ...profile, avatarText: (profile.nickName || user.nickName || 'S').slice(0, 1) }
  wx.setStorageSync(KEYS.user, updated)
  return updated
}

function logout() {
  wx.removeStorageSync(KEYS.user)
}

module.exports = {
  ensureStorage,
  settleTasks,
  getTasks,
  getTask,
  createTask,
  patchTask,
  retryTask,
  deleteTask,
  toggleFavorite,
  getWorks,
  getWork,
  publishTask,
  simulateApproveWork,
  toggleLike,
  getUser,
  mockLogin,
  updateUserProfile,
  logout
}
