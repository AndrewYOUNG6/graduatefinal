const api = require('../../utils/api-service')

Page({
  data: {
    id: '', task: null, ready: false, saving: false,
    ratios: [{ label: '自由', value: 'free', key: 'free' }, { label: '1:1', value: '1:1', key: 'square' }, { label: '4:3', value: '4:3', key: 'landscape' }, { label: '3:4', value: '3:4', key: 'portrait' }, { label: '16:9', value: '16:9', key: 'wide' }],
    ratio: '1:1', ratioKey: 'square', scale: 1, scaleText: '1.00', scaleSlider: 100, rotation: 0, flipHorizontal: false
  },
  onLoad(options) { this.setData({ id: options.id || '' }) },
  async onReady() {
    try { const task = await api.getTask(this.data.id); if (!task || task.status !== 'success' || !task.resultImage) throw new Error('结果图片尚未准备好'); this.setData({ task }, () => this.initCanvas()) }
    catch (error) { wx.showModal({ title: '无法编辑', content: error.message, showCancel: false, success: () => wx.navigateBack() }) }
  },
  initCanvas() {
    wx.createSelectorQuery().in(this).select('#editor-canvas').fields({ node: true, size: true }).exec(result => {
      const field = result && result[0]; if (!field || !field.node) return
      const dpr = wx.getWindowInfo ? wx.getWindowInfo().pixelRatio : 2
      this.canvas = field.node; this.ctx = this.canvas.getContext('2d'); this.canvas.width = Math.round(field.width * dpr); this.canvas.height = Math.round(field.height * dpr); this.canvasWidth = field.width; this.canvasHeight = field.height; this.dpr = dpr
      const image = this.canvas.createImage(); image.onload = () => { this.image = image; this.imageWidth = image.width; this.imageHeight = image.height; this.offsetX = 0; this.offsetY = 0; this.draw(); this.setData({ ready: true }) }; image.onerror = () => wx.showToast({ title: '图片读取失败', icon: 'none' }); image.src = this.data.task.resultImage
    })
  },
  draw() {
    if (!this.ctx || !this.image) return
    const ctx = this.ctx, dpr = this.dpr, cw = this.canvasWidth, ch = this.canvasHeight
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0); ctx.clearRect(0, 0, cw, ch); ctx.fillStyle = '#171916'; ctx.fillRect(0, 0, cw, ch)
    const swapped = this.data.rotation % 180 !== 0, iw = swapped ? this.imageHeight : this.imageWidth, ih = swapped ? this.imageWidth : this.imageHeight
    const fit = Math.max(cw / iw, ch / ih) * this.data.scale
    ctx.save(); ctx.translate(cw / 2 + (this.offsetX || 0), ch / 2 + (this.offsetY || 0)); ctx.rotate(this.data.rotation * Math.PI / 180); ctx.scale(this.data.flipHorizontal ? -fit : fit, fit); ctx.drawImage(this.image, -this.imageWidth / 2, -this.imageHeight / 2); ctx.restore()
  },
  touchStart(e) { const p = e.touches && e.touches[0]; if (!p) return; this.lastX = p.clientX; this.lastY = p.clientY },
  touchMove(e) { const p = e.touches && e.touches[0]; if (!p || this.lastX == null) return; this.offsetX = (this.offsetX || 0) + p.clientX - this.lastX; this.offsetY = (this.offsetY || 0) + p.clientY - this.lastY; this.lastX = p.clientX; this.lastY = p.clientY; this.draw() },
  touchEnd() { this.lastX = null; this.lastY = null },
  changeScale(e) { const value = Number(e.detail.value || 100), scale = value / 100; this.setData({ scaleSlider: value, scale, scaleText: scale.toFixed(2) }, () => this.draw()) },
  changeRatio(e) { const ratio = e.currentTarget.dataset.value, ratioKey = e.currentTarget.dataset.key; this.setData({ ratio, ratioKey, ready: false }, () => setTimeout(() => this.initCanvas(), 50)) },
  rotateLeft() { this.setData({ rotation: (this.data.rotation + 270) % 360 }, () => this.draw()) },
  rotateRight() { this.setData({ rotation: (this.data.rotation + 90) % 360 }, () => this.draw()) },
  toggleFlip() { this.setData({ flipHorizontal: !this.data.flipHorizontal }, () => this.draw()) },
  reset() { this.offsetX = 0; this.offsetY = 0; this.setData({ scale: 1, scaleText: '1.00', scaleSlider: 100, rotation: 0, flipHorizontal: false }, () => this.draw()) },
  cancel() { wx.navigateBack() },
  save() {
    if (!this.canvas || this.data.saving) return
    this.setData({ saving: true })
    wx.canvasToTempFilePath({ canvas: this.canvas, fileType: 'jpg', quality: 0.94, destWidth: this.canvas.width, destHeight: this.canvas.height,
      success: async result => { try { const snapshot = { cropRatio: this.data.ratio, rotation: this.data.rotation, flipHorizontal: this.data.flipHorizontal, scale: this.data.scale, offsetX: Math.round(this.offsetX || 0), offsetY: Math.round(this.offsetY || 0), outputWidth: this.canvas.width, outputHeight: this.canvas.height }; await api.uploadEditedResult(this.data.id, this.data.task.resultImageId, result.tempFilePath, snapshot); wx.showToast({ title: '已保存新版本', icon: 'success' }); setTimeout(() => wx.navigateBack(), 500) } catch (error) { wx.showToast({ title: error.message, icon: 'none' }); this.setData({ saving: false }) } },
      fail: () => { this.setData({ saving: false }); wx.showToast({ title: '图片导出失败', icon: 'none' }) }
    }, this)
  }
})
