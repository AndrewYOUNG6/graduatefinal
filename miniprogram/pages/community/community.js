const mockService = require('../../utils/mock-service')
const app = getApp()

const PAGE_SIZE = 6

function formatDate(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

Page({
  data: {
    works: [],
    filters: [{ id: 'all', name: '全部' }],
    filter: 'all',
    sorts: [{ id: 'latest', name: '最新' }, { id: 'hot', name: '热门' }],
    sort: 'latest',
    keyword: '',
    page: 1,
    total: 0,
    hasMore: false,
    loading: true,
    refreshing: false
  },

  onLoad() {
    const filters = app.globalData.templates
      .filter(item => item.enabled && item.complete)
      .map(item => ({ id: item.id, name: item.name }))
    this.setData({ filters: [{ id: 'all', name: '全部' }, ...filters] })
  },

  onShow() {
    this.loadWorks(true)
  },

  onUnload() {
    if (this.searchTimer) clearTimeout(this.searchTimer)
  },

  loadWorks(reset = false) {
    const page = reset ? 1 : this.data.page
    this.setData({ loading: true })
    const result = mockService.queryWorks({
      keyword: this.data.keyword,
      templateId: this.data.filter,
      sort: this.data.sort,
      page,
      pageSize: PAGE_SIZE
    })
    const works = result.items.map(item => ({ ...item, displayDate: formatDate(item.createdAt) }))
    this.setData({ works, page, total: result.total, hasMore: result.hasMore, loading: false, refreshing: false })
  },

  onSearch(e) {
    this.setData({ keyword: e.detail.value })
    if (this.searchTimer) clearTimeout(this.searchTimer)
    this.searchTimer = setTimeout(() => this.loadWorks(true), 250)
  },

  clearSearch() {
    this.setData({ keyword: '' }, () => this.loadWorks(true))
  },

  chooseFilter(e) {
    const filter = e.currentTarget.dataset.id
    if (filter !== this.data.filter) this.setData({ filter }, () => this.loadWorks(true))
  },

  chooseSort(e) {
    const sort = e.currentTarget.dataset.id
    if (sort !== this.data.sort) this.setData({ sort }, () => this.loadWorks(true))
  },

  loadMore() {
    if (this.data.loading || !this.data.hasMore) return
    this.setData({ page: this.data.page + 1 }, () => this.loadWorks())
  },

  refresh() {
    this.setData({ refreshing: true }, () => this.loadWorks(true))
  },

  openWork(e) {
    wx.navigateTo({ url: `/pages/work/detail?id=${e.currentTarget.dataset.id}` })
  },

  toggleLike(e) {
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=community' })
    if (mockService.toggleLike(e.currentTarget.dataset.id)) this.loadWorks(true)
  },

  useTemplate(e) {
    const template = app.globalData.templates.find(item => item.id === e.currentTarget.dataset.template)
    if (!template || !template.enabled || !template.complete) return wx.showToast({ title: '该模板暂不可用', icon: 'none' })
    wx.setStorageSync('stylelab_selected_template', template.id)
    wx.setStorageSync('stylelab_selected_strength', e.currentTarget.dataset.strength || 'medium')
    wx.switchTab({ url: '/pages/create/create' })
  },

  onShareAppMessage() {
    return { title: 'StyleLab 灵感社区', path: '/pages/community/community' }
  }
})
