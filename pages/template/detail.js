const app = getApp()

Page({
  data: { template: {} },
  onLoad(options) {
    const template = app.globalData.templates.find(item => item.id === options.id)
    if (template) this.setData({ template })
  },
  useTemplate() {
    wx.setStorageSync('stylelab_selected_template', this.data.template.id)
    wx.switchTab({ url: '/pages/create/create' })
  }
})
