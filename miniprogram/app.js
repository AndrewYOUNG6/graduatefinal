const mockService = require('./utils/mock-service')

App({
  onLaunch() {
    mockService.ensureStorage()
    mockService.settleTasks()
  },
  onShow() {
    mockService.settleTasks()
  },
  globalData: {
    templates: [
      { id: 'oil', name: '经典油画', subtitle: '厚重笔触与暖色光影', description: '适合街景、建筑与人像，让画面呈现厚重颜料和古典光影。', tone: 'amber', icon: '🎨', category: '绘画', version: '1.1', enabled: true, complete: true },
      { id: 'ink', name: '东方水墨', subtitle: '留白与墨色层次', description: '强调黑白层次、留白和东方意境，适合山水与自然场景。', tone: 'ink', icon: '山', category: '东方', version: '1.0', enabled: true, complete: true },
      { id: 'anime', name: '清新动漫', subtitle: '明快色彩与细腻线条', description: '以清晰轮廓和明快配色重绘画面，适合人物与日常照片。', tone: 'sky', icon: '✦', category: '流行', version: '1.2', enabled: true, complete: true },
      { id: 'watercolor', name: '柔和水彩', subtitle: '透明叠色与纸张肌理', description: '使用透明叠色和柔和边缘，适合花卉、风景和生活记录。', tone: 'rose', icon: '◌', category: '绘画', version: '1.0', enabled: true, complete: true },
      { id: 'sketch', name: '铅笔素描', subtitle: '黑白线条与明暗关系', description: '用铅笔线条和明暗关系表现结构，适合建筑与人物轮廓。', tone: 'slate', icon: '✎', category: '黑白', version: '1.0', enabled: true, complete: true }
    ]
  }
})
