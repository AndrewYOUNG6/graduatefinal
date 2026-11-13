# Spring Boot 业务后端

后端采用 Java 17、Spring Boot、MyBatis-Plus，开发环境使用 H2，生产环境切换 TiDB Cloud（MySQL 协议）。它是小程序、Vue 管理端和 AutoDL Worker 的唯一业务入口。

## 本地运行

```bash
mvn spring-boot:run
```

默认地址：`http://localhost:8080`，H2 控制台：`/h2-console`。

开发管理员账号由环境变量 `STYLELAB_ADMIN_USER`、`STYLELAB_ADMIN_PASSWORD` 设置；未设置时使用 `admin / stylelab123`，仅限本机演示。

当前除管理端接口外，已经提供第一批小程序真实接口：开发微信登录、当前用户、模板列表与详情、私有图片上传和读取。小程序页面暂时仍走 `mock-service`，下一阶段按接口逐页切换。

## 第一批小程序接口

| 方法 | 路径 | 鉴权 | 用途 |
|---|---|---|---|
| POST | `/api/v1/auth/wechat-login` | 无 | 使用微信 code 登录；开发环境使用可重复的模拟身份适配器 |
| GET | `/api/v1/users/me` | Bearer Token | 获取当前用户 |
| GET | `/api/v1/templates` | 无 | 查询启用且配置完整的模板 |
| GET | `/api/v1/templates/{id}` | 无 | 查询模板详情和三级参数配置 |
| POST | `/api/v1/files/images` | Bearer Token | 上传内容图或私人风格图 |
| GET | `/api/v1/files/{id}` | Bearer Token | 仅所有者读取私人图片 |

上传接口使用 `multipart/form-data`，字段为 `resourceType=content|style` 和 `file`。服务端会再次检查真实 JPG/PNG 文件头、文件可读取性、10 MB 上限和 256～8192 像素尺寸范围。图片保存在 `${STYLELAB_STORAGE_ROOT}`，数据库只保存相对路径、尺寸、哈希和所有者。

默认 `STYLELAB_AUTH_PROVIDER=development` 只用于本机联调，它将测试 code 映射为稳定开发身份。接入微信 AppID 和 AppSecret 后，需要替换为真实 `code2Session` 适配器，不能将开发模式用于正式环境。

## 切换 TiDB Cloud

1. 创建 MySQL Compatible 的 TiDB Cloud Starter 实例并设置连接密码、IP 访问规则。
2. 参考 `.env.example` 设置 `TIDB_HOST`、`TIDB_USERNAME`、`TIDB_PASSWORD` 等环境变量。
3. 使用 TiDB 配置启动：

```bash
mvn -s maven-settings.xml spring-boot:run -Dspring-boot.run.profiles=tidb
```

`application-tidb.yml` 强制使用 TLS 和主机身份校验。小程序、Vue 管理端和 AutoDL Worker 均不保存数据库密码，也不直接连接 TiDB Cloud。

首次启动时，JDBC 的 `createDatabaseIfNotExist=true` 会创建 `stylelab` 数据库，Spring Boot 随后自动执行 `db/schema-tidb.sql` 创建业务表。脚本包含幂等建表和从 v0.3 原型结构升级所需的 `ADD COLUMN IF NOT EXISTS`，不会清空已有数据。若初始化失败，应用会停止启动并输出明确错误。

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
