# Log

## 已完成

**drivelink-server**（Spring Boot 3 / Java 21）

- 登录体系：register/login/logout/me，Spring Security + BCrypt + HttpOnly session cookie
- Box OAuth：直接用 `RestClient`（不用 Box SDK）拿 authorize URL、换 token、刷新 token，回调后 302 跳回前端
- Token 落库前 AES-256-GCM 加密（[TokenEncryptor.java](drivelink-server/src/main/java/com/drivelink/crypto/TokenEncryptor.java)）
- 并发刷新用行锁（`findByUserIdForUpdate`），`invalid_grant` 时标记连接为 REVOKED，并通过统一异常处理返回 `BOX_RECONNECT_REQUIRED`
- 文件 browse/upload/download，代理到 Box API
- PostgreSQL + Flyway 建表；JUnit + Testcontainers（真实 Postgres 跑行锁并发测试）+ WireMock（模拟 refresh / invalid_grant）—— 全部通过
- Dockerfile + Maven wrapper

**drivelink-frontend**（React 19 + TS + Vite）

- Tailwind v4 + shadcn/ui、React Query、React Router
- Login / Connections（连接·断开·revoked 后提示重连）/ Files（浏览·上传·下载）三个页面
- Vitest + RTL + MSW 组件测试、Playwright e2e 测试 —— 全部通过
- Dockerfile（nginx）

**根目录**

- `docker-compose.yml`（postgres + 两个服务）、GitHub Actions CI（跑在真机 Docker 上，Testcontainers 能用）、Azure 部署 workflow 骨架（目前只手动触发，等你配好 ACR/Azure secrets 再切成自动）
- `.gitignore`、`.env.example`

**验证过的事**：整套 `docker compose up` 起来后，实测跑过 register→login→/me→connections 全链路；两个 Dockerfile 单独 build 过；前后端测试、`mvnw verify`、`tsc -b`、`vite build` 都跑绿。

## 调试中 / 待办

- `.vscode/launch.json` 配了 Java debug + `envFile` 指向根目录 `.env`，你刚才遇到 "not a valid java project" 报错，还没解决（我给了排查方向：看状态栏导入进度、OUTPUT 面板的 Language Support for Java 日志、JDK 21 runtime 配置）。
- [z_todo.md](_notes/z_todo.md) 记了一条：`nginx.conf` 没给 `/api/*` 配 `proxy_pass`，生产环境下前端打 `/api/...` 会被 SPA fallback 吞掉，打不到后端——已分析方案但还没动手改。
- `drivelink-server/.env` 目前是摆设（没人读），建议删掉统一用根目录的 `.env`，还没做。
