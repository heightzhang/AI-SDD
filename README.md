# AI_SSD

基于 Harness + OpenSpec + Superpowers 理念的 AI coding 项目骨架。
提供 Java 17 + Spring Boot 后端与 Vue 3 + TypeScript + Vite 前端，
同一仓库、独立构建；使用无数据库的真实问候 API 和页面验证联调。
首期不含登录、权限、持久化或生产部署。

## 三者如何配合

- **Harness：约束与反馈环境。** 用 `AGENTS.md` 提供上下文入口，用统一检查命令和 CI 提供反馈，用版本化文档承接会话知识。
- **OpenSpec：需求事实源。** 用正式规格记录当前约定，用独立 change 记录提案、规格增量、设计与任务；使用官方 CLI 校验、同步和归档。
- **Superpowers：执行方法。** 先澄清和设计，再拆分小任务；行为变更执行红绿重构，故障先复现和定位，完成前审查并提供验证证据。

OpenSpec 已通过项目本地依赖和官方初始化命令接入。Superpowers 仅采用方法论，
**没有安装其官方插件，也没有复制其技能库**。Harness 在这里指工程机制，不是额外的同名软件包。

## 快速开始

需要 JDK 17、Node.js 24.15 或更新的 24.x 版本、npm 11 或更高版本，以及访问公开依赖源的网络。
无需全局 Maven、数据库或企业制品仓库凭证。以下命令从仓库根目录执行：

```bash
npm ci
npm --prefix frontend ci
npm --prefix frontend exec -- playwright install --only-shell chromium
npm run check
npm run spec:list
```

`check` 依次运行规格严格校验、后端 verify、前端检查及真实浏览器联调，
任一步失败即非零退出。首次运行 Wrapper 和浏览器安装需要下载文件；
缺失工具或浏览器会明确失败，不会静默安装或跳过测试。
根目录和前端通过 npm `devEngines` 拒绝不匹配的 Node.js 版本；
后端通过 Maven Enforcer 要求 JDK 17。
Linux 浏览器缺少系统库时使用 `playwright install --with-deps --only-shell chromium`
（通过前述 `npm --prefix frontend exec --` 调用，可能需要系统安装权限）。

| 命令 | 范围 |
| --- | --- |
| `npm run spec:validate` | 仅 OpenSpec 结构校验，不代表应用正确 |
| `npm run check:backend` | JDK 版本校验、Java 编译、JUnit、JAR 打包、Spotless 格式检查 |
| `npm run check:frontend` | ESLint、TypeScript、组件行为测试、生产构建 |
| `npm run check:e2e` | 已构建 JAR、preview、真实 Chromium 的单个成功链路 |

单独运行 `check:e2e` 前先完成后端与前端构建。测试使用 18080/15173，
拒绝复用占用端口的服务，并在结束时停止自己创建的服务。
根脚本面向 macOS/Linux；Windows 可使用 WSL，原生后端提供 `mvnw.cmd`，
不表示 Windows 原生完整链路已验证。

可在执行 CLI 前设置 `OPENSPEC_TELEMETRY=0` 或 `DO_NOT_TRACK=1` 关闭 OpenSpec 遥测；
初始化和 CI 已禁用遥测。

## 后端独立运行

后端采用 Java 17、Spring Boot 4.2.1 和 Maven Wrapper 3.9.16，不需要安装全局 Maven、
启动前端或准备数据库。第一次构建需要访问公开 Maven Central。

```bash
cd backend
./mvnw --version
./mvnw --batch-mode verify
./mvnw spring-boot:run
```

使用 JDK 17；macOS 安装了多个 JDK 时，可在当前终端执行
`export JAVA_HOME=$(/usr/libexec/java_home -v 17)`。Windows 原生使用 `mvnw.cmd`，
尚未验证 Windows 执行结果。

构建也会生成独立可执行 JAR。以下命令从仓库根目录执行：

```bash
java -jar backend/target/scaffold-0.0.1-SNAPSHOT.jar
```

默认端口为 8080；通过 `SERVER_PORT=18080 java -jar backend/target/scaffold-0.0.1-SNAPSHOT.jar`
覆盖端口。端口占用会导致启动失败，不要终止不属于本项目的进程。

另开终端验证接口：

```bash
curl -i http://127.0.0.1:8080/api/greeting
curl -i --get --data-urlencode 'name= Vue ' http://127.0.0.1:8080/api/greeting
curl -i --get --data-urlencode 'name= ' http://127.0.0.1:8080/api/greeting
```

前两项分别返回 200 和 `{"message":"Hello, World!"}`、`{"message":"Hello, Vue!"}`。
显式空白名字或超过 40 个 Unicode 码点返回 400、`application/problem+json`，
包含 `title`、`detail`、`status`，不返回内部堆栈。省略 `name` 才使用默认名。
结束后在启动后端的终端按 Ctrl+C。

## 前后端联调

使用 Node.js 24.15 或更新的 24.x 版本。首次从仓库根目录安装前端依赖：

```bash
npm --prefix frontend ci
```

终端一执行前述后端启动命令，终端二从仓库根目录执行：

```bash
npm --prefix frontend run dev
```

打开 `http://127.0.0.1:5173`。页面通过相对路径 `/api/greeting` 请求真实后端，
Vite 将 `/api` 代理到 `http://127.0.0.1:8080`；加载期间显示状态，请求失败显示错误，
点击 Retry 可以重试，单次请求最多等待 5 秒，不会回退到模拟数据。

需要调整端口和后端目标时，在各自终端设置：

```bash
# 终端一，仓库根目录
SERVER_PORT=18080 java -jar backend/target/scaffold-0.0.1-SNAPSHOT.jar
# 终端二，仓库根目录
FRONTEND_PORT=15173 API_PROXY_TARGET=http://127.0.0.1:18080 npm --prefix frontend run dev
```

前端默认仅监听本机，端口占用明确失败。`API_PROXY_TARGET` 只供 Vite 代理使用，
不需要把后端地址或凭证写进浏览器代码。后端关闭时，以下独立检查与构建仍可执行：

```bash
npm --prefix frontend run check
```

前端产物是 `frontend/dist/`。生产环境必须由静态服务器托管，并将同源 `/api`
反向代理到后端；Vite dev 和 preview 都不是生产服务器，本项目尚未配置生产平台。

## 开始新的需求

在 Copilot 中使用官方生成的 `/openspec-propose` 技能，或直接输入：

> 请先阅读 AGENTS.md，澄清我要实现的功能，创建 OpenSpec change，
> 给出范围、验收场景、设计和可验证的小任务，等我确认后再实现。

命令行也可以先创建 change 容器：

```bash
npm run spec:new -- add-first-feature
npm run spec:status -- --change add-first-feature
```

创建容器不会自动完成 proposal、specs、design 和 tasks。按 CLI 的下一步提示及
[开发流程](docs/workflow.md)补齐；不要把空 change 当成设计完成。

官方初始化生成了 7 个 OpenSpec 技能，位于 `.agents/skills/`。
如果 Copilot 暂未显示技能，重启 IDE 后再试；也可以用自然语言请求读取对应技能。
升级时先显式更新本地依赖及锁文件，再运行 `npm run spec:update`；
更新前检查变更，避免覆盖自己修改的生成文件。

## 目录

```text
.
├── AGENTS.md                      # 跨 AI 工具的项目入口
├── .agents/skills/openspec-*/      # 官方 CLI 生成的 OpenSpec 技能
├── .github/
│   ├── copilot-instructions.md    # Copilot 自动上下文入口
│   ├── pull_request_template.md   # 范围、证据与风险检查
│   └── workflows/check.yml        # CI 复用本地检查入口
├── docs/
│   ├── architecture.md            # 当前边界、目录职责与演进约束
│   └── workflow.md                # 需求到验收的闭环
├── openspec/
│   ├── config.yaml               # 项目上下文与产物规则
│   ├── specs/                    # 当前已生效的规格
│   └── changes/                  # 活跃变更及 archive/
├── backend/                      # Spring Boot 应用、JUnit、Maven Wrapper
├── frontend/                     # Vue 应用、组件测试、Playwright 联调
├── package.json                  # 本地工具与检查命令
└── package-lock.json             # 可复现依赖
```

工程结构与边界见[架构说明](docs/architecture.md)，执行约定见[开发流程](docs/workflow.md)。

## 上游参考

- [OpenSpec](https://github.com/Fission-AI/OpenSpec)
- [Superpowers](https://github.com/obra/superpowers)

本项目的流程文档为项目自有约定，不是上述项目的官方文档或完整替代品。
如需完整 Superpowers 技能，请按其 README 为实际使用的 AI 客户端另行安装；
不要将 Copilot CLI 插件安装命令误当作 VS Code 插件安装方式。
