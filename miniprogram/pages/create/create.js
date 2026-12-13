const app = getApp()
const api = require('../../utils/api-service')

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
    submitting: false, templateLoadError: ''
  },

  async onShow() {
    let templateLoadError = ''
    if (!app.globalData.templates.length) { try { await app.loadTemplates() } catch (error) { templateLoadError = error.message || '模板读取失败，请检查网络后重试' } }
    const templates = app.globalData.templates.filter(item => item.enabled && item.complete)
    const recreate = wx.getStorageSync('stylelab_recreate_config')
    const requestedMode = wx.getStorageSync('stylelab_create_mode')
    const selected = (recreate && recreate.templateId !== 'custom' && recreate.templateId) || wx.getStorageSync('stylelab_selected_template') || this.data.selectedTemplate
    const selectedTemplateData = templates.find(item => item.id === selected) || templates[0] || {}
    if (!templates.length && !templateLoadError) templateLoadError = '暂无可用官方模板，请先在管理端补齐模板信息并启用'
    const storedStrength = wx.getStorageSync('stylelab_selected_strength')
    const next = { templates, selectedTemplate: selectedTemplateData.id || '', selectedTemplateData, strength: storedStrength || this.data.strength, templateLoadError }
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
  retryTemplates() { app.loadTemplates().then(() => this.onShow()).catch(error => this.setData({ templateLoadError: error.message || '模板加载失败，请重试' })) },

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

  submitTask() {
    if (this.data.submitting) return
    if (!api.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=create' })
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

  async createConfirmedTask(template, strength) {
    this.setData({ submitting: true })
    try {
      const isTemplate = this.data.mode === 'template'
      const content = await api.uploadImage(this.data.contentImage, 'content')
      const style = isTemplate ? null : await api.uploadImage(this.data.styleImage, 'style')
      const task = await api.createTask({
        clientRequestId: `wx-${Date.now()}-${Math.floor(Math.random() * 100000)}`,
        mode: this.data.mode, templateId: isTemplate ? template.id : 'custom', templateName: isTemplate ? template.name : '自定义风格', strength: this.data.strength,
        contentImageId: content.id, styleImageId: style ? style.id : '',
        paramSnapshot: JSON.stringify({
        templateVersion: isTemplate ? template.version : 'default-1.0',
        strength: this.data.strength,
        modelVersion: 'StyleID-prototype-0.1',
        parameters: { ...STRENGTH_PARAMETERS[this.data.strength] }
        })
      })
      wx.navigateTo({ url: `/pages/task/task?id=${task.id}` })
    } catch (error) { wx.showToast({ title: error.message || '创建任务失败', icon: 'none' }) }
    finally { this.setData({ submitting: false }) }
  }
})
