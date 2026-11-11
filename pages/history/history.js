const mockService = require('../../utils/mock-service')

Page({
  data: { tasks: [], visibleTasks: [], filter: 'all', filters: [{ id: 'all', label: '全部' }, { id: 'active', label: '进行中' }, { id: 'success', label: '已完成' }, { id: 'failed', label: '失败' }, { id: 'favorite', label: '收藏' }] },
  onShow() { this.setData({ tasks: mockService.getTasks() }, () => this.applyFilter()) },
  applyFilter() {
    const { tasks, filter } = this.data
    const visibleTasks = filter === 'all' ? tasks : filter === 'active' ? tasks.filter(item => ['waiting', 'processing'].includes(item.status)) : filter === 'favorite' ? tasks.filter(item => item.favorite) : tasks.filter(item => item.status === filter)
    this.setData({ visibleTasks })
  },
  setFilter(e) { this.setData({ filter: e.currentTarget.dataset.id }, () => this.applyFilter()) },
  openTask(e) { const task = this.data.tasks.find(item => item.id === e.currentTarget.dataset.id); wx.navigateTo({ url: task.status === 'success' ? `/pages/result/result?id=${task.id}` : `/pages/task/task?id=${task.id}` }) },
  deleteTask(e) { const id = e.currentTarget.dataset.id; wx.showModal({ title: '删除记录', content: '确认删除这条生成记录吗？', confirmColor: '#B34D49', success: res => { if (res.confirm) { mockService.deleteTask(id); this.setData({ tasks: mockService.getTasks() }, () => this.applyFilter()) } } }) },
  startCreate() { wx.switchTab({ url: '/pages/create/create' }) }
})
