<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const works = ref([])
const status = ref('')
const loading = ref(false)
const detailLoading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
const previewUrl = ref('')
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
  previewUrl.value = ''
}

async function openDetail(row) {
  clearPreview()
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await api.get(`/admin/works/${row.id}`)
    if (detail.value.resultImageId) {
      const response = await fetch(`/api/admin/works/${row.id}/image`, {
        headers: { 'X-Admin-Token': localStorage.getItem('stylelab_admin_token') || '' }
      })
      if (response.ok) previewUrl.value = URL.createObjectURL(await response.blob())
    } else if (detail.value.resultImage) {
      previewUrl.value = detail.value.resultImage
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

onMounted(load)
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

  <el-dialog v-model="detailVisible" title="作品详情与审核" width="760px" destroy-on-close @closed="clearPreview">
    <div v-loading="detailLoading" class="work-detail">
      <template v-if="detail">
        <div class="preview-box">
          <el-image v-if="previewUrl" :src="previewUrl" fit="contain" :preview-src-list="[previewUrl]"/>
          <el-empty v-else description="该投稿没有结果图片，不能通过审核" :image-size="90"/>
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="作者">{{ detail.author }}</el-descriptions-item>
          <el-descriptions-item label="风格">{{ detail.templateName || '自定义风格' }}</el-descriptions-item>
          <el-descriptions-item label="强度">{{ strengthLabels[detail.strength] || detail.strength || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创作方式">{{ modeLabels[detail.mode] || detail.mode }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createdAt?.replace('T', ' ') }}</el-descriptions-item>
          <el-descriptions-item label="投稿说明" :span="2">{{ detail.description || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">{{ labels[detail.reviewStatus] || detail.reviewStatus }}</el-descriptions-item>
          <el-descriptions-item label="审核原因">{{ detail.reviewReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="作品编号" :span="2">{{ detail.id }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
    <template #footer>
      <div v-if="detail" class="dialog-actions">
        <el-button @click="detailVisible=false">关闭</el-button>
        <el-button v-if="detail.reviewStatus==='pending'" type="danger" plain @click="review(detail,'rejected')">驳回</el-button>
        <el-button v-if="detail.reviewStatus==='approved'" type="warning" plain @click="review(detail,'offline')">下架</el-button>
        <el-button v-if="detail.reviewStatus!=='approved'" type="success" :disabled="!previewUrl" @click="review(detail,'approved')">通过审核</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.work-detail{min-height:360px}.preview-box{display:flex;align-items:center;justify-content:center;height:360px;margin-bottom:18px;overflow:hidden;border:1px solid #e7eae5;border-radius:12px;background:#f6f7f5}.preview-box .el-image{width:100%;height:100%}.dialog-actions{display:flex;justify-content:flex-end;gap:8px}
</style>
