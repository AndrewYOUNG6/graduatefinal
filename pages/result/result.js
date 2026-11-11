const mockService = require('../../utils/mock-service')

Page({
  data: { id: '', task: {}, compare: 50, saved: false },
  onLoad(options) { this.setData({ id: options.id }) },
  onShow() {
    const task = mockService.getTask(this.data.id)
    if (task) this.setData({ task })
  },
  onCompare(e) { this.setData({ compare: e.detail.value }) },
  saveImage() {
    if (!this.data.task.contentImage) return
    wx.saveImageToPhotosAlbum({ filePath: this.data.task.contentImage, success: () => this.setData({ saved: true }), fail: () => wx.showToast({ title: '请允许保存到相册', icon: 'none' }) })
  },
  toggleFavorite() { const task = mockService.toggleFavorite(this.data.id); if (task) this.setData({ task }) },
  recreate() { wx.setStorageSync('stylelab_selected_template', this.data.task.templateId); wx.switchTab({ url: '/pages/create/create' }) },
  publish() {
    if (this.data.task.publicationStatus !== 'private') return wx.showToast({ title: '作品已提交审核', icon: 'none' })
    const work = mockService.publishTask(this.data.id)
    if (work) { this.setData({ 'task.publicationStatus': 'pending' }); wx.showToast({ title: '已提交审核', icon: 'success' }) }
  },
  deleteTask() {
    wx.showModal({ title: '删除生成记录', content: '删除后将同时移除对应的本地公开作品，且无法恢复。', confirmColor: '#B34D49', success: res => { if (res.confirm) { mockService.deleteTask(this.data.id); wx.redirectTo({ url: '/pages/history/history' }) } } })
  }
})
