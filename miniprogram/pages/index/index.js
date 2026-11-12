// index.js
const app = getApp()
const mockService = require('../../utils/mock-service')

Page({
  data: {
    templates: [],
    recentTask: null
  },

  onShow() {
    const tasks = mockService.getTasks()
    this.setData({ templates: app.globalData.templates.filter(item => item.enabled && item.complete), recentTask: tasks.length ? tasks[0] : null })
  },
  startCreate() { wx.switchTab({ url: '/pages/create/create' }) },
  openTemplateList() { wx.navigateTo({ url: '/pages/template/list' }) },
  chooseTemplate(e) {
    wx.navigateTo({ url: `/pages/template/detail?id=${e.currentTarget.dataset.id}` })
  },
  openTask() {
    const task = this.data.recentTask
    if (!task) return
    wx.navigateTo({ url: task.status === 'success' ? `/pages/result/result?id=${task.id}` : `/pages/task/task?id=${task.id}` })
  },
  openHistory() { wx.navigateTo({ url: '/pages/history/history' }) }
})
