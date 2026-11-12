const mockService = require('../../utils/mock-service')
const app = getApp()

Page({
  data: { work: {} },
  onLoad(options) { this.setData({ id: options.id }) },
  onShow() { const work = mockService.getWork(this.data.id); if (work) this.setData({ work }); else wx.showModal({ title: '作品不存在', content: '作品可能已下架或删除。', showCancel: false, success: () => wx.navigateBack() }) },
  toggleLike() { if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=community' }); const work = mockService.toggleLike(this.data.id); if (work) this.setData({ work }) },
  useTemplate() {
    if (this.data.work.mode === 'custom') return wx.showToast({ title: '私人风格不可复用', icon: 'none' })
    const template = app.globalData.templates.find(item => item.id === this.data.work.templateId)
    if (!template || !template.enabled || !template.complete) return wx.showToast({ title: '该模板暂不可用', icon: 'none' })
    wx.setStorageSync('stylelab_selected_template', template.id)
    wx.setStorageSync('stylelab_selected_strength', this.data.work.strength)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
