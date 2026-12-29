# Vue 前端

需要 Node.js 24.15 或更新的 24.x 版本和 npm 11 或更高版本；
不匹配的 Node.js 版本由 npm `devEngines` 明确拒绝。从仓库根目录执行：

```bash
npm --prefix frontend ci
npm --prefix frontend run check
npm --prefix frontend run dev
```

`check` 覆盖 ESLint、TypeScript、组件行为测试和生产构建，无需后端在线。
页面请求 `/api/greeting`，显示加载、成功和错误，支持重试，5 秒超时后取消请求。

开发服务器默认 `http://127.0.0.1:5173`，将 `/api` 代理到
`http://127.0.0.1:8080`；使用 `FRONTEND_PORT` 和 `API_PROXY_TARGET` 覆盖。
端口占用明确失败，不会自动切换端口。

联调测试需要先构建后端 JAR 和前端产物，并安装 Playwright 无头 Chromium：

```bash
npm --prefix frontend exec -- playwright install --only-shell chromium
npm --prefix frontend run test:e2e
```

测试使用 18080/15173 启动自己的后端和 preview，不复用已有服务，结束后清理。
preview 代理仅供本地验收；生产环境需要静态托管和 `/api` 反向代理。
完整启动与部署边界见[根 README](../README.md)。
