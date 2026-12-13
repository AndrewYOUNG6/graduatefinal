const app = getApp()

Page({
  data: { template: {}, strength: 'medium', loading: true, loadError: '' },
  async onLoad(options) {
    this.templateId = options.id
    await this.loadTemplate()
  },
  async loadTemplate() { this.setData({ loading: true, loadError: '' }); try { if (!app.globalData.templates.length) await app.loadTemplates(); const template = app.globalData.templates.find(item => item.id === this.templateId); if (!template) throw new Error('模板不存在或已停用'); this.setData({ template }) } catch (error) { this.setData({ loadError: error.message || '模板详情加载失败' }) } finally { this.setData({ loading: false }) } },
  selectStrength(e) { this.setData({ strength: e.currentTarget.dataset.strength }) },
  useTemplate() {
    wx.setStorageSync('stylelab_selected_template', this.data.template.id)
    wx.setStorageSync('stylelab_selected_strength', this.data.strength)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
