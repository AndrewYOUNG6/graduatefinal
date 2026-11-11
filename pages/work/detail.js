const mockService = require('../../utils/mock-service')

Page({
  data: { work: {} },
  onLoad(options) { this.setData({ id: options.id }) },
  onShow() { const work = mockService.getWork(this.data.id); if (work) this.setData({ work }) },
  toggleLike() { const work = mockService.toggleLike(this.data.id); if (work) this.setData({ work }) },
  useTemplate() {
    if (this.data.work.mode === 'custom') return wx.showToast({ title: '私人风格不可复用', icon: 'none' })
    wx.setStorageSync('stylelab_selected_template', this.data.work.templateId)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
