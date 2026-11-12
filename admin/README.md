# Vue 管理后台

管理员端采用 Vue 3、Vite、Element Plus 和 Axios，与 Spring Boot REST API 前后端分离。

```bash
npm install
npm run dev
```

访问 `http://localhost:5173`，开发环境通过 Vite 将 `/api` 代理到 `http://localhost:8080`。默认演示账号为 `admin / stylelab123`。

当前页面包括管理员登录、数据概览、作品审核、任务监控、评论管理和审计日志。
