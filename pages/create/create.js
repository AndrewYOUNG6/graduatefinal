const app = getApp()
const mockService = require('../../utils/mock-service')

Page({
  data: {
    mode: 'template', templates: [], selectedTemplate: 'oil', selectedTemplateData: {}, strength: 'medium',
    strengths: [
      { id: 'weak', label: '轻柔', desc: '更多保留原图' },
      { id: 'medium', label: '均衡', desc: '内容与风格平衡' },
      { id: 'strong', label: '浓郁', desc: '风格表现更明显' }
    ],
    contentImage: '', styleImage: '', contentImageInfo: null, styleImageInfo: null,
    simulateFailure: false, submitting: false
  },
  onShow() {
    const templates = app.globalData.templates
    const selected = wx.getStorageSync('stylelab_selected_template') || this.data.selectedTemplate
    this.setData({ templates, selectedTemplate: selected, selectedTemplateData: templates.find(item => item.id === selected) || templates[0] })
  },
  setMode(e) { this.setData({ mode: e.currentTarget.dataset.mode }) },
  chooseTemplate(e) {
    const id = e.currentTarget.dataset.id
    this.setData({ selectedTemplate: id, selectedTemplateData: this.data.templates.find(item => item.id === id) })
  },
  setStrength(e) { this.setData({ strength: e.currentTarget.dataset.id }) },
  chooseImage(e) {
    const target = e.currentTarget.dataset.target
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: res => {
        const file = res.tempFiles[0]
        if (file.size > 10 * 1024 * 1024) return wx.showToast({ title: '图片不能超过 10 MB', icon: 'none' })
        wx.getImageInfo({
          src: file.tempFilePath,
          success: info => {
            if (Math.max(info.width, info.height) > 8192) return wx.showToast({ title: '图片边长不能超过 8192 像素', icon: 'none' })
            if (Math.min(info.width, info.height) < 256) return wx.showToast({ title: '图片分辨率过低，请重新选择', icon: 'none' })
            const infoTarget = target === 'contentImage' ? 'contentImageInfo' : 'styleImageInfo'
            this.setData({ [target]: file.tempFilePath, [infoTarget]: { width: info.width, height: info.height, size: file.size, type: info.type || 'image' } })
          },
          fail: () => wx.showToast({ title: '图片无法读取，请重新选择', icon: 'none' })
        })
      }
    })
  },
  toggleFailure(e) { this.setData({ simulateFailure: e.detail.value }) },
  submitTask() {
    if (this.data.submitting) return
    if (!mockService.getUser()) {
      wx.navigateTo({ url: '/pages/login/login?from=create' })
      return
    }
    if (!this.data.contentImage) return wx.showToast({ title: '请先选择内容图片', icon: 'none' })
    if (this.data.mode === 'custom' && !this.data.styleImage) return wx.showToast({ title: '请上传风格参考图', icon: 'none' })
    const strength = this.data.strengths.find(item => item.id === this.data.strength)
    const template = this.data.selectedTemplateData
    this.setData({ submitting: true })
    const strengthParameters = {
      weak: { queryPreserve: 0.8, attentionTemperature: 1.2 },
      medium: { queryPreserve: 0.6, attentionTemperature: 1.0 },
      strong: { queryPreserve: 0.4, attentionTemperature: 0.8 }
    }
    const task = mockService.createTask({
      mode: this.data.mode, modeLabel: this.data.mode === 'template' ? '官方模板' : '自定义风格',
      templateId: this.data.mode === 'template' ? template.id : 'custom', templateName: this.data.mode === 'template' ? template.name : '自定义风格',
      tone: this.data.mode === 'template' ? template.tone : 'rose', icon: this.data.mode === 'template' ? template.icon : '＋',
      strength: this.data.strength, strengthLabel: strength.label,
      contentImage: this.data.contentImage, styleImage: this.data.styleImage,
      contentImageInfo: this.data.contentImageInfo, styleImageInfo: this.data.styleImageInfo,
      simulateFailure: this.data.simulateFailure,
      paramSnapshot: {
        templateVersion: this.data.mode === 'template' ? template.version : 'default-1.0',
        strength: this.data.strength,
        parameters: strengthParameters[this.data.strength]
      }
    })
    wx.navigateTo({ url: `/pages/task/task?id=${task.id}`, complete: () => this.setData({ submitting: false }) })
  }
})
