const mockService = require('../../utils/mock-service')
const app = getApp()

const STATUS_LABELS = { pending: '待审核', approved: '已发布', rejected: '未通过', offline: '已下架', withdrawn: '已撤回' }

function formatDate(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

Page({
  data: { work: {}, id: '', isPublished: false, comments: [], commentText: '', submittingComment: false },

  onLoad(options) {
    this.setData({ id: options.id || '' })
  },

  onShow() {
    let work = mockService.getWork(this.data.id)
    if (!work) {
      if (this.missingShown) return
      this.missingShown = true
      return wx.showModal({ title: '作品不存在', content: '作品可能已下架、删除，或你没有查看权限。', showCancel: false, success: () => wx.navigateBack() })
    }
    const isPublished = work.reviewStatus === 'approved' && work.publicationStatus === 'published'
    if (isPublished && !this.viewCounted) {
      work = mockService.incrementWorkView(this.data.id) || work
      this.viewCounted = true
    }
    const currentUser = mockService.getUser()
    const comments = isPublished ? mockService.getComments(this.data.id).map(item => ({
      ...item,
      displayDate: formatDate(item.createdAt),
      canDelete: Boolean(currentUser && item.authorId === currentUser.id)
    })) : []
    this.setData({ work: { ...work, displayDate: formatDate(work.createdAt), statusLabel: STATUS_LABELS[work.reviewStatus] || '处理中' }, isPublished, comments })
  },

  previewImage() {
    if (this.data.work.resultImage) wx.previewImage({ current: this.data.work.resultImage, urls: [this.data.work.resultImage] })
  },

  toggleLike() {
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=community' })
    const work = mockService.toggleLike(this.data.id)
    if (work) this.setData({ work: { ...this.data.work, ...work } })
  },

  useTemplate() {
    if (this.data.work.mode === 'custom') return wx.showToast({ title: '私人风格不可复用', icon: 'none' })
    const template = app.globalData.templates.find(item => item.id === this.data.work.templateId)
    if (!template || !template.enabled || !template.complete) return wx.showToast({ title: '该模板暂不可用', icon: 'none' })
    wx.setStorageSync('stylelab_selected_template', template.id)
    wx.setStorageSync('stylelab_selected_strength', this.data.work.strength)
    wx.switchTab({ url: '/pages/create/create' })
  },

  onCommentInput(e) {
    this.setData({ commentText: e.detail.value })
  },

  submitComment() {
    if (!mockService.getUser()) return wx.navigateTo({ url: '/pages/login/login?from=community' })
    const content = this.data.commentText.trim()
    if (!content) return wx.showToast({ title: '请输入评论内容', icon: 'none' })
    if (this.data.submittingComment) return
    this.setData({ submittingComment: true })
    const comment = mockService.addComment(this.data.id, content)
    this.setData({ submittingComment: false })
    if (!comment) return wx.showToast({ title: '评论失败，请稍后重试', icon: 'none' })
    this.setData({ commentText: '' })
    this.onShow()
    wx.showToast({ title: '评论成功', icon: 'success' })
  },

  deleteComment(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({ title: '删除评论', content: '确认删除这条评论吗？', success: result => {
      if (result.confirm && mockService.deleteComment(id)) {
        this.onShow()
        wx.showToast({ title: '已删除', icon: 'success' })
      }
    } })
  },

  onShareAppMessage() {
    if (!this.data.isPublished) return { title: 'StyleLab', path: '/pages/community/community' }
    return { title: this.data.work.title, path: `/pages/work/detail?id=${this.data.id}` }
  }
})
