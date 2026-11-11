const mockService = require('../../utils/mock-service')

Page({
  data: { id: '', task: {}, progress: 8, stageText: '正在准备图片' },
  onLoad(options) { this.setData({ id: options.id }); this.loadTask() },
  onShow() { if (this.data.id) this.startMockProgress() },
  onHide() { this.stopTimer() }, onUnload() { this.stopTimer() },
  loadTask() {
    const task = mockService.getTask(this.data.id)
    if (!task) return wx.showToast({ title: '任务不存在', icon: 'none' })
    if (task.status === 'success') return wx.redirectTo({ url: `/pages/result/result?id=${task.id}` })
    if (task.status === 'failed') { this.stopTimer(); this.setData({ task, progress: task.progress || 72, stageText: task.errorMessage }); return }
    this.setData({ task, progress: task.progress || 8 })
  },
  startMockProgress() {
    this.stopTimer()
    this.timer = setInterval(() => {
      const task = mockService.getTask(this.data.id)
      if (!task) return this.stopTimer()
      if (task.status === 'success') return this.completeTask(task)
      if (task.status === 'failed') { this.stopTimer(); this.setData({ task, progress: task.progress, stageText: task.errorMessage }); return }
      const stageText = task.progress < 30 ? '正在分析图片结构' : task.progress < 68 ? '正在注入风格特征' : '正在细化画面质感'
      this.setData({ task, progress: task.progress, stageText })
    }, 650)
  },
  stopTimer() { if (this.timer) { clearInterval(this.timer); this.timer = null } },
  completeTask(task) { this.stopTimer(); this.setData({ task, progress: 100, stageText: '作品生成完成' }); setTimeout(() => wx.redirectTo({ url: `/pages/result/result?id=${this.data.id}` }), 350) },
  retry() { const task = mockService.retryTask(this.data.id); if (task) wx.redirectTo({ url: `/pages/task/task?id=${task.id}` }) },
  goHome() { wx.switchTab({ url: '/pages/index/index' }) }
})
