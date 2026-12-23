# Todo

- [ ] nginx.conf 没有给 `/api/*` 配 proxy_pass 到 drivelink-server，生产环境下前端的 `/api/...` 请求会被 SPA fallback 吞掉返回 index.html，打不到后端。

方案（推荐）：nginx 加一段

```txt
location /api/ {
proxy_pass http://drivelink-server:8080;
}
```

compose 网络内服务名可直接解析，同源、不用管 CORS。

备选：前端改用绝对地址打后端（`VITE_API_BASE_URL` 环境变量）+ CORS（后端 SecurityConfig 已配好）。两个容器分开部署时更灵活，但多一层 CORS 维护成本。
