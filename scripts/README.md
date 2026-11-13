# 项目脚本

本目录保存数据库初始化、数据备份、运行检查、演示数据生成和部署辅助脚本。

所有脚本必须从环境变量读取凭据，禁止把真实密钥写入仓库。

## 一键启动管理后台

双击或在项目根目录执行：

```powershell
scripts\start-admin.cmd
```

双击启动时，脚本成功后会自动打开管理端，并保留命令窗口供查看启动结果；按任意键关闭命令窗口不会停止后台服务。
如果系统已经启动，重复运行启动脚本会直接提示当前地址，不会再报告端口占用。

脚本会在后台启动 Spring Boot（8080）和 Vue/Vite（5173），浏览器访问：

```text
http://127.0.0.1:5173
```

停止服务：

```powershell
scripts\stop-admin.cmd
```

PID 和日志保存在 `.runtime/admin/`，该目录不会提交 Git。默认使用本地 H2；连接已经配置好的 TiDB Cloud 时运行：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\start-admin.ps1 -Profile tidb-local
```
