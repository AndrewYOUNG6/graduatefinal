const app = getApp(), api = require('../../utils/api-service')
Page({
  data: { templates: [], recentTask: null },
  async onShow() { if (!app.globalData.templates.length) await app.loadTemplates(); let tasks = []; if (api.getUser()) { try { tasks = await api.getTasks() } catch (error) { console.warn(error) } } this.setData({ templates: app.globalData.templates, recentTask: tasks[0] || null }) },
  startCreate() { wx.switchTab({ url: '/pages/create/create' }) }, openTemplateList() { wx.navigateTo({ url: '/pages/template/list' }) }, chooseTemplate(e) { wx.navigateTo({ url: `/pages/template/detail?id=${e.currentTarget.dataset.id}` }) }, openTask() { const task = this.data.recentTask; if (task) wx.navigateTo({ url: task.status === 'success' ? `/pages/result/result?id=${task.id}` : `/pages/task/task?id=${task.id}` }) }, openHistory() { wx.navigateTo({ url: api.getUser() ? '/pages/history/history' : '/pages/login/login?from=profile' }) }
})
