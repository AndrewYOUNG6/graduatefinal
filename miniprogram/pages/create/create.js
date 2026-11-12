const app = getApp()
const mockService = require('../../utils/mock-service')

const STRENGTH_PARAMETERS = {
  weak: { queryPreserve: 0.8, attentionTemperature: 1.2 },
  medium: { queryPreserve: 0.6, attentionTemperature: 1.0 },
  strong: { queryPreserve: 0.4, attentionTemperature: 0.8 }
}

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
    const templates = app.globalData.templates.filter(item => item.enabled && item.complete)
    const recreate = wx.getStorageSync('stylelab_recreate_config')
    const requestedMode = wx.getStorageSync('stylelab_create_mode')
    const selected = (recreate && recreate.templateId !== 'custom' && recreate.templateId) || wx.getStorageSync('stylelab_selected_template') || this.data.selectedTemplate
    const selectedTemplateData = templates.find(item => item.id === selected) || templates[0]
    const storedStrength = wx.getStorageSync('stylelab_selected_strength')
    const next = { templates, selectedTemplate: selectedTemplateData.id, selectedTemplateData, strength: storedStrength || this.data.strength }
    if (storedStrength) wx.removeStorageSync('stylelab_selected_strength')
    if (requestedMode) {
      next.mode = requestedMode
      wx.removeStorageSync('stylelab_create_mode')
    }
    if (recreate) {
      Object.assign(next, {
        mode: recreate.mode,
        strength: recreate.strength,
        contentImage: recreate.contentImage || '',
        styleImage: recreate.mode === 'custom' ? (recreate.styleImage || '') : '',
        contentImageInfo: recreate.contentImageInfo || null,
        styleImageInfo: recreate.mode === 'custom' ? (recreate.styleImageInfo || null) : null
      })
      wx.removeStorageSync('stylelab_recreate_config')
      wx.showToast({ title: '已恢复原任务配置', icon: 'none' })
    }
    this.setData(next)
  },

  setMode(e) { this.setData({ mode: e.currentTarget.dataset.mode }) },
  chooseTemplate(e) {
    const id = e.currentTarget.dataset.id
    this.setData({ selectedTemplate: id, selectedTemplateData: this.data.templates.find(item => item.id === id) })
  },
  setStrength(e) { this.setData({ strength: e.currentTarget.dataset.id }) },
  openCustomGuide() { wx.navigateTo({ url: '/pages/custom-guide/custom-guide' }) },

  previewImage(e) {
    const current = e.currentTarget.dataset.src
    if (current) wx.previewImage({ current, urls: [current] })
  },

  chooseImage(e) {
    const target = e.currentTarget.dataset.target
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: res => {
        const file = res.tempFiles[0]
        if (!file || !file.tempFilePath) return wx.showToast({ title: '没有读取到图片文件', icon: 'none' })
        if (file.size > 10 * 1024 * 1024) return wx.showToast({ title: '图片不能超过 10 MB', icon: 'none' })
        wx.getImageInfo({
          src: file.tempFilePath,
          success: info => {
            const type = String(info.type || '').toLowerCase()
            if (type && !['jpg', 'jpeg', 'png'].includes(type)) return wx.showToast({ title: '仅支持 JPG 或 PNG 图片', icon: 'none' })
            if (Math.max(info.width, info.height) > 8192) return wx.showToast({ title: '图片边长不能超过 8192 像素', icon: 'none' })
            if (Math.min(info.width, info.height) < 256) return wx.showToast({ title: '图片分辨率过低，请重新选择', icon: 'none' })
            const infoTarget = target === 'contentImage' ? 'contentImageInfo' : 'styleImageInfo'
            this.setData({ [target]: file.tempFilePath, [infoTarget]: { width: info.width, height: info.height, size: file.size, type: type || 'image' } })
          },
          fail: () => wx.showToast({ title: '图片损坏或无法读取，请重新选择', icon: 'none' })
        })
      },
      fail: err => {
        if (!String(err.errMsg || '').includes('cancel')) wx.showToast({ title: '选择图片失败，请重试', icon: 'none' })
      }
    })
  },

  toggleFailure(e) { this.setData({ simulateFailure: e.detail.value }) },

  submitTask() {
    if (this.data.submitting) return
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=create' })
    if (!this.data.contentImage) return wx.showToast({ title: '请先选择内容图片', icon: 'none' })
    if (this.data.mode === 'custom' && !this.data.styleImage) return wx.showToast({ title: '请上传风格参考图', icon: 'none' })
    const template = this.data.selectedTemplateData
    if (this.data.mode === 'template' && (!template || !template.enabled || !template.complete)) return wx.showToast({ title: '当前模板不可用，请重新选择', icon: 'none' })
    const strength = this.data.strengths.find(item => item.id === this.data.strength)
    const styleName = this.data.mode === 'template' ? template.name : '自定义风格'
    wx.showModal({
      title: '确认创建任务',
      content: `创作方式：${styleName}\n风格强度：${strength.label}\n提交后可退出页面，任务会继续处理。`,
      confirmText: '确认生成',
      success: res => { if (res.confirm) this.createConfirmedTask(template, strength) }
    })
  },

  createConfirmedTask(template, strength) {
    this.setData({ submitting: true })
    const isTemplate = this.data.mode === 'template'
    const task = mockService.createTask({
      mode: this.data.mode,
      modeLabel: isTemplate ? '官方模板' : '自定义风格',
      templateId: isTemplate ? template.id : 'custom',
      templateName: isTemplate ? template.name : '自定义风格',
      tone: isTemplate ? template.tone : 'rose',
      icon: isTemplate ? template.icon : '私',
      strength: this.data.strength,
      strengthLabel: strength.label,
      contentImage: this.data.contentImage,
      styleImage: isTemplate ? '' : this.data.styleImage,
      contentImageInfo: this.data.contentImageInfo,
      styleImageInfo: isTemplate ? null : this.data.styleImageInfo,
      simulateFailure: this.data.simulateFailure,
      paramSnapshot: {
        templateVersion: isTemplate ? template.version : 'default-1.0',
        strength: this.data.strength,
        modelVersion: 'StyleID-prototype-0.1',
        parameters: { ...STRENGTH_PARAMETERS[this.data.strength] }
      }
    })
    wx.navigateTo({ url: `/pages/task/task?id=${task.id}`, complete: () => this.setData({ submitting: false }) })
  }
})
