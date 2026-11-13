const api = require('../../utils/api-service')
Page({
  clearPrivateData() { wx.showModal({ title: '清除本地登录信息', content: '服务器中的任务和作品不会删除，下次登录后仍可恢复。', confirmColor: '#B34D49', success: res => { if (res.confirm) { api.logout(); wx.removeStorageSync('stylelab_recreate_config'); wx.showToast({ title: '已清除', icon: 'success' }) } } }) }
})
