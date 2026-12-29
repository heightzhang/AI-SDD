# Tasks

本变更已获授权进入实现；仅在对应验证完成后勾选。版本、目录和命令约定见 [design.md](design.md)。

## 1. Backend foundation

- [x] 1.1 建立 `backend/pom.xml`、`mvnw`、`mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties` 和最小应用入口，采用设计中的公开工具链、固定父工程与插件版本，绑定 Spotless 到验证阶段并启用 JDK 版本校验；依赖：方案审阅；验证：运行 `cd backend && ./mvnw --version` 及 `./mvnw --batch-mode validate`，确认 Wrapper/JDK 版本与公开依赖解析正确，不引入私有仓库或数据库依赖。
- [x] 1.2 在 `backend/src/test/java/com/example/scaffold/` 先加入问候接口契约测试，覆盖默认名、指定名、首尾空白、空值、40/41 个 Unicode 码点、JSON 类型和问题响应字段；依赖：1.1；验证：运行 `cd backend && ./mvnw --batch-mode -Dtest=GreetingControllerTest test`，确认因接口行为缺失而失败，不是编译或环境失败。
- [x] 1.3 在 `backend/src/main/java/com/example/scaffold/` 实现最小问候接口、响应对象及输入异常处理，在 `backend/src/main/resources/application.yaml` 声明可覆盖端口并禁止泄露错误堆栈；依赖：1.2；验证：同一聚焦测试通过，补充随机端口真实 HTTP 集成测试并运行 `cd backend && ./mvnw --batch-mode verify`，确认构建出可执行 JAR，且非 BMP 字符长度按码点计数。
- [x] 1.4 在 `README.md` 记录后端 JDK、Wrapper、启动与独立构建、参数与错误示例；依赖：1.3；验证：按文档启动 JAR，通过 HTTP 调用默认、具名、非法参数请求，确认无前端或数据库也可运行，记录实际命令和结果并停止自己启动的服务。

## 2. Frontend foundation and behavior

- [x] 2.1 用官方 Vue/Vite 工具建立 `frontend/` 的 Vue 3 + TypeScript 项目，接入 ESLint、vue-tsc、Vitest、Vue Test Utils 和 DOM 环境，提交独立 `package-lock.json`；依赖：方案审阅，与后端任务无依赖；验证：检查设计基线与 peer 范围，执行 `npm --prefix frontend ci`、`npm --prefix frontend run lint`、`npm --prefix frontend run typecheck`、`npm --prefix frontend run build`，不使用强制 peer 安装或占位成功测试。
- [x] 2.2 在 `frontend/src/api/` 和组件现有测试文件中先编写请求与页面行为测试，覆盖加载、真实响应渲染、文本转义、HTTP/网络/JSON/结构错误、5 秒超时、重试恢复和请求中禁止重复重试；依赖：2.1；验证：运行 `npm --prefix frontend run test -- --run`，观察因目标行为缺失而失败，超时测试用假计时器推进且恢复计时器状态。
- [x] 2.3 实现 `frontend/src/api/greeting.ts` 与 `frontend/src/App.vue`，使用相对 `/api`、原生 fetch、明确错误、超时取消及卸载清理，不加入 mock 成功回退、路由或状态库；依赖：2.2；验证：同一测试集通过，并执行 `npm --prefix frontend run check` 覆盖 lint、类型、行为测试和构建。
- [x] 2.4 配置 `frontend/vite.config.ts` 的开发代理、可覆盖目标和严格端口，更新 `README.md` 的前端安装、启动、失败提示、前后端两终端联调及生产反向代理前提；依赖：1.3、2.3；验证：按文档分别启动两个应用，页面显示真实返回内容；停止本次后端后重试显示错误，恢复后重试成功；另外在后端关闭时验证前端生产构建成功。

## 3. Real integration and unified checks

- [x] 3.1 在 `frontend/playwright.config.ts` 与 `frontend/e2e/` 增加单个真实联调成功用例及服务就绪管理，先在缺少代理或联调连线的状态观察预期失败，再补齐 preview 测试代理配置；依赖：1.3、2.3；验证：构建后运行 `npm --prefix frontend run test:e2e`，由测试在 18080/15173 启动 JAR 与预览服务，确认显示真实后端问候语、端口冲突明确失败且结束后清理自建服务，不复用未知外部服务器。
- [x] 3.2 扩展根 `package.json` 与 `.github/workflows/check.yml`，配置 JDK 17、Node.js 24、两套 npm 依赖安装与 Playwright 浏览器准备，统一串联规格、后端 verify、前端 check 和联调；更新 `.gitignore` 排除后端 target、前端产物与测试报告；依赖：1.3、2.3、3.1；验证：运行 `npm run check`，并用临时可恢复的真实测试失败验证本地入口非零退出、CI 没有 continue-on-error 或跳过分支，之后恢复并重跑；不修改用户全局工具配置。
- [x] 3.3 更新 `AGENTS.md`、`.github/copilot-instructions.md`、`README.md`、`docs/architecture.md`、`docs/workflow.md` 与 `openspec/config.yaml`，准确描述应用栈、安装前提、完整检查和开发/生产边界；确认根 `src/`、`tests/` 仍只有空占位再移除空占位；依赖：3.2；验证：逐条执行实际文档命令并检查本地链接，确认不再把检查描述为仅规格，也不声称完成数据库、权限或生产部署；使用官方 CLI 检查项目上下文可被读取。

## 4. Acceptance and review

- [x] 4.1 对照三份规格增量和 proposal 的验收条件审查范围、错误契约、测试有效性与公开依赖，使用隔离 Maven 本地缓存和不含企业配置的 settings 验证依赖解析与 `verify`，不读取或修改用户凭证；依赖：1.4、2.4、3.3；验证：依次运行聚焦测试和根 `npm run check`，核对无私有依赖、未覆盖项和失败项，不以已有本地缓存成功代替独立运行验收。
- [x] 4.2 核对 OpenSpec 产物与实际实现一致，汇总红绿测试、前后端构建、联调、失败传播及审查证据；依赖：4.1；验证：运行 `npm run spec:status -- --change add-fullstack-development-scaffold` 和 `npm run check`，所有本次验收完成后再勾选任务，未执行的远端 CI 或平台检查如实标注。

## Workflow follow-up

- 实现验收和审阅完成后，再经用户确认通过 OpenSpec 归档流程同步正式规格并归档本变更；本次实施不自动同步或归档。
- 归档后重跑统一检查。提交、推送、PR 和合并分别授权，不因方案生成而自动执行。

## Validation evidence

2026-12-29 在 macOS arm64、Temurin JDK 17.0.21.1、Node.js 24.22.2、
npm 11.19.1 下完成以下验证；前端最初的 RED 记录来自本变更早期实施。

| 检查 | 命令或操作 | 实际结果 |
| --- | --- | --- |
| Wrapper 与 JDK | `cd backend && ./mvnw --version`、`./mvnw --batch-mode validate` | Maven 3.9.16、JDK 17，版本规则通过 |
| 后端 RED | `cd backend && ./mvnw --batch-mode -Dtest=GreetingControllerTest test` | 实现接口前 13 项断言均因 404 失败，无编译或环境错误 |
| 后端 GREEN | `cd backend && ./mvnw --batch-mode -Dtest=GreetingControllerTest,GreetingHttpTest test` | 15 项通过，含随机端口真实 HTTP、非 BMP 的 40/41 码点边界 |
| 后端格式与产物 | `cd backend && ./mvnw --batch-mode verify` | Spotless、编译、测试、可执行 JAR 打包通过 |
| 公开依赖独立性 | Wrapper `verify`，指定全新本地缓存、空白用户与全局 settings | 从公开源解析并通过，不依赖既有 Maven 构件缓存或企业凭证 |
| 独立 API | 启动 JAR 后请求默认名、首尾空白名字和空白名字 | 分别得到 200 默认问候、200 具名问候、400 问题响应 |
| 两套 npm 锁文件 | `npm ci`、`npm --prefix frontend ci` | 均通过；fsevents 安装脚本有未批准提示，未放宽权限，后续检查通过 |
| 前端 RED / GREEN | `npm --prefix frontend run test -- --run` | 初期 11 项因目标行为缺失失败，实现后及最终回归均为 11 项通过 |
| 前端静态检查与构建 | `npm --prefix frontend run check` | lint、类型、测试、构建通过；后端关闭时也可构建 |
| 浏览器 RED | `npm --prefix frontend run test:e2e`，尚未配置代理 | 实际浏览器收到 HTML 而不是 JSON，按预期失败；浏览器缺失不计作 RED |
| 浏览器 GREEN | 同一 `test:e2e` 命令，补齐代理后 | 1 项真实 Chromium 联调通过，无 mock API |
| 开发故障恢复 | 真实浏览器配合本次创建的 dev/JAR 服务，停止后端后重试，再恢复后端并重试 | 显示 HTTP 502 错误，无成功回退；恢复后显示真实问候 |
| 端口冲突和清理 | 分别用本次探针占用 18080、15173 后运行 `test:e2e` | 两次均明确失败，已有探针服务未受影响；结束后两个端口可重新绑定 |
| README 默认启动 | `cd backend && ./mvnw spring-boot:run`、`npm --prefix frontend run dev` | 8080/5173 可联调，curl 示例与浏览器结果正确；自建服务已停止 |
| 统一入口失败传播 | 临时将既有页面渲染断言改为错误预期，再运行 `npm run check` | 实际测试失败，入口退出码 1；断言恢复后完整入口重新通过 |
| Node.js 前置条件 | 在独立 npm 进程中模拟版本上报，调用根/前端命令 | 24.14.9 与 25.0.0 被 `EBADDEVENGINES` 拒绝，24.15.0 被接受；这只验证门禁，不是旧 Node 运行矩阵 |
| 依赖来源 | 检查两个 npm 锁文件的 resolved/integrity 和 Maven 声明 | 66/245 条依赖记录有完整性信息，使用现有公开 npm 镜像；后端未声明私有仓库 |
| CI 结构 | 解析 `.github/workflows/check.yml` | 使用 JDK 17、Node.js 24 和相同入口，无忽略失败或条件跳过步骤 |
| 文档与上下文 | 本地链接检查、`openspec context --json`、apply 指令上下文检查 | 15 个本地链接通过，CLI 可解析更新后的工程约束 |

浏览器下载曾遇到官方源超时/DNS 错误，恢复后通过官方安装器安装无头 Chromium；
未改用假浏览器或跳过联调。最终统一入口覆盖规格、15 项后端测试、11 项前端测试、
1 项真实浏览器测试，以及相应静态检查与构建。

未执行远端 GitHub Actions、Windows 原生验证、生产部署或跨版本运行矩阵；
数据库、认证和生产网关不在本变更范围内。没有执行提交、推送、PR 创建、规格同步或归档。
