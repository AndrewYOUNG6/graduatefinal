const mockService = require('../../utils/mock-service')

Page({
  data: {
    tasks: [], visibleTasks: [], filter: 'all', currentPage: 1, pageSize: 6, total: 0, hasMore: false,
    filters: [
      { id: 'all', label: '全部' },
      { id: 'active', label: '进行中' },
      { id: 'success', label: '已完成' },
      { id: 'failed', label: '失败' },
      { id: 'favorite', label: '收藏' }
    ]
  },

  onLoad(options) {
    const allowed = this.data.filters.some(item => item.id === options.filter)
    if (allowed) this.setData({ filter: options.filter })
  },

  onShow() { this.setData({ tasks: mockService.getTasks(), currentPage: 1 }, () => this.applyFilter()) },

  applyFilter() {
    const { tasks, filter, currentPage, pageSize } = this.data
    const filtered = filter === 'all'
      ? tasks
      : filter === 'active'
        ? tasks.filter(item => ['waiting', 'processing'].includes(item.status))
        : filter === 'favorite'
          ? tasks.filter(item => item.favorite)
          : tasks.filter(item => item.status === filter)
    const visibleTasks = filtered.slice(0, currentPage * pageSize)
    this.setData({ visibleTasks, total: filtered.length, hasMore: visibleTasks.length < filtered.length })
  },

  setFilter(e) { this.setData({ filter: e.currentTarget.dataset.id, currentPage: 1 }, () => this.applyFilter()) },
  loadMore() { this.setData({ currentPage: this.data.currentPage + 1 }, () => this.applyFilter()) },

  openTask(e) {
    const task = this.data.tasks.find(item => item.id === e.currentTarget.dataset.id)
    if (!task) return wx.showToast({ title: '任务不存在', icon: 'none' })
    wx.navigateTo({ url: task.status === 'success' ? `/pages/result/result?id=${task.id}` : `/pages/task/task?id=${task.id}` })
  },

  deleteTask(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '删除记录',
      content: '确认删除这条生成记录吗？相关公开作品也会一并删除。',
      confirmColor: '#B34D49',
      success: res => {
        if (!res.confirm) return
        mockService.deleteTask(id)
        this.setData({ tasks: mockService.getTasks(), currentPage: 1 }, () => this.applyFilter())
      }
    })
  },

  startCreate() { wx.switchTab({ url: '/pages/create/create' }) }
})
