<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const route=useRoute()
const rows = ref([]), loading = ref(false), detail = ref(null), context=ref(null), visible = ref(false), operating = ref(false), originalUrl=ref(''),selectedUrl=ref(''),contentUrl=ref(''),styleUrl=ref(''),editCount=ref(0),editImages=ref([])
const labels = { success: '成功', failed: '失败', processing: '生成中', waiting: '等待中' }

async function load() { loading.value = true; try { rows.value = await api.get('/admin/tasks') } finally { loading.value = false } }
function clearImages(){for(const url of [originalUrl.value,selectedUrl.value,contentUrl.value,styleUrl.value,...editImages.value.map(item=>item.url)])if(url?.startsWith('blob:'))URL.revokeObjectURL(url);originalUrl.value='';selectedUrl.value='';contentUrl.value='';styleUrl.value='';editImages.value=[]}
async function imageUrl(id,variant){const response=await fetch(`/api/admin/tasks/${id}/image?variant=${variant}`,{headers:{'X-Admin-Token':localStorage.getItem('stylelab_admin_token')}});return response.ok?URL.createObjectURL(await response.blob()):''}
async function editImageUrl(taskId,editId){const response=await fetch(`/api/admin/tasks/${taskId}/edits/${editId}/image`,{headers:{'X-Admin-Token':localStorage.getItem('stylelab_admin_token')}});return response.ok?URL.createObjectURL(await response.blob()):''}
async function open(row) { clearImages(); context.value=await api.get(`/admin/tasks/${row.id}/context`);detail.value=context.value.task;const [content,style,original,selected]=await Promise.all([imageUrl(row.id,'content'),imageUrl(row.id,'style'),imageUrl(row.id,'original'),imageUrl(row.id,'selected')]);contentUrl.value=content;styleUrl.value=style;originalUrl.value=original;selectedUrl.value=selected;editCount.value=context.value.editCount||0;editImages.value=await Promise.all((context.value.edits||[]).map(async edit=>({ ...edit,url:await editImageUrl(row.id,edit.id)})));visible.value = true }
async function retry() {
  try { await ElMessageBox.confirm('将按原参数创建一个新的等待任务，是否继续？', '重试任务', { type: 'warning' }); operating.value = true; const task = await api.post(`/admin/tasks/${detail.value.id}/retry`); ElMessage.success(`已创建任务 ${task.id}`); visible.value = false; await load() } catch {} finally { operating.value = false }
}
async function terminate() {
  try { const { value } = await ElMessageBox.prompt('请输入终止原因', '终止任务', { inputValue: '管理员终止异常任务', inputValidator: v => String(v || '').trim() ? true : '请输入原因' }); operating.value = true; detail.value = await api.post(`/admin/tasks/${detail.value.id}/terminate`, { reason: value }); ElMessage.success('任务已终止'); await load() } catch {} finally { operating.value = false }
}
function snapshot(value) { try { return JSON.stringify(JSON.parse(value || '{}'), null, 2) } catch { return value || '{}' } }
onMounted(async()=>{await load();if(route.query.id){const row=rows.value.find(x=>x.id===route.query.id);if(row)open(row)}});onBeforeUnmount(clearImages)
</script>

<template>
  <div class="page-head"><div><h1>任务监控</h1><p>查看推理参数、Worker 租约、失败原因并处理异常任务</p></div><el-button @click="load">刷新</el-button></div>
  <div class="panel"><el-table v-loading="loading" :data="rows">
    <el-table-column prop="id" label="任务编号" min-width="170"/>
    <el-table-column prop="ownerName" label="用户"/>
    <el-table-column prop="templateName" label="风格"/>
    <el-table-column label="状态"><template #default="s"><span :class="`status status-${s.row.status}`">{{labels[s.row.status]||s.row.status}}</span></template></el-table-column>
    <el-table-column label="进度" min-width="150"><template #default="s"><el-progress :percentage="s.row.progress" :status="s.row.status==='failed'?'exception':s.row.status==='success'?'success':''"/></template></el-table-column>
    <el-table-column prop="errorMessage" label="失败原因" min-width="190" show-overflow-tooltip/>
    <el-table-column label="操作" width="90"><template #default="s"><el-button link type="primary" @click="open(s.row)">详情</el-button></template></el-table-column>
  </el-table></div>

  <el-dialog v-model="visible" title="任务详情与异常处理" width="900px" @closed="clearImages">
    <template v-if="detail">
      <div class="image-compare"><div><b>内容输入图</b><el-image v-if="contentUrl" :src="contentUrl" fit="contain" :preview-src-list="[contentUrl]"/><el-empty v-else description="缺少输入图" :image-size="50"/></div><div><b>风格参考图</b><el-image v-if="styleUrl" :src="styleUrl" fit="contain" :preview-src-list="[styleUrl]"/><el-empty v-else :description="detail.mode==='template'?'官方模板模式':'缺少风格图'" :image-size="50"/></div><div><b>模型原始结果</b><el-image v-if="originalUrl" :src="originalUrl" fit="contain" :preview-src-list="[originalUrl]"/><el-empty v-else description="没有模型结果" :image-size="50"/></div><div><b>用户当前选择 · 编辑 {{editCount}} 次</b><el-image v-if="selectedUrl" :src="selectedUrl" fit="contain" :preview-src-list="[selectedUrl]"/><el-empty v-else description="没有选择结果" :image-size="50"/></div></div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务编号">{{detail.id}}</el-descriptions-item><el-descriptions-item label="用户">{{detail.ownerName}}（{{detail.ownerId}}）</el-descriptions-item>
        <el-descriptions-item label="创作模式">{{detail.mode==='custom'?'自定义风格':'官方模板'}}</el-descriptions-item><el-descriptions-item label="模板/强度">{{detail.templateName||'-'}} / {{detail.strength}}</el-descriptions-item>
        <el-descriptions-item label="状态">{{labels[detail.status]||detail.status}}（{{detail.progress}}%）</el-descriptions-item><el-descriptions-item label="执行次数">{{detail.attemptCount}}</el-descriptions-item>
        <el-descriptions-item label="Worker">{{detail.workerId||'-'}}</el-descriptions-item><el-descriptions-item label="心跳/租约">{{detail.heartbeatAt||'-'}} / {{detail.leaseUntil||'-'}}</el-descriptions-item>
        <el-descriptions-item label="创建/开始">{{detail.createdAt||'-'}} / {{detail.startedAt||'-'}}</el-descriptions-item><el-descriptions-item label="完成时间">{{detail.finishedAt||'-'}}</el-descriptions-item>
        <el-descriptions-item label="错误" :span="2">{{detail.errorCode||'-'}} {{detail.errorMessage||''}}</el-descriptions-item>
      </el-descriptions>
      <h3>实际参数快照</h3><pre class="snapshot">{{snapshot(detail.paramSnapshot)}}</pre>
      <h3>编辑历史</h3><div v-if="editImages.length" class="edit-gallery"><div v-for="(edit,index) in editImages" :key="edit.id"><b>第 {{index+1}} 次编辑 · {{edit.createdAt}}</b><el-image v-if="edit.url" :src="edit.url" fit="contain" :preview-src-list="[edit.url]"/><el-empty v-else description="编辑图暂不可用" :image-size="45"/><small>{{snapshot(edit.editSnapshot)}}</small></div></div><el-empty v-else description="尚无编辑记录" :image-size="50"/>
      <h3>关联投稿</h3><el-empty v-if="!context?.works?.length" description="该任务尚未投稿" :image-size="60"/><el-table v-else :data="context.works" size="small"><el-table-column prop="title" label="作品"/><el-table-column prop="reviewStatus" label="审核状态"/><el-table-column prop="publicationStatus" label="公开状态"/><el-table-column prop="createdAt" label="投稿时间"/></el-table>
    </template>
    <template #footer><el-button @click="visible=false">关闭</el-button><el-button v-if="detail?.status==='failed'" type="primary" :loading="operating" @click="retry">按原参数重试</el-button><el-button v-if="['waiting','processing'].includes(detail?.status)" type="danger" :loading="operating" @click="terminate">终止任务</el-button></template>
  </el-dialog>
</template>

<style scoped>.image-compare{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-bottom:18px}.image-compare>div{display:flex;align-items:stretch;justify-content:center;flex-direction:column;gap:8px;min-height:220px}.image-compare b{font-size:13px;color:#727971}.image-compare .el-image{height:210px;border-radius:10px;background:#f1f3ef}.edit-gallery{display:grid;grid-template-columns:repeat(auto-fill,minmax(190px,1fr));gap:14px}.edit-gallery>div{display:flex;flex-direction:column;gap:8px;padding:10px;border:1px solid #e8ebe7;border-radius:10px}.edit-gallery .el-image{height:180px;background:#f1f3ef}.edit-gallery small{max-height:90px;overflow:auto;color:#777;white-space:pre-wrap}.snapshot{max-height:260px;overflow:auto;padding:16px;border-radius:8px;background:#202923;color:#dce8de;white-space:pre-wrap}h3{margin:22px 0 10px;font-size:15px}@media(max-width:700px){.image-compare{grid-template-columns:1fr}}</style>
