const assert = require('assert')

const memory = new Map()
global.wx = {
  getStorageSync(key) { return memory.get(key) },
  setStorageSync(key, value) { memory.set(key, JSON.parse(JSON.stringify(value))) },
  removeStorageSync(key) { memory.delete(key) }
}

const service = require('../utils/mock-service')

service.ensureStorage()
assert.strictEqual(service.getTasks().length, 0)
assert.strictEqual(service.getWorks().length, 4)

const user = service.mockLogin()
assert.ok(user.id.startsWith('user-'))
assert.ok(user.sessionToken.startsWith('mock-session-'))
const profiledUser = service.updateUserProfile({ nickName: '测试用户', avatarUrl: 'mock-avatar.png' })
assert.strictEqual(profiledUser.nickName, '测试用户')
assert.strictEqual(profiledUser.avatarText, '测')
assert.strictEqual(service.getUser().avatarUrl, 'mock-avatar.png')
service.logout()
const reloggedUser = service.mockLogin()
assert.strictEqual(reloggedUser.id, user.id)

const task = service.createTask({
  clientRequestId: 'request-fixed-1',
  mode: 'template',
  modeLabel: '官方模板',
  templateId: 'oil',
  templateName: '经典油画',
  tone: 'amber',
  icon: 'O',
  strength: 'medium',
  strengthLabel: '均衡',
  paramSnapshot: { templateVersion: '1.1', strength: 'medium', parameters: {} },
  simulateFailure: false
})
assert.strictEqual(service.getTask(task.id).status, 'waiting')
const duplicateTask = service.createTask({ clientRequestId: 'request-fixed-1' })
assert.strictEqual(duplicateTask.id, task.id)

service.patchTask(task.id, { startedAt: Date.now() - 10000, contentImage: 'mock-result.png' })
const successfulTask = service.getTask(task.id)
assert.strictEqual(successfulTask.status, 'success')
assert.strictEqual(successfulTask.resultImage, 'mock-result.png')
assert.ok(successfulTask.durationMs >= 10000)

const favorite = service.toggleFavorite(task.id)
assert.strictEqual(favorite.favorite, true)

const work = service.publishTask(task.id, '测试作品')
assert.strictEqual(work.reviewStatus, 'pending')
assert.ok(!service.getWorks().some(item => item.id === work.id))
service.simulateApproveWork(work.id)
assert.ok(service.getWorks().some(item => item.id === work.id))

const liked = service.toggleLike(work.id)
assert.strictEqual(liked.liked, true)
assert.ok(service.queryWorks({ keyword: '测试作品' }).items.some(item => item.id === work.id))
assert.strictEqual(service.incrementWorkView(work.id).views, 1)
assert.strictEqual(service.withdrawWork(work.id).reviewStatus, 'withdrawn')
assert.ok(!service.getWorks().some(item => item.id === work.id))
assert.strictEqual(service.resubmitWork(work.id).reviewStatus, 'pending')
assert.strictEqual(service.reviewWork(work.id, 'rejected', '图片内容不清晰').reviewReason, '图片内容不清晰')
assert.strictEqual(service.resubmitWork(work.id).reviewStatus, 'pending')
assert.strictEqual(service.reviewWork(work.id, 'approved').publicationStatus, 'published')
assert.strictEqual(service.getComments('seed-1').length, 2)
const comment = service.addComment(work.id, '这幅作品的色彩很舒服')
assert.strictEqual(comment.authorId, reloggedUser.id)
assert.strictEqual(service.getComments(work.id).length, 1)
assert.strictEqual(service.deleteComment('comment-seed-1'), false)
assert.strictEqual(service.deleteComment(comment.id), true)
assert.strictEqual(service.getComments(work.id).length, 0)

const failed = service.createTask({
  mode: 'custom',
  modeLabel: '自定义风格',
  templateId: 'custom',
  templateName: '自定义风格',
  tone: 'rose',
  icon: '+',
  strength: 'strong',
  strengthLabel: '浓郁',
  paramSnapshot: { templateVersion: 'default-1.0', strength: 'strong', parameters: {} },
  simulateFailure: true
})
service.patchTask(failed.id, { startedAt: Date.now() - 10000 })
assert.strictEqual(service.getTask(failed.id).status, 'failed')
const retry = service.retryTask(failed.id)
assert.strictEqual(retry.retryOf, failed.id)
assert.strictEqual(retry.simulateFailure, false)

service.deleteTask(task.id)
assert.strictEqual(service.getTask(task.id), undefined)
assert.strictEqual(service.getWork(work.id), undefined)

console.log('mock-service tests passed')
