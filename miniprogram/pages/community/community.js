const mockService = require('../../utils/mock-service')
const app = getApp()

Page({
  data: { works: [] },
  onShow() { this.setData({ works: mockService.getWorks() }) },
  openWork(e) { wx.navigateTo({ url: `/pages/work/detail?id=${e.currentTarget.dataset.id}` }) },
  toggleLike(e) {
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=community' })
    const work = mockService.toggleLike(e.currentTarget.dataset.id)
    if (work) this.setData({ works: mockService.getWorks() })
  },
  useTemplate(e) {
    const template = app.globalData.templates.find(item => item.id === e.currentTarget.dataset.template)
    if (!template || !template.enabled || !template.complete) return wx.showToast({ title: '该模板暂不可用', icon: 'none' })
    wx.setStorageSync('stylelab_selected_template', template.id)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
