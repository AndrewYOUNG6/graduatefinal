<script setup>
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

const route = useRoute()
const router = useRouter()
const adminName = localStorage.getItem('stylelab_admin_name') || 'admin'
const menus = [
  ['/dashboard', '概览'],
  ['/works', '作品审核'],
  ['/tasks', '任务监控'],
  ['/comments', '评论管理'],
  ['/templates', '模板管理'],
  ['/audit-logs', '审计日志']
]

async function logout() {
  try {
    await api.post('/admin/auth/logout')
  } finally {
    localStorage.removeItem('stylelab_admin_token')
    localStorage.removeItem('stylelab_admin_name')
    router.push('/login')
  }
}
</script>

<template><div class="layout"><aside><div class="logo"><b>S</b><div><strong>StyleLab</strong><span>管理后台</span></div></div><nav><router-link v-for="item in menus" :key="item[0]" :to="item[0]" :class="{active:route.path===item[0]}">{{item[1]}}</router-link></nav><div class="account"><div class="avatar">管</div><div><strong>{{adminName}}</strong><span @click="logout">退出登录</span></div></div></aside><main><router-view/></main></div></template>
<style scoped>.layout{min-height:100vh;display:grid;grid-template-columns:230px 1fr}aside{position:sticky;top:0;height:100vh;display:flex;flex-direction:column;padding:28px 20px;background:#202923;color:#fff}.logo{display:flex;align-items:center;gap:12px;padding:0 8px 28px}.logo>b{display:grid;place-items:center;width:42px;height:42px;border-radius:13px;background:#dfe8df;color:#243027;font-size:20px}.logo div{display:flex;flex-direction:column}.logo span{margin-top:3px;color:#9eaaa1;font-size:12px}nav{display:flex;flex-direction:column;gap:6px}nav a{padding:13px 16px;border-radius:10px;color:#aeb8b0;text-decoration:none}nav a:hover,nav a.active{background:#344039;color:#fff}.account{display:flex;align-items:center;gap:10px;margin-top:auto;padding:16px 8px 0;border-top:1px solid #38443d}.avatar{display:grid;place-items:center;width:36px;height:36px;border-radius:50%;background:#d9e2da;color:#26332a}.account div:last-child{display:flex;flex-direction:column;font-size:13px}.account span{margin-top:3px;color:#9eaaa1;cursor:pointer;font-size:12px}main{min-width:0;padding:34px 38px}@media(max-width:800px){.layout{grid-template-columns:76px 1fr}aside{padding:20px 10px}.logo div,.account div:last-child{display:none}.logo{padding:0 6px 25px}.logo>b{width:44px}nav a{padding:12px 8px;text-align:center;font-size:12px}main{padding:24px 16px}}</style>
