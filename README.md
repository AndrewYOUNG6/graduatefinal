# StyleLab 毕业设计系统

StyleLab 是“基于扩散模型的图像风格迁移微信小程序”毕业设计工程。仓库采用单仓库结构，统一保存微信小程序、Spring Boot 业务后端、Vue 管理后台、AutoDL GPU Worker、StyleID 复现代码、部署文件与项目文档。

当前版本：`v0.3.0`

## 目录结构

```text
graduatefinal/
├── miniprogram/          微信小程序用户端
├── server/               Spring Boot、TiDB Cloud、业务接口
├── admin/                管理后台模板和静态资源
├── gpu-worker/           AutoDL 任务领取与 StyleID 推理适配
├── research/
│   └── styleid/          论文复现、参数实验和评估
├── deploy/               本机及临时服务器部署配置
├── scripts/              初始化、备份和运维脚本
├── docs/                 需求、架构、接口和实现状态
├── CHANGELOG.md
└── VERSION
```

## 模块边界

- `miniprogram` 只负责交互、图片选择、状态展示和调用业务接口，不直接连接数据库或 AutoDL。
- `server` 是唯一业务入口，负责鉴权、权限、文件、任务、社区和管理操作。
- `admin` 采用 Vue 3 + Element Plus，生产构建后的静态文件与 Spring Boot 部署在同一台服务器，不单独购买管理端服务器。
- `gpu-worker` 只通过 Worker API 领取任务、发送心跳和回传结果，不直接连接 TiDB Cloud。
- `research/styleid` 负责论文复现和实验，不与线上业务代码混写。
- 图片和模型权重不提交 Git，运行数据统一由 `.gitignore` 排除。

## 当前进度

- 微信小程序前端及模拟业务流程已经可运行。
- 底部导航、模板分类、自定义风格、任务状态、结果、收藏、社区、审核模拟和登录页面已经完成。
- Spring Boot 管理接口与 Vue 管理后台已经建立，TiDB Cloud 和真实 StyleID Worker 将继续联调。

详细状态见 [需求逐项实现状态](./docs/需求逐项实现状态.md)。

## 小程序运行

使用微信开发者工具导入仓库根目录，根配置会自动将源码定位到 `miniprogram/`：

```text
D:\work\graduate\code\prpogran
```

小程序说明见 [miniprogram/README.md](./miniprogram/README.md)。

## 架构方案

- 主数据库：TiDB Cloud Starter 免费额度。
- 开发测试数据库：H2（MySQL 兼容模式）。
- 业务后端：Java 17 + Spring Boot + MyBatis-Plus。
- 管理端：Vue 3 + Vite + Element Plus + Axios。
- 任务队列：TiDB 任务表和条件更新抢占，不使用 Redis/Celery。
- 图片：本地存储，可切换腾讯云 COS。
- 推理：AutoDL RTX 3090 按小时启动，Worker 主动领取任务。

完整方案见 [低成本系统架构与部署方案](./docs/低成本系统架构与部署方案.md)。

TiDB Cloud 配置见 [server/README.md](./server/README.md)；Spring Boot 首次连接时会自动执行 `server/src/main/resources/db/schema-tidb.sql` 完成建库建表。

## 版本约定

- `v0.1.0`：小程序初始雏形。
- `v0.2.0`：完整工程目录、前端需求完善、低成本架构基线。
- `v0.3.0`：Spring Boot、TiDB Cloud 和 Vue 管理后台业务闭环。
- `v0.4.0`：StyleID 真实推理及 AutoDL Worker 联调。
- `v1.0.0`：毕业设计验收版本。
