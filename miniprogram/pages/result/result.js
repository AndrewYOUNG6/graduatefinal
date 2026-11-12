const mockService = require('../../utils/mock-service')

Page({
  data: { id: '', task: {}, compare: 50, saved: false, loading: true, durationText: '模拟任务' },

  onLoad(options) { this.setData({ id: options.id || '' }) },

  onShow() {
    const task = mockService.getTask(this.data.id)
    if (!task) {
      this.setData({ loading: false })
      return wx.showModal({ title: '记录不存在', content: '这条任务可能已经被删除。', showCancel: false, success: () => wx.navigateBack() })
    }
    if (task.status !== 'success') return wx.redirectTo({ url: `/pages/task/task?id=${task.id}` })
    const durationText = task.durationMs ? `${(task.durationMs / 1000).toFixed(1)} 秒` : '模拟任务'
    this.setData({ task, loading: false, durationText })
  },

  onCompare(e) { this.setData({ compare: e.detail.value }) },

  saveImage() {
    const filePath = this.data.task.resultImage || this.data.task.contentImage
    if (!filePath) return wx.showToast({ title: '结果图片尚未准备好', icon: 'none' })
    wx.getSetting({
      success: res => {
        if (res.authSetting['scope.writePhotosAlbum'] === false) return this.showAlbumPermissionGuide()
        this.saveToAlbum(filePath)
      },
      fail: () => this.saveToAlbum(filePath)
    })
  },

  saveToAlbum(filePath) {
    wx.saveImageToPhotosAlbum({
      filePath,
      success: () => {
        this.setData({ saved: true })
        wx.showToast({ title: '已保存到相册', icon: 'success' })
      },
      fail: err => {
        const message = String(err.errMsg || '')
        if (message.includes('auth') || message.includes('deny')) this.showAlbumPermissionGuide()
        else wx.showToast({ title: '保存失败，请稍后重试', icon: 'none' })
      }
    })
  },

  showAlbumPermissionGuide() {
    wx.showModal({
      title: '需要相册权限',
      content: '请在设置中允许“保存到相册”，开启后返回即可再次保存。',
      confirmText: '去设置',
      success: res => { if (res.confirm) wx.openSetting() }
    })
  },

  toggleFavorite() {
    const task = mockService.toggleFavorite(this.data.id)
    if (task) {
      this.setData({ task })
      wx.showToast({ title: task.favorite ? '已收藏' : '已取消收藏', icon: 'none' })
    }
  },

  recreate() {
    const task = this.data.task
    wx.setStorageSync('stylelab_selected_template', task.templateId)
    wx.setStorageSync('stylelab_recreate_config', {
      mode: task.mode,
      templateId: task.templateId,
      strength: task.strength,
      contentImage: task.contentImage,
      styleImage: task.styleImage,
      contentImageInfo: task.contentImageInfo,
      styleImageInfo: task.styleImageInfo
    })
    wx.switchTab({ url: '/pages/create/create' })
  },

  publish() {
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=result' })
    if (this.data.task.publicationStatus !== 'private') return wx.showToast({ title: '作品已提交审核', icon: 'none' })
    wx.showModal({
      title: '发布到灵感社区',
      content: `${this.data.task.templateName}作品`,
      editable: true,
      placeholderText: '请输入作品标题',
      confirmText: '提交审核',
      success: res => {
        if (!res.confirm) return
        const title = String(res.content || '').trim().slice(0, 30)
        if (!title) return wx.showToast({ title: '请输入作品标题', icon: 'none' })
        const work = mockService.publishTask(this.data.id, title)
        if (work) {
          this.setData({ 'task.publicationStatus': 'pending' })
          wx.showToast({ title: '已提交审核', icon: 'success' })
        }
      }
    })
  },

  deleteTask() {
    wx.showModal({
      title: '删除生成记录',
      content: '删除后将同时移除对应的本地公开作品，且无法恢复。',
      confirmColor: '#B34D49',
      success: res => {
        if (res.confirm) {
          mockService.deleteTask(this.data.id)
          wx.redirectTo({ url: '/pages/history/history' })
        }
      }
    })
  }
})
