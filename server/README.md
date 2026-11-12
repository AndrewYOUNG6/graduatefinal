# FastAPI 业务后端

本目录用于实现系统唯一的业务 API，计划采用 FastAPI、SQLAlchemy、Alembic 和 TiDB Cloud Starter。

计划模块：

```text
server/
├── app/
│   ├── api/v1/          小程序、管理员和 Worker API
│   ├── core/            配置、鉴权、错误和日志
│   ├── models/          SQLAlchemy 数据模型
│   ├── schemas/         请求与响应结构
│   ├── services/        登录、文件、任务、社区业务
│   ├── repositories/    数据访问层
│   └── main.py
├── alembic/             数据库迁移
├── tests/
├── pyproject.toml
└── .env.example
```

小程序和 AutoDL Worker 均不能直接连接 TiDB Cloud，所有访问必须经过本模块。
