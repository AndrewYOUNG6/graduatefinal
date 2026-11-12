const mockService = require('../../utils/mock-service')

Page({
  data: { taskCount: 0, successCount: 0, workCount: 0, user: null },
  onShow() { const user = mockService.getUser(); const tasks = user ? mockService.getTasks() : []; const works = user ? mockService.getWorks(true).filter(item => item.source === 'user') : []; this.setData({ taskCount: tasks.length, successCount: tasks.filter(item => item.status === 'success').length, workCount: works.length, user }) },
  login() { wx.navigateTo({ url: '/pages/login/login?from=profile' }) },
  logout() { wx.showModal({ title: '退出登录', content: '本地创作记录不会被删除，下次登录仍会识别同一用户。', success: res => { if (res.confirm) { mockService.logout(); this.setData({ user: null, taskCount: 0, successCount: 0, workCount: 0 }) } } }) },
  openHistory() { wx.navigateTo({ url: mockService.getUser() ? '/pages/history/history' : '/pages/login/login?from=profile' }) },
  openFavorites() { wx.navigateTo({ url: mockService.getUser() ? '/pages/history/history?filter=favorite' : '/pages/login/login?from=profile' }) },
  openMyWorks() { wx.navigateTo({ url: mockService.getUser() ? '/pages/myworks/myworks' : '/pages/login/login?from=profile' }) },
  openPrivacy() { wx.navigateTo({ url: '/pages/privacy/privacy' }) },
  showAbout() { wx.showModal({ title: '关于 StyleLab', content: '基于扩散模型的图像风格迁移微信小程序雏形。当前生成流程使用本地模拟数据。', showCancel: false }) }
})
