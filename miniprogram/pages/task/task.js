const api = require('../../utils/api-service')
const { formatTime } = require('../../utils/util')
Page({
  data: { id: '', task: {}, progress: 5, stageText: '正在准备图片', createdTime: '' },
  onLoad(options) { this.setData({ id: options.id }); this.loadTask() },
  onShow() { if (this.data.id) this.startProgress() }, onHide() { this.stopTimer() }, onUnload() { this.stopTimer() },
  async loadTask() {
    try { const task = await api.getTask(this.data.id); if (task.status === 'success') return wx.redirectTo({ url: `/pages/result/result?id=${task.id}` }); if (task.status === 'failed') this.stopTimer(); const stageText = task.status === 'failed' ? task.errorMessage : task.status === 'processing' ? '正在执行风格迁移' : '正在等待推理服务'; this.setData({ task, progress: task.progress || 5, stageText, createdTime: formatTime(new Date(task.createdAt)) }) }
    catch (error) { this.stopTimer(); wx.showModal({ title: '任务读取失败', content: error.message, showCancel: false, success: () => wx.navigateBack() }) }
  },
  startProgress() { this.stopTimer(); this.loadTask(); this.timer = setInterval(() => this.loadTask(), 1500) },
  stopTimer() { if (this.timer) { clearInterval(this.timer); this.timer = null } },
  async retry() { try { const task = await api.retryTask(this.data.id); wx.redirectTo({ url: `/pages/task/task?id=${task.id}` }) } catch (error) { wx.showToast({ title: error.message, icon: 'none' }) } },
  deleteTask() { wx.showModal({ title: '删除任务', content: '确认删除这条任务记录吗？', confirmColor: '#B34D49', success: async res => { if (res.confirm) { try { await api.deleteTask(this.data.id); wx.redirectTo({ url: '/pages/history/history' }) } catch (error) { wx.showToast({ title: error.message, icon: 'none' }) } } } }) },
  goHome() { wx.switchTab({ url: '/pages/index/index' }) }
})
