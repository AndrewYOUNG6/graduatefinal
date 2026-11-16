<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const works = ref([])
const route=useRoute()
const status = ref(String(route.query.status||''))
const loading = ref(false)
const detailLoading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
const context = ref({ comments: [], reviewHistory: [], task: null, editCount: 0 })
const previewUrl = ref('')
const modelOriginalUrl = ref('')
const labels = { pending: '待审核', approved: '已发布', rejected: '未通过', offline: '已下架' }
const strengthLabels = { weak: '弱', medium: '中', strong: '强' }
const modeLabels = { template: '模板风格', custom: '自定义风格' }

async function load() {
  loading.value = true
  try { works.value = await api.get('/admin/works', { params: { status: status.value || undefined } }) }
  finally { loading.value = false }
}

function clearPreview() {
  if (previewUrl.value?.startsWith('blob:')) URL.revokeObjectURL(previewUrl.value)
  if (modelOriginalUrl.value?.startsWith('blob:')) URL.revokeObjectURL(modelOriginalUrl.value)
  previewUrl.value = ''
  modelOriginalUrl.value = ''
}

async function openDetail(row) {
  clearPreview()
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    context.value = await api.get(`/admin/works/${row.id}/review-context`)
    detail.value = context.value.work
    if (detail.value.resultImageId) {
      const response = await fetch(`/api/admin/works/${row.id}/image`, {
        headers: { 'X-Admin-Token': localStorage.getItem('stylelab_admin_token') || '' }
      })
      if (response.ok) previewUrl.value = URL.createObjectURL(await response.blob())
    } else if (detail.value.resultImage) {
      previewUrl.value = detail.value.resultImage
    }
    if (detail.value.taskId) {
      const original = await fetch(`/api/admin/tasks/${detail.value.taskId}/image?variant=original`, { headers: { 'X-Admin-Token': localStorage.getItem('stylelab_admin_token') || '' } })
      if (original.ok) modelOriginalUrl.value = URL.createObjectURL(await original.blob())
    }
  } catch (error) {
    ElMessage.error(error.message || '加载作品详情失败')
    detailVisible.value = false
  } finally { detailLoading.value = false }
}

async function review(row, decision) {
  let reason = ''
  if (decision !== 'approved') {
    try {
      const result = await ElMessageBox.prompt(decision === 'offline' ? '请输入下架原因' : '请输入驳回原因', '内容审核', { inputValidator: value => !!value?.trim() || '必须填写原因' })
      reason = result.value
    } catch { return }
  }
  try {
    await api.post(`/admin/works/${row.id}/review`, { decision, reason })
    ElMessage.success('操作成功')
    detailVisible.value = false
    clearPreview()
    await load()
  } catch (error) { ElMessage.error(error.message || '审核失败') }
}

onMounted(async()=>{await load();if(route.query.id){const row=works.value.find(x=>x.id===route.query.id);if(row)openDetail(row)}})
onBeforeUnmount(clearPreview)
</script>

<template>
  <div class="page-head">
    <div><h1>作品审核</h1><p>必须查看作品图片与完整投稿信息后再审核</p></div>
    <el-select v-model="status" placeholder="全部状态" clearable @change="load">
      <el-option label="待审核" value="pending"/><el-option label="已发布" value="approved"/>
      <el-option label="未通过" value="rejected"/><el-option label="已下架" value="offline"/>
    </el-select>
  </div>
  <div class="panel">
    <el-table v-loading="loading" :data="works">
      <el-table-column prop="title" label="作品" min-width="180"/>
      <el-table-column prop="author" label="作者"/>
      <el-table-column prop="templateName" label="风格"/>
      <el-table-column label="图片" width="90"><template #default="scope"><el-tag :type="scope.row.resultImage || scope.row.resultImageId ? 'success' : 'danger'" size="small">{{ scope.row.resultImage || scope.row.resultImageId ? '有' : '缺失' }}</el-tag></template></el-table-column>
      <el-table-column label="状态"><template #default="scope"><span :class="`status status-${scope.row.reviewStatus}`">{{ labels[scope.row.reviewStatus] || scope.row.reviewStatus }}</span></template></el-table-column>
      <el-table-column prop="reviewReason" label="审核原因" min-width="160" show-overflow-tooltip/>
      <el-table-column label="操作" width="130"><template #default="scope"><el-button size="small" type="primary" plain @click="openDetail(scope.row)">查看并审核</el-button></template></el-table-column>
    </el-table>
  </div>

  <el-dialog v-model="detailVisible" title="作品详情与审核" width="900px" destroy-on-close @closed="clearPreview">
    <div v-loading="detailLoading" class="work-detail">
      <template v-if="detail">
        <div class="review-images"><div><b>本次投稿固定图片</b><div class="preview-box"><el-image v-if="previewUrl" :src="previewUrl" fit="contain" :preview-src-list="[previewUrl]"/><el-empty v-else description="该投稿没有结果图片，不能通过审核" :image-size="90"/></div></div><div><b>模型原始结果参考</b><div class="preview-box"><el-image v-if="modelOriginalUrl" :src="modelOriginalUrl" fit="contain" :preview-src-list="[modelOriginalUrl]"/><el-empty v-else description="无模型原图" :image-size="90"/></div></div></div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="作者">{{ detail.author }}</el-descriptions-item>
          <el-descriptions-item label="风格">{{ detail.templateName || '自定义风格' }}</el-descriptions-item>
          <el-descriptions-item label="强度">{{ strengthLabels[detail.strength] || detail.strength || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创作方式">{{ modeLabels[detail.mode] || detail.mode }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createdAt?.replace('T', ' ') }}</el-descriptions-item>
          <el-descriptions-item label="投稿说明" :span="2">{{ detail.description || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="社区数据">{{detail.viewCount||0}} 次浏览 / {{detail.likeCount||0}} 次点赞</el-descriptions-item>
          <el-descriptions-item label="评论数量">{{context.comments?.length||0}} 条</el-descriptions-item>
          <el-descriptions-item label="审核状态">{{ labels[detail.reviewStatus] || detail.reviewStatus }}</el-descriptions-item>
          <el-descriptions-item label="审核原因">{{ detail.reviewReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="作品编号" :span="2">{{ detail.id }}</el-descriptions-item>
        </el-descriptions>
        <el-tabs class="review-tabs">
          <el-tab-pane :label="`评论与回复（${context.comments?.length||0}）`">
            <el-empty v-if="!context.comments?.length" description="该作品暂无评论" :image-size="70"/>
            <div v-for="item in context.comments" :key="item.id" class="comment-row">
              <div><strong>{{item.author}}</strong><el-tag size="small" :type="item.status==='visible'?'success':item.status==='hidden'?'warning':'danger'">{{item.status}}</el-tag><span>{{String(item.createdAt||'').replace('T',' ')}}</span></div>
              <p>{{item.content}}</p><small v-if="item.reviewReason">处理原因：{{item.reviewReason}} · {{item.reviewedBy||'-'}}</small>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="`审核历史（${context.reviewHistory?.length||0}）`">
            <el-empty v-if="!context.reviewHistory?.length" description="暂无历史审核记录" :image-size="70"/>
            <el-timeline v-else><el-timeline-item v-for="item in context.reviewHistory" :key="item.id" :timestamp="String(item.createdAt||'').replace('T',' ')" placement="top"><b>{{item.adminName}} · {{item.decision}}</b><p>{{item.reason||'未填写原因'}}</p></el-timeline-item></el-timeline>
          </el-tab-pane>
          <el-tab-pane label="关联推理任务">
            <el-descriptions v-if="context.task" :column="2" border><el-descriptions-item label="任务编号">{{context.task.id}}</el-descriptions-item><el-descriptions-item label="任务状态">{{context.task.status}}（{{context.task.progress}}%）</el-descriptions-item><el-descriptions-item label="Worker">{{context.task.workerId||'-'}}</el-descriptions-item><el-descriptions-item label="编辑次数">{{context.editCount||0}}</el-descriptions-item><el-descriptions-item label="失败原因" :span="2">{{context.task.errorCode||'-'}} {{context.task.errorMessage||''}}</el-descriptions-item></el-descriptions>
            <el-empty v-else description="没有关联任务" :image-size="70"/>
          </el-tab-pane>
        </el-tabs>
      </template>
    </div>
    <template #footer>
      <div v-if="detail" class="dialog-actions">
        <el-button @click="detailVisible=false">关闭</el-button>
        <el-button v-if="detail.reviewStatus==='pending'" type="danger" plain @click="review(detail,'rejected')">驳回</el-button>
        <el-button v-if="detail.reviewStatus==='approved'" type="warning" plain @click="review(detail,'offline')">下架</el-button>
        <el-button v-if="detail.reviewStatus==='offline'" type="success" plain @click="review(detail,'restore')">恢复上架</el-button>
        <el-button v-if="detail.reviewStatus!=='approved'" type="success" :disabled="!previewUrl" @click="review(detail,'approved')">通过审核</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.work-detail{min-height:360px}.review-images{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-bottom:18px}.review-images>div{display:flex;flex-direction:column;gap:8px}.review-images b{font-size:13px;color:#737a73}.preview-box{display:flex;align-items:center;justify-content:center;height:300px;overflow:hidden;border:1px solid #e7eae5;border-radius:12px;background:#f6f7f5}.preview-box .el-image{width:100%;height:100%}.review-tabs{margin-top:18px}.comment-row{padding:13px 4px;border-bottom:1px solid #ecefeb}.comment-row>div{display:flex;align-items:center;gap:8px}.comment-row span,.comment-row small{color:#8b928c;font-size:12px}.comment-row p{margin:8px 0;line-height:1.7;white-space:pre-wrap;word-break:break-word}.dialog-actions{display:flex;justify-content:flex-end;gap:8px}@media(max-width:720px){.review-images{grid-template-columns:1fr}}
</style>
