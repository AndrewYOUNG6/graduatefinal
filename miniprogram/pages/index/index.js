const app = getApp(), api = require('../../utils/api-service')
Page({
  data: { templates: [], recentTask: null, templateError: '', taskError: '' },
  async onShow() { let templateError = ''; if (!app.globalData.templates.length) { try { await app.loadTemplates() } catch (error) { templateError = error.message || '模板加载失败，请下拉重试' } } let tasks = [], taskError = ''; if (api.getUser()) { try { tasks = await api.getTasks() } catch (error) { taskError = error.message || '最近任务读取失败' } } this.setData({ templates: app.globalData.templates, recentTask: tasks[0] || null, templateError, taskError }) },
  retryTemplates() { app.loadTemplates().then(() => this.setData({ templates: app.globalData.templates, templateError: '' })).catch(error => this.setData({ templateError: error.message || '模板加载失败，请重试' })) },
  startCreate() { wx.switchTab({ url: '/pages/create/create' }) }, openTemplateList() { wx.navigateTo({ url: '/pages/template/list' }) }, chooseTemplate(e) { wx.navigateTo({ url: `/pages/template/detail?id=${e.currentTarget.dataset.id}` }) }, openTask() { const task = this.data.recentTask; if (task) wx.navigateTo({ url: task.status === 'success' ? `/pages/result/result?id=${task.id}` : `/pages/task/task?id=${task.id}` }) }, openHistory() { wx.navigateTo({ url: api.getUser() ? '/pages/history/history' : '/pages/login/login?from=profile' }) }
})
