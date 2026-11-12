Page({
  startCustom() {
    wx.setStorageSync('stylelab_create_mode', 'custom')
    wx.switchTab({ url: '/pages/create/create' })
  }
})
