const KEYS = {
  tasks: 'stylelab_tasks',
  works: 'stylelab_works',
  comments: 'stylelab_comments',
  user: 'stylelab_user',
  userIdentity: 'stylelab_user_identity'
}

const seedWorks = [
  { id: 'seed-1', title: '雨后的旧街', description: '暖色灯光落在雨后的石板路上。', author: '林间风', authorId: 'seed-user-1', tone: 'amber', icon: '雨', likes: 128, liked: false, views: 632, templateId: 'oil', template: '经典油画', strength: 'medium', strengthLabel: '均衡', reviewStatus: 'approved', publicationStatus: 'published', createdAt: 1793822400000, reviewedAt: 1793826000000, source: 'seed' },
  { id: 'seed-2', title: '山色有无中', description: '用留白和墨色表现远山层次。', author: '一页山水', authorId: 'seed-user-2', tone: 'ink', icon: '山', likes: 96, liked: false, views: 487, templateId: 'ink', template: '东方水墨', strength: 'weak', strengthLabel: '轻柔', reviewStatus: 'approved', publicationStatus: 'published', createdAt: 1793736000000, reviewedAt: 1793739600000, source: 'seed' },
  { id: 'seed-3', title: '午后的风', description: '把日常照片变成清透明快的动漫画面。', author: '柚子汽水', authorId: 'seed-user-3', tone: 'sky', icon: '✦', likes: 74, liked: false, views: 359, templateId: 'anime', template: '清新动漫', strength: 'strong', strengthLabel: '浓郁', reviewStatus: 'approved', publicationStatus: 'published', createdAt: 1793649600000, reviewedAt: 1793653200000, source: 'seed' },
  { id: 'seed-4', title: '花园来信', description: '轻柔水彩叠色保留花朵的自然轮廓。', author: '小满', authorId: 'seed-user-4', tone: 'rose', icon: '花', likes: 53, liked: false, views: 218, templateId: 'watercolor', template: '柔和水彩', strength: 'medium', strengthLabel: '均衡', reviewStatus: 'approved', publicationStatus: 'published', createdAt: 1793563200000, reviewedAt: 1793566800000, source: 'seed' }
]

const seedComments = [
  { id: 'comment-seed-1', workId: 'seed-1', authorId: 'seed-commenter-1', author: '白桃汽水', avatarText: '白', content: '雨后的光影很有电影感。', createdAt: 1793827800000 },
  { id: 'comment-seed-2', workId: 'seed-1', authorId: 'seed-commenter-2', author: '远山', avatarText: '远', content: '暖色调和石板路特别搭。', createdAt: 1793828400000 },
  { id: 'comment-seed-3', workId: 'seed-2', authorId: 'seed-commenter-3', author: '纸上青山', avatarText: '纸', content: '留白处理得很好，想试试同款。', createdAt: 1793741400000 }
]

function ensureStorage() {
  if (!wx.getStorageSync(KEYS.tasks)) wx.setStorageSync(KEYS.tasks, [])
  if (!wx.getStorageSync(KEYS.works)) wx.setStorageSync(KEYS.works, seedWorks)
  if (!wx.getStorageSync(KEYS.comments)) wx.setStorageSync(KEYS.comments, seedComments)
  const works = wx.getStorageSync(KEYS.works) || []
  let worksChanged = false
  works.forEach((work, index) => {
    if (!work.createdAt) { work.createdAt = Date.now() - index * 86400000; worksChanged = true }
    if (!work.publicationStatus) { work.publicationStatus = work.reviewStatus === 'approved' ? 'published' : 'pending'; worksChanged = true }
    if (typeof work.views !== 'number') { work.views = 0; worksChanged = true }
    if (typeof work.description !== 'string') { work.description = ''; worksChanged = true }
  })
  if (worksChanged) wx.setStorageSync(KEYS.works, works)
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
  const removedWorkIds = (wx.getStorageSync(KEYS.works) || []).filter(item => item.taskId === id).map(item => item.id)
  const tasks = (wx.getStorageSync(KEYS.tasks) || []).filter(item => item.id !== id)
  const works = (wx.getStorageSync(KEYS.works) || []).filter(item => item.taskId !== id)
  const comments = (wx.getStorageSync(KEYS.comments) || []).filter(item => !removedWorkIds.includes(item.workId))
  wx.setStorageSync(KEYS.tasks, tasks)
  wx.setStorageSync(KEYS.works, works)
  wx.setStorageSync(KEYS.comments, comments)
}

function toggleFavorite(id) {
  const task = getTask(id)
  return task ? patchTask(id, { favorite: !task.favorite }) : null
}

function getWorks(includePending = false) {
  ensureStorage()
  const works = wx.getStorageSync(KEYS.works) || []
  return includePending ? works : works.filter(item => item.reviewStatus === 'approved' && item.publicationStatus === 'published')
}

function queryWorks(options = {}) {
  const keyword = String(options.keyword || '').trim().toLowerCase()
  const templateId = options.templateId || 'all'
  const sort = options.sort || 'latest'
  const page = Math.max(1, Number(options.page) || 1)
  const pageSize = Math.max(1, Number(options.pageSize) || 6)
  let works = getWorks().filter(item => {
    const matchesTemplate = templateId === 'all' || item.templateId === templateId
    const searchable = `${item.title} ${item.author} ${item.template} ${item.description || ''}`.toLowerCase()
    return matchesTemplate && (!keyword || searchable.includes(keyword))
  })
  works = works.sort((a, b) => sort === 'hot' ? (b.likes - a.likes || b.createdAt - a.createdAt) : b.createdAt - a.createdAt)
  const total = works.length
  const comments = wx.getStorageSync(KEYS.comments) || []
  const items = works.slice(0, page * pageSize).map(work => ({ ...work, commentCount: comments.filter(comment => comment.workId === work.id).length }))
  return { items, total, page, pageSize, hasMore: items.length < total }
}

function getUserWorks() {
  const user = getUser()
  return getWorks(true)
    .filter(item => item.source === 'user' && (!item.ownerId || (user && item.ownerId === user.id)))
    .sort((a, b) => b.createdAt - a.createdAt)
}

function getWork(id) {
  const work = getWorks(true).find(item => item.id === id)
  if (!work) return undefined
  if (work.reviewStatus === 'approved' && work.publicationStatus === 'published') return work
  const user = getUser()
  return work.source === 'user' && user && (!work.ownerId || work.ownerId === user.id) ? work : null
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
    description: '',
    author: user ? user.nickName : 'StyleLab 用户',
    ownerId: user ? user.id : '',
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
    resultImage: task.resultImage || task.contentImage,
    views: 0,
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

function deleteWork(id) {
  const works = getWorks(true)
  const work = works.find(item => item.id === id)
  const user = getUser()
  if (!work || work.source !== 'user' || !user || (work.ownerId && work.ownerId !== user.id)) return false
  wx.setStorageSync(KEYS.works, works.filter(item => item.id !== id))
  wx.setStorageSync(KEYS.comments, (wx.getStorageSync(KEYS.comments) || []).filter(item => item.workId !== id))
  if (work.taskId) patchTask(work.taskId, { publicationStatus: 'private', workId: '' })
  return true
}

function getComments(workId) {
  ensureStorage()
  return (wx.getStorageSync(KEYS.comments) || [])
    .filter(item => item.workId === workId)
    .sort((a, b) => a.createdAt - b.createdAt)
}

function addComment(workId, content) {
  const user = getUser()
  const work = getWorks().find(item => item.id === workId)
  const normalized = String(content || '').trim().slice(0, 200)
  if (!user || !work || !normalized) return null
  const comments = wx.getStorageSync(KEYS.comments) || []
  const comment = {
    id: `comment-${Date.now()}-${Math.floor(Math.random() * 1000)}`,
    workId,
    authorId: user.id,
    author: user.nickName || 'StyleLab 用户',
    avatarText: (user.nickName || 'S').slice(0, 1),
    content: normalized,
    createdAt: Date.now()
  }
  comments.push(comment)
  wx.setStorageSync(KEYS.comments, comments)
  return comment
}

function deleteComment(id) {
  const user = getUser()
  const comments = wx.getStorageSync(KEYS.comments) || []
  const comment = comments.find(item => item.id === id)
  if (!user || !comment || comment.authorId !== user.id) return false
  wx.setStorageSync(KEYS.comments, comments.filter(item => item.id !== id))
  return true
}

function resubmitWork(id) {
  const works = getWorks(true)
  const user = getUser()
  const index = works.findIndex(item => item.id === id && item.source === 'user' && user && (!item.ownerId || item.ownerId === user.id))
  if (index < 0 || !['rejected', 'withdrawn', 'offline'].includes(works[index].reviewStatus)) return null
  works[index] = { ...works[index], reviewStatus: 'pending', publicationStatus: 'pending', reviewReason: '', submittedAt: Date.now() }
  wx.setStorageSync(KEYS.works, works)
  if (works[index].taskId) patchTask(works[index].taskId, { publicationStatus: 'pending' })
  return works[index]
}

function withdrawWork(id) {
  const works = getWorks(true)
  const user = getUser()
  const index = works.findIndex(item => item.id === id && item.source === 'user' && user && (!item.ownerId || item.ownerId === user.id))
  if (index < 0 || !['pending', 'approved'].includes(works[index].reviewStatus)) return null
  works[index] = { ...works[index], reviewStatus: 'withdrawn', publicationStatus: 'withdrawn', reviewedAt: Date.now() }
  wx.setStorageSync(KEYS.works, works)
  if (works[index].taskId) patchTask(works[index].taskId, { publicationStatus: 'withdrawn' })
  return works[index]
}

function incrementWorkView(id) {
  const works = getWorks(true)
  const index = works.findIndex(item => item.id === id)
  if (index < 0) return null
  works[index] = { ...works[index], views: (works[index].views || 0) + 1 }
  wx.setStorageSync(KEYS.works, works)
  return works[index]
}

function reviewWork(id, decision, reason = '') {
  const works = getWorks(true)
  const index = works.findIndex(item => item.id === id)
  if (index < 0 || !['approved', 'rejected', 'offline'].includes(decision)) return null
  const publicationStatus = decision === 'approved' ? 'published' : decision
  works[index] = {
    ...works[index],
    reviewStatus: decision,
    publicationStatus,
    reviewReason: reason,
    reviewedAt: Date.now()
  }
  wx.setStorageSync(KEYS.works, works)
  if (works[index].taskId) patchTask(works[index].taskId, { publicationStatus })
  return works[index]
}

function simulateApproveWork(id) {
  return reviewWork(id, 'approved')
}

function toggleLike(id) {
  const works = getWorks(true)
  const index = works.findIndex(item => item.id === id)
  if (index < 0 || works[index].reviewStatus !== 'approved' || works[index].publicationStatus !== 'published') return null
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
  queryWorks,
  getUserWorks,
  getWork,
  getComments,
  addComment,
  deleteComment,
  publishTask,
  deleteWork,
  resubmitWork,
  withdrawWork,
  incrementWorkView,
  reviewWork,
  simulateApproveWork,
  toggleLike,
  getUser,
  mockLogin,
  updateUserProfile,
  logout
}
