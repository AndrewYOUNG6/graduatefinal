const app = getApp()

Page({
  data: {
    categories: ['全部'],
    category: '全部',
    templates: [],
    visibleTemplates: [],
    loading: true,
    loadError: ''
  },

  async onLoad() {
    await this.loadTemplates()
  },

  async loadTemplates() {
    this.setData({ loading: true, loadError: '' })
    try {
      if (!app.globalData.templates.length) await app.loadTemplates()
      const templates = app.globalData.templates.filter(item => item.enabled && item.complete)
      const categories = ['全部', ...new Set(templates.map(item => item.category))]
      this.setData({ templates, visibleTemplates: templates, categories })
    } catch (error) { this.setData({ loadError: error.message || '模板列表加载失败，请重试' }) }
    finally { this.setData({ loading: false }) }
  },

  chooseCategory(e) {
    const category = e.currentTarget.dataset.category
    const visibleTemplates = category === '全部'
      ? this.data.templates
      : this.data.templates.filter(item => item.category === category)
    this.setData({ category, visibleTemplates })
  },

  openTemplate(e) {
    wx.navigateTo({ url: `/pages/template/detail?id=${e.currentTarget.dataset.id}` })
  }
})
