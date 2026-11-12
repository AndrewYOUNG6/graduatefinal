const mockService = require('../../utils/mock-service')

Page({
  data: { works: [] },
  onShow() { this.loadWorks() },
  loadWorks() { this.setData({ works: mockService.getWorks(true).filter(item => item.source === 'user') }) },
  openWork(e) { wx.navigateTo({ url: `/pages/work/detail?id=${e.currentTarget.dataset.id}` }) },
  simulateApprove(e) { mockService.simulateApproveWork(e.currentTarget.dataset.id); this.loadWorks(); wx.showToast({ title: '模拟审核通过', icon: 'success' }) }
})
