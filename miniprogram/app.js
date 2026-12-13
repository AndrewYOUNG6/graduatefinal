const api = require('./utils/api-service')
App({
  onLaunch() { this.loadTemplates().catch(() => {}) },
  async loadTemplates() {
    try {
      const rows = await api.getTemplates()
      this.globalData.templates = rows.map((item, index) => ({ ...item, subtitle: item.description, tone: ['amber', 'ink', 'rose', 'sky'][index % 4], icon: ['🎨', '山', '◌', '✦'][index % 4], enabled: true, complete: true }))
      this.globalData.templateLoadError = ''
      return this.globalData.templates
    } catch (error) { this.globalData.templateLoadError = error.message || '模板加载失败'; throw error }
  },
  globalData: { templates: [], templateLoadError: '' }
})
