const mockService = require('../../utils/mock-service')

Page({
  data: { works: [] },
  onShow() { this.setData({ works: mockService.getWorks() }) },
  openWork(e) { wx.navigateTo({ url: `/pages/work/detail?id=${e.currentTarget.dataset.id}` }) },
  toggleLike(e) { const work = mockService.toggleLike(e.currentTarget.dataset.id); if (work) this.setData({ works: mockService.getWorks() }) },
  useTemplate(e) { wx.setStorageSync('stylelab_selected_template', e.currentTarget.dataset.template); wx.switchTab({ url: '/pages/create/create' }) }
})
