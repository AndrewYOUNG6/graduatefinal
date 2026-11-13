const app = getApp()

Page({
  data: { template: {}, strength: 'medium' },
  async onLoad(options) {
    if (!app.globalData.templates.length) await app.loadTemplates()
    const template = app.globalData.templates.find(item => item.id === options.id)
    if (template) this.setData({ template })
  },
  selectStrength(e) { this.setData({ strength: e.currentTarget.dataset.strength }) },
  useTemplate() {
    wx.setStorageSync('stylelab_selected_template', this.data.template.id)
    wx.setStorageSync('stylelab_selected_strength', this.data.strength)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
