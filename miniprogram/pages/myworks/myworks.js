const mockService = require('../../utils/mock-service')

const STATUS = {
  pending: { label: '待审核', note: '管理员审核后才会在社区展示' },
  approved: { label: '已发布', note: '作品正在社区公开展示' },
  rejected: { label: '未通过', note: '可修改后重新提交审核' },
  offline: { label: '已下架', note: '管理员已停止公开该作品' },
  withdrawn: { label: '已撤回', note: '作品仅自己可见' }
}

Page({
  data: {
    works: [],
    allWorks: [],
    loggedIn: true,
    filter: 'all',
    filters: [
      { id: 'all', name: '全部' },
      { id: 'pending', name: '待审核' },
      { id: 'approved', name: '已发布' },
      { id: 'rejected', name: '未通过' }
    ]
  },

  onShow() {
    this.loadWorks()
  },

  loadWorks() {
    const loggedIn = Boolean(mockService.getUser())
    const allWorks = loggedIn ? mockService.getUserWorks().map(item => ({
      ...item,
      statusLabel: (STATUS[item.reviewStatus] || STATUS.pending).label,
      statusNote: (STATUS[item.reviewStatus] || STATUS.pending).note
    })) : []
    const works = this.data.filter === 'all' ? allWorks : allWorks.filter(item => item.reviewStatus === this.data.filter)
    this.setData({ loggedIn, allWorks, works })
  },

  chooseFilter(e) {
    this.setData({ filter: e.currentTarget.dataset.id }, () => this.loadWorks())
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login?from=myworks' })
  },

  openWork(e) {
    wx.navigateTo({ url: `/pages/work/detail?id=${e.currentTarget.dataset.id}` })
  },

  withdrawWork(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '撤回公开作品',
      content: '撤回后作品不会在社区展示，之后仍可重新提交审核。',
      success: result => {
        if (!result.confirm) return
        if (mockService.withdrawWork(id)) {
          this.loadWorks()
          wx.showToast({ title: '已撤回', icon: 'success' })
        }
      }
    })
  },

  resubmitWork(e) {
    if (mockService.resubmitWork(e.currentTarget.dataset.id)) {
      this.loadWorks()
      wx.showToast({ title: '已重新提交', icon: 'success' })
    }
  },

  deleteWork(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '删除作品记录',
      content: '删除后不可恢复，但不会删除原生成任务。',
      confirmColor: '#b04d54',
      success: result => {
        if (!result.confirm) return
        if (mockService.deleteWork(id)) {
          this.loadWorks()
          wx.showToast({ title: '已删除', icon: 'success' })
        }
      }
    })
  }
})
