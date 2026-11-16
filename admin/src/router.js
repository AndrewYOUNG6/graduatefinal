import { createRouter, createWebHistory } from 'vue-router'
import LoginView from './views/LoginView.vue'
import LayoutView from './views/LayoutView.vue'
import DashboardView from './views/DashboardView.vue'
import WorksView from './views/WorksView.vue'
import TasksView from './views/TasksView.vue'
import CommentsView from './views/CommentsView.vue'
import AuditLogsView from './views/AuditLogsView.vue'
import TemplatesView from './views/TemplatesView.vue'
const router = createRouter({ history: createWebHistory(), routes: [
  { path: '/login', component: LoginView },
  { path: '/', component: LayoutView, children: [
    { path: '', redirect: '/dashboard' }, { path: 'dashboard', component: DashboardView },
    { path: 'works', component: WorksView }, { path: 'tasks', component: TasksView },
    { path: 'comments', component: CommentsView }, { path: 'templates', component: TemplatesView }, { path: 'audit-logs', component: AuditLogsView }
  ] },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
] })
router.beforeEach(to => { if (to.path !== '/login' && !localStorage.getItem('stylelab_admin_token')) return '/login'; if (to.path === '/login' && localStorage.getItem('stylelab_admin_token')) return '/dashboard' })
export default router
