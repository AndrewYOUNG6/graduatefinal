const mockService = require('../../utils/mock-service')

Page({
  data: {
    from: '',
    agreed: false,
    loggingIn: false,
    loggedIn: false,
    avatarUrl: '',
    nickName: ''
  },

  onLoad(options) {
    this.setData({ from: options.from || '' })
    const user = mockService.getUser()
    if (user) this.setData({ loggedIn: true, avatarUrl: user.avatarUrl || '', nickName: user.nickName || '' })
  },

  toggleAgreement() {
    this.setData({ agreed: !this.data.agreed })
  },

  openPrivacy() {
    wx.navigateTo({ url: '/pages/privacy/privacy' })
  },

  wechatLogin() {
    if (!this.data.agreed) return wx.showToast({ title: '请先阅读并同意隐私说明', icon: 'none' })
    if (this.data.loggingIn) return
    this.setData({ loggingIn: true })
    wx.login({
      timeout: 8000,
      success: res => {
        if (!res.code) return this.handleLoginError('未获得微信登录凭证')
        const user = mockService.mockLogin({
          nickName: this.data.nickName || 'StyleLab 用户',
          avatarUrl: this.data.avatarUrl,
          mockCodeReceivedAt: Date.now()
        })
        this.setData({ loggingIn: false, loggedIn: true, nickName: user.nickName, avatarUrl: user.avatarUrl })
        wx.showToast({ title: '登录成功', icon: 'success' })
      },
      fail: () => this.handleLoginError('微信登录调用失败，请重试')
    })
  },

  handleLoginError(message) {
    this.setData({ loggingIn: false })
    wx.showToast({ title: message, icon: 'none' })
  },

  onChooseAvatar(e) {
    this.setData({ avatarUrl: e.detail.avatarUrl })
  },

  onNicknameInput(e) {
    this.setData({ nickName: e.detail.value })
  },

  saveProfile() {
    const nickName = this.data.nickName.trim() || 'StyleLab 用户'
    mockService.updateUserProfile({ nickName, avatarUrl: this.data.avatarUrl })
    wx.showToast({ title: '资料已保存', icon: 'success' })
  },

  finish() {
    if (getCurrentPages().length > 1) wx.navigateBack()
    else wx.switchTab({ url: this.data.from === 'create' ? '/pages/create/create' : '/pages/profile/profile' })
  }
})
