# ZPC SSO 平台

一个基于 `Spring Boot 3`、`Java 17`、`MySQL` 与可插拔官方前端构建的通用 SSO 平台。

它的目标很明确：

- 把登录、注册、统一认证、令牌签发、客户端接入集中收口
- 让后续业务系统只需要引入 starter 和少量配置即可接入
- 同时提供一套可直接启用的官方前端，也允许接入方完全自研替换

---

## 1. 项目结构

- `sso-server`
  认证中心核心服务，负责用户、客户端、授权码、令牌、公钥、审计日志、控制台接口等能力

- `sso-server-ui-starter`
  官方可选前端模块，使用 `Next.js`、`React`、`Tailwind CSS`、`GSAP`、`Lenis`、`React Three Fiber` 编写，最终静态打包进 Spring Boot

- `sso-client-starter`
  下游业务系统接入 starter，负责未登录跳转、回调换 token、本地会话恢复、Bearer Token 鉴权等

- `demo-client`
  示例业务系统，用来演示统一登录接入效果

---

## 2. 当前已实现能力

- 统一登录
- 统一注册
- OAuth 风格授权码模式
- Refresh Token 刷新
- Client Credentials 模式
- RS256 JWT 签发
- 公钥下发接口
- MySQL 持久化
- RSA 签名密钥持久化
- 登录/登出/发 token 等审计日志
- 官方中文前端页面
- 控制台数据接口
- 可插拔前端架构

---

## 3. 技术栈

### 后端

- Java 17
- Spring Boot 3.3.2
- Spring Security
- Spring Data JPA
- Flyway
- MySQL 8

### 官方前端

- Next.js
- React
- Tailwind CSS
- GSAP
- Lenis
- Three.js / React Three Fiber

---

## 4. 数据持久化说明

当前版本已经不是内存 demo，而是完整的数据库持久化版本。

核心表包括：

- `sso_users`
- `sso_user_roles`
- `sso_clients`
- `sso_client_redirect_uris`
- `sso_client_scopes`
- `sso_client_grant_types`
- `authorization_codes`
- `authorization_code_scopes`
- `refresh_tokens`
- `refresh_token_scopes`
- `audit_logs`
- `sso_signing_keys`
- `flyway_schema_history`

其中：

- 用户、客户端、授权码、刷新令牌、审计日志全部落库
- JWT 使用的 RSA 密钥也落库
- 服务重启后不会因为重新生成密钥导致旧 token 全部失效

数据库初始化脚本见：

- `sso-server/src/main/resources/db/migration/V1__init_sso_schema.sql`

---

## 5. 默认本地配置

### 认证中心默认端口

- `9000`

### 示例业务系统默认端口

- `8081`

### 默认数据库

- 数据库名：`zpc_sso`
- 用户名：`zpc_sso`
- 密码：`ZpcSso@2026!`

### 默认管理员

- 用户名：`admin`
- 密码：`Admin@123`

### 默认示例客户端

- `client-id`：`demo-client`
- `client-secret`：`demo-secret`

---

## 6. 关键环境变量

### 认证中心

- `SSO_SERVER_PORT`
- `SSO_SERVER_PUBLIC_BASE_URL`
- `SSO_SERVER_ISSUER`
- `SSO_BOOTSTRAP_CLIENT_BASE_URL`
- `SSO_BOOTSTRAP_CLIENT_REDIRECT_URI`
- `SSO_UI_ENABLED`
- `SSO_DB_HOST`
- `SSO_DB_PORT`
- `SSO_DB_NAME`
- `SSO_DB_USERNAME`
- `SSO_DB_PASSWORD`

### 业务系统

- `DEMO_CLIENT_PORT`
- `DEMO_CLIENT_PUBLIC_BASE_URL`
- `SSO_SERVER_PUBLIC_BASE_URL`

---

## 7. 启动方式

### 7.1 启动认证中心

```powershell
$env:SSO_SERVER_PORT="9000"
$env:SSO_SERVER_PUBLIC_BASE_URL="http://127.0.0.1:9000"
$env:SSO_BOOTSTRAP_CLIENT_BASE_URL="http://127.0.0.1:8081"
$env:SSO_DB_HOST="127.0.0.1"
$env:SSO_DB_PORT="3306"
$env:SSO_DB_NAME="zpc_sso"
$env:SSO_DB_USERNAME="zpc_sso"
$env:SSO_DB_PASSWORD="ZpcSso@2026!"
mvn -pl sso-server spring-boot:run
```

### 7.2 启动示例业务系统

```powershell
$env:DEMO_CLIENT_PORT="8081"
$env:DEMO_CLIENT_PUBLIC_BASE_URL="http://127.0.0.1:8081"
$env:SSO_SERVER_PUBLIC_BASE_URL="http://127.0.0.1:9000"
mvn -pl demo-client spring-boot:run
```

---

## 8. 访问地址

- 认证中心首页：`http://127.0.0.1:9000/`
- 登录页：`http://127.0.0.1:9000/login`
- 注册页：`http://127.0.0.1:9000/register`
- 控制台：`http://127.0.0.1:9000/sso/console`
- Demo 首页：`http://127.0.0.1:8081/`
- Demo 受保护页：`http://127.0.0.1:8081/profile`

推荐直接访问：

- `http://127.0.0.1:8081/profile`

这样可以直接看到业务系统跳转到统一认证中心，再登录回跳的完整 SSO 效果。

---

## 9. 官方前端说明

官方前端源码目录：

- `sso-server-ui-starter/src/main/ui-app`

前端构建产物同步目录：

- `sso-server-ui-starter/src/main/resources/static`

前端打包命令：

```powershell
cd sso-server-ui-starter/src/main/ui-app
cmd /c npm install --legacy-peer-deps
cmd /c npm run package:spring
```

当前官方前端特性：

- 中文页面
- 非模板化审美风格
- 动态背景与滚动体验
- 登录页、注册页、控制台页面独立输出
- 保留完全替换能力

如果接入方不想用官方前端：

- 可以关闭 `sso.ui.enabled`
- 也可以移除 `sso-server-ui-starter`
- 仅保留认证核心和开放 API

---

## 10. 对外接口

### 认证接口

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `POST /api/auth/register`
- `GET /api/me`
- `GET /api/system/info`

### OAuth 相关接口

- `GET /oauth2/authorize`
- `POST /api/oauth/token`
- `POST /api/oauth/introspect`
- `GET /api/oauth/public-key`

### 控制台接口

- `GET /api/admin/dashboard`

---

## 11. 业务系统接入方式

业务系统引入：

```xml
<dependency>
    <groupId>com.zpc</groupId>
    <artifactId>sso-client-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

最小配置示例：

```yaml
sso:
  client:
    enabled: true
    auth-server: ${SSO_SERVER_PUBLIC_BASE_URL}
    client-id: your-service-client
    client-secret: your-service-secret
    public-base-url: ${SERVICE_PUBLIC_BASE_URL}
    callback-path: /login/oauth2/sso
    scope: openid profile email
```

如果没有显式指定 `redirect-uri`，starter 会自动按下面规则生成：

```text
redirect-uri = public-base-url + callback-path
```

---

## 12. H2 回退模式

如果只想快速本地试跑，也可以使用 H2：

```powershell
$env:SPRING_PROFILES_ACTIVE="h2"
mvn -pl sso-server spring-boot:run
```

H2 配置文件见：

- `sso-server/src/main/resources/application-h2.yml`

---

## 13. 当前状态

当前工程已经具备以下落地基础：

- MySQL 持久化
- Flyway 版本化脚本
- 官方前端静态打包
- 下游业务接入 starter
- 控制台基础数据接口

后续建议继续扩展：

- 客户端管理 CRUD
- 多租户管理
- 密钥轮换策略
- MFA / 验证码 / 风控
- Redis 黑名单与分布式会话
- 更完整的 OIDC 能力
