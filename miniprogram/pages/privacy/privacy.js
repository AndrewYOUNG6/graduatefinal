const mockService = require('../../utils/mock-service')

Page({
  clearPrivateData() {
    wx.showModal({
      title: '清空本地创作数据',
      content: '将删除全部生成任务、收藏和个人发布记录，操作无法恢复。',
      confirmColor: '#B34D49',
      success: res => {
        if (!res.confirm) return
        wx.setStorageSync('stylelab_tasks', [])
        wx.setStorageSync('stylelab_works', mockService.getWorks(true).filter(item => item.source === 'seed'))
        wx.showToast({ title: '已清空', icon: 'success' })
      }
    })
  }
})
