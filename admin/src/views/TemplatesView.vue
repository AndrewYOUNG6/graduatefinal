<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const rows=ref([]),loading=ref(false),visible=ref(false),saving=ref(false),uploading=ref(false),editing=ref(false),referenceFile=ref(null)
const empty=()=>({id:'',name:'',category:'',description:'',coverUrl:'',exampleUrl:'',referenceImageId:'',version:'1.0',enabled:false,configJson:'{"weak":{"queryPreserve":0.8,"attentionTemperature":1.2},"medium":{"queryPreserve":0.6,"attentionTemperature":1.0},"strong":{"queryPreserve":0.4,"attentionTemperature":0.8}}'})
const form=reactive(empty())
async function load(){loading.value=true;try{rows.value=await api.get('/admin/templates')}finally{loading.value=false}}
function create(){Object.assign(form,empty());referenceFile.value=null;editing.value=false;visible.value=true}
function edit(row){Object.assign(form,{...empty(),...row,configJson:pretty(row.configJson)});referenceFile.value=null;editing.value=true;visible.value=true}
function pretty(value){try{return JSON.stringify(JSON.parse(value||'{}'),null,2)}catch{return value||'{}'}}
async function save(){saving.value=true;try{const data={...form,configJson:JSON.stringify(JSON.parse(form.configJson))};if(editing.value)await api.put(`/admin/templates/${form.id}`,data);else await api.post('/admin/templates',data);ElMessage.success('模板配置已保存');visible.value=false;await load()}catch(error){if(error instanceof SyntaxError)ElMessage.error('参数 JSON 格式错误')}finally{saving.value=false}}
function chooseReference(event){referenceFile.value=event.target.files?.[0]||null}
async function uploadReference(){if(!editing.value)return ElMessage.warning('请先保存模板，再上传参考图');if(!referenceFile.value)return ElMessage.warning('请选择 JPG 或 PNG 参考图');uploading.value=true;try{const body=new FormData();body.append('file',referenceFile.value);const data=await api.post(`/admin/templates/${form.id}/reference-image`,body);form.referenceImageId=data.referenceImageId||'';referenceFile.value=null;ElMessage.success('模板参考图已保存');await load()}catch(error){ElMessage.error(error.message||'参考图上传失败')}finally{uploading.value=false}}
async function toggle(row){try{await ElMessageBox.confirm(`${row.enabled?'停用':'启用'}模板“${row.name}”？`,'模板状态',{type:'warning'});await api.post(`/admin/templates/${row.id}/enabled`,{enabled:!row.enabled});ElMessage.success(row.enabled?'模板已停用':'模板已启用');await load()}catch{}}
onMounted(load)
</script>

<template>
  <div class="page-head"><div><h1>模板管理</h1><p>维护官方模板、版本和弱/中/强三档推理参数</p></div><el-button type="primary" @click="create">新增模板</el-button></div>
  <div class="panel"><el-table v-loading="loading" :data="rows">
    <el-table-column prop="id" label="模板编号" min-width="120"/><el-table-column prop="name" label="名称"/><el-table-column prop="category" label="分类"/><el-table-column prop="version" label="版本"/>
    <el-table-column label="配置"><template #default="s"><el-tag :type="s.row.complete?'success':'danger'">{{s.row.complete?'完整':'不完整'}}</el-tag></template></el-table-column>
    <el-table-column label="状态"><template #default="s"><el-tag :type="s.row.enabled?'success':'info'">{{s.row.enabled?'已启用':'已停用'}}</el-tag></template></el-table-column>
    <el-table-column label="操作" width="170"><template #default="s"><el-button link type="primary" @click="edit(s.row)">编辑</el-button><el-button link :type="s.row.enabled?'danger':'success'" @click="toggle(s.row)">{{s.row.enabled?'停用':'启用'}}</el-button></template></el-table-column>
  </el-table></div>
  <el-dialog v-model="visible" :title="editing?'编辑模板':'新增模板'" width="760px">
    <el-form label-position="top"><div class="form-grid"><el-form-item label="模板编号"><el-input v-model="form.id" :disabled="editing"/></el-form-item><el-form-item label="模板名称"><el-input v-model="form.name"/></el-form-item><el-form-item label="分类"><el-input v-model="form.category"/></el-form-item><el-form-item label="版本"><el-input v-model="form.version"/></el-form-item></div><el-form-item label="说明"><el-input v-model="form.description" type="textarea" :rows="2"/></el-form-item><div class="form-grid"><el-form-item label="封面地址"><el-input v-model="form.coverUrl"/></el-form-item><el-form-item label="示例图地址"><el-input v-model="form.exampleUrl"/></el-form-item></div><el-form-item label="模板参考图"><div class="reference-upload"><input type="file" accept="image/png,image/jpeg" @change="chooseReference"/><el-button type="success" :loading="uploading" :disabled="!editing" @click="uploadReference">上传参考图</el-button><span v-if="form.referenceImageId" class="reference-ok">已绑定资源 {{form.referenceImageId}}</span><small>参考图仅供 Worker 推理使用，不会暴露给小程序用户。</small></div></el-form-item><el-form-item label="三档参数 JSON"><el-input v-model="form.configJson" type="textarea" :rows="13" class="code-input"/><small>必须同时包含 weak、medium、strong，保存后才能启用。</small></el-form-item><el-form-item><el-switch v-model="form.enabled" active-text="保存后启用"/></el-form-item></el-form>
    <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
  </el-dialog>
</template>
<style scoped>.form-grid{display:grid;grid-template-columns:1fr 1fr;gap:16px}.code-input:deep(textarea){font-family:Consolas,monospace;font-size:13px}.el-form-item small{display:block;margin-top:6px;color:#8a9089}.reference-upload{display:flex;align-items:center;gap:10px;flex-wrap:wrap}.reference-upload input{max-width:240px}.reference-ok{color:#3d8b5d;font-size:12px}@media(max-width:700px){.form-grid{grid-template-columns:1fr}}</style>
