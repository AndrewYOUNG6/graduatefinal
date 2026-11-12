# Spring Boot 业务后端

后端采用 Java 17、Spring Boot、MyBatis-Plus，开发环境使用 H2，生产环境切换 TiDB Cloud（MySQL 协议）。它是小程序、Vue 管理端和 AutoDL Worker 的唯一业务入口。

## 本地运行

```bash
mvn spring-boot:run
```

默认地址：`http://localhost:8080`，H2 控制台：`/h2-console`。

开发管理员账号由环境变量 `STYLELAB_ADMIN_USER`、`STYLELAB_ADMIN_PASSWORD` 设置；未设置时使用 `admin / stylelab123`，仅限本机演示。

当前接口包括管理员登录、统计概览、作品审核、任务查询、评论管理和审计日志。后续把小程序本地模拟服务替换为真实 REST 接口。

## 切换 TiDB Cloud

1. 创建 MySQL Compatible 的 TiDB Cloud Starter 实例并设置连接密码、IP 访问规则。
2. 参考 `.env.example` 设置 `TIDB_HOST`、`TIDB_USERNAME`、`TIDB_PASSWORD` 等环境变量。
3. 使用 TiDB 配置启动：

```bash
mvn -s maven-settings.xml spring-boot:run -Dspring-boot.run.profiles=tidb
```

`application-tidb.yml` 强制使用 TLS 和主机身份校验。小程序、Vue 管理端和 AutoDL Worker 均不保存数据库密码，也不直接连接 TiDB Cloud。

首次启动时，JDBC 的 `createDatabaseIfNotExist=true` 会创建 `stylelab` 数据库，Spring Boot 随后自动执行 `db/schema-tidb.sql` 创建业务表。脚本只包含 `CREATE ... IF NOT EXISTS`，不会清空已有数据。若建库或建表失败，应用会停止启动并输出明确错误，避免带着残缺表结构继续运行。

TiDB Profile 不执行 H2 的 `data.sql` 演示数据，只加载空的 `db/data-tidb.sql`；正式业务数据由小程序和管理后台接口产生。

### Windows 本机直接填写配置

如果不想逐项设置环境变量，可以复制私密配置模板：

```powershell
Copy-Item src/main/resources/application-tidb-local.yml.example src/main/resources/application-tidb-local.yml
```

打开新生成的 `application-tidb-local.yml`，填写 Host、完整用户名和重新生成的新密码，然后启动：

```powershell
mvn -s maven-settings.xml spring-boot:run -Dspring-boot.run.profiles=tidb-local
```

`application-tidb-local.yml` 已加入 `.gitignore`，不会被提交；不要修改忽略规则，也不要把真实配置复制到聊天中。
