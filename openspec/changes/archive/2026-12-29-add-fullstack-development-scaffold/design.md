# Design

## Context

动机与范围见 [proposal.md](proposal.md)。变更启动前，仓库没有应用代码；根目录 npm 包只管理 OpenSpec，统一检查也只有规格校验。本次跨前后端引入新的运行时、构建链和接口契约，因此需要设计产物。

用户已确认通用开发骨架、Vue、Java + Spring Boot + Maven、独立运行且不接数据库。
方案已获准进入实施。以下记录实现采用的目录、版本、契约与验证方式；实际执行结果见 [tasks.md](tasks.md) 的验证证据。

## Goals / Non-Goals

**Goals:**

- 建立一个页面到 API 的最小垂直切片，并用自动化验证成功和失败路径。
- 前后端开发与发布产物相互独立，在同一仓库统一检查。
- 依赖可通过公开源获取，不依靠开发者本机的企业 Maven 配置。

**Non-Goals:**

- 不引入聚合父工程、多个后端模块、共享 Java 客户端包或私有 starter。
- 不在第一版加入路由、全局状态库、UI 组件库、Axios 或数据库访问层；出现实际用途后再选择。
- 不将 Vite 开发或预览服务器当作生产部署方案。

## Decisions

### 1. 一个仓库、两个应用根目录

采用 `backend/` 和 `frontend/`，不使用 Git Submodule。Maven 只管理后端，npm 分别管理根目录工具和前端，不通过 Maven 下载 Node.js 或捆绑前端构建。

实现结构如下：

```text
backend/
  pom.xml
  mvnw
  mvnw.cmd
  .mvn/wrapper/maven-wrapper.properties
  src/main/java/com/example/scaffold/
  src/main/resources/application.yaml
  src/test/java/com/example/scaffold/
frontend/
  package.json
  package-lock.json
  src/
    App.vue
    api/greeting.ts
  e2e/
  vite.config.ts
  playwright.config.ts
```

后端按功能组织最少的控制器、响应类型与输入错误处理，不为简单字符串计算增加空 service、repository 层。`com.example.scaffold` 为示例包名，不发布到 Maven 仓库。
根 `src/.gitkeep`、`tests/.gitkeep` 仅为空占位，实现时先确认仍为空再移除，不能覆盖后来新增的内容。

替代方案：Maven 多模块加 npm workspace 便于大型仓库共享，但当前只有一个后端和一个前端，没有共享模块需求。

### 2. 工具链与版本基线

工具版本于 2026-12-21 核查；2026-12-29 按用户要求将 Java 基线调整为 JDK 17，并重新核对 Spring Boot 系统要求：

| 工具 | 方案基线 | 依据与约束 |
| --- | --- | --- |
| Java | 17 LTS，采用公开 OpenJDK 发行版 | 用户指定 JDK 17；本地编译、运行与 CI 均以 17 验证，不要求安装 Oracle 商业 JDK |
| Spring Boot | 4.2.1 | 4.2 系列要求 Java >=17，支持至 27，Java 17 在范围内；补丁版本仍须在实现时核实 |
| Maven | 3.9.16，以官方 Wrapper 固定 | 官方列为受维护系列，满足 Spring Boot Maven >=3.6.3；不采用尚未 GA 的 Maven 4 |
| Node.js | 24 LTS 系列 | 与仓库现有 CI 主版本一致，满足已查询 Vite 与 Vitest 的 engines |
| npm | 11 或更高版本 | 根目录和前端通过 devEngines 在执行前拒绝不符合 `^24.15.0` 的 Node.js |
| Vue | 3.5.48 | npm 查询到的 Vue 3 稳定版本 |
| Vite | 8.4.4 | npm 元数据显示 Node.js `^20.19.0 || >=22.12.0` |
| Vitest | 5.1.2 | npm 元数据显示支持 Node.js 24，Vite peer 范围包括 8 |

前端采用 TypeScript；编译器、Vue 插件、ESLint、Vue Test Utils、DOM 环境及 Playwright 已检查兼容性并精确落入清单与锁文件，不使用强制 peer 安装。
公开文档与包元数据只证明声明兼容，不代替实际构建。实施时已重新核对 Spring Boot 和 Maven 构件可用性；后续改变主版本或架构选择时，先更新方案再继续。

版本管理边界：Git 管源码历史；Maven 管后端构件、依赖与插件版本；npm 锁文件管理前端及工程工具依赖。后端使用公开 Spring Boot 父工程管理依赖，独立插件显式固定版本。不复用引用项目中的私有父工程、BOM、仓库或凭证。

### 3. 最小接口与页面状态

契约见 [sample-api](specs/sample-api/spec.md) 与 [sample-page](specs/sample-page/spec.md)。

- 后端采用 Spring MVC，提供 `GET /api/greeting?name=Vue`，默认名为 `World`，成功体只含 `message`。
- 错误采用 Spring 标准 ProblemDetail，保留真实 HTTP 状态；不另造全局成功码包装。
- 明确参数缺失与空值的区别，使用 Unicode 码点统计修剪后的长度；最大 40 个码点。所有响应字符串正常序列化，不拼接 JSON。
- Vue 页面首次加载只调用默认接口；可选 `name` 用于 API 校验示例，不扩展成表单或 CRUD。
- 使用浏览器 `fetch`；检查 HTTP 状态、JSON 解析结果和 `message` 类型，5 秒超时后终止请求。
- 页面状态为 loading、success、error；重试先清除旧状态，请求中禁用重复重试；卸载时清理请求及计时器。
- 使用 Vue 文本插值，错误区域和加载区域具备恰当的状态提示语义。API 不可用时绝不回退到模拟成功数据。

替代方案：空健康页无法验证真实契约；业务 CRUD 会隐含数据库与业务范围，均不符合本次目标。

### 4. 本地联调、配置与独立产物

开发时前端默认 5173，后端默认 8080。前端使用相对 `/api`，Vite 开发代理转发到后端；端口与代理目标通过文档化配置覆盖，端口占用明确失败，不接管或终止其他项目进程。

```text
Browser --> Vite :5173 --> /api proxy --> Spring Boot :8080
```

后端由 Maven 生成独立可执行 JAR，前端由 Vite 生成 `dist/`。
生产环境需要静态托管并将 `/api` 反向代理到后端；首期只说明这个前提，不配置实际生产平台，也不开放通配 CORS。
前端构建不要求后端在线，后端构建不要求 Node.js 或前端产物。

不加入数据库驱动、连接配置或账号。只在实际存在可覆盖配置时提供不含密钥的配置示例；普通启动无需企业环境变量。

### 5. 验证与统一入口

以下命令已接入实现。根入口保留 OpenSpec 脚本，将应用检查显式串入 `npm run check`，不创建第二个任务计划。

| 范围 | 约定命令 | 验证内容 |
| --- | --- | --- |
| 根依赖 | `npm ci` | 现有工具依赖可重复安装 |
| 前端依赖 | `npm --prefix frontend ci` | 前端独立锁文件可重复安装 |
| 后端启动 | `cd backend && ./mvnw spring-boot:run` | 本地独立应用 |
| 前端启动 | `npm --prefix frontend run dev` | Vite 开发服务器与代理 |
| 后端检查 | `cd backend && ./mvnw --batch-mode verify` | 编译、Spotless 格式检查、JUnit 测试、可执行 JAR 打包 |
| 前端检查 | `npm --prefix frontend run check` | ESLint、`vue-tsc --noEmit`、`vitest run`、`vite build` |
| 联调测试 | `npm --prefix frontend run test:e2e` | Playwright 对真实页面、代理、真实后端的最小成功链路 |
| 项目检查 | `npm run check` | 规格、后端检查、前端检查、联调测试，失败立即非零退出 |

根入口的后端脚本面向 macOS/Linux；Windows 可使用 WSL 运行统一入口，原生后端使用 `mvnw.cmd`，不虚称跨平台脚本已验证。

后端测试包含默认与具名响应、去空白、空值、40/41 码点边界及问题响应；至少一个集成测试启动实际 HTTP 服务。Spotless 验证格式，Java 编译提供类型检查，不能将格式检查描述成安全审计。

前端以组件测试和请求层测试覆盖加载、成功、非成功状态、网络异常、无效响应、超时、重试恢复和重复触发限制；使用受控 Promise 与假计时器，不真实等待 5 秒。

Playwright 配置管理自身启动的两个服务：使用已构建 JAR 和已构建前端的 Vite preview，以测试专用端口 18080/15173 及相应 preview 代理运行，不复用未知外部服务器。设置启动就绪与失败超时，端口冲突直接失败，并仅清理本测试创建的进程。preview 代理仅为验收服务，不代表生产代理已部署。

CI 配置 Node.js 24 和公开 JDK 17，安装两套 npm 锁文件依赖以及 Playwright 无头 Chromium 后运行同一 `npm run check`。浏览器安装前提：`npm --prefix frontend exec -- playwright install --only-shell chromium`；CI 增加 `--with-deps` 安装系统库。不存在 JDK 或浏览器时明确报告，不在检查命令中静默安装全局工具或跳过测试。远端 CI 是否实际通过另行记录，不以本地成功代替。

### 6. 先测试再实现

每组接口和页面行为先加入聚焦测试并观察预期失败，再实现最小功能；工具初始化失败不算 RED。
构建与 CI 配置采用解析、命令运行和故意失败验证，不能伪造业务测试。
只有真实联调成功且故障场景测试通过后才把任务标为完成。

## Risks / Trade-offs

- [新增 Java 与浏览器运行前提] → 文档声明工具链，提交 Wrapper，CI 显式准备依赖；缺失时停止并报告。
- [工具文档与发布元数据存在更新时间差] → 本次按公开资料选基线，实现时验证下载、peer 依赖与真实构建，不根据页面标题承诺业务兼容。
- [公开镜像或开发者 Maven settings 可能暗含企业仓库] → 新工程仅声明公开源；在隔离 Maven 本地缓存和公开 settings 的环境验收，不更改用户全局设置。
- [双锁文件需分别安装] → README 和 CI 明确根目录与前端命令；无需为了两个包引入工作区抽象。
- [浏览器联调增加检查耗时] → 只保留一个真实成功链路，其余错误与恢复由聚焦测试覆盖。
- [示例未覆盖生产安全和部署] → 明确不含身份认证、持久化或生产网关配置，不能直接宣称为生产业务框架。

## Migration Plan

1. 审阅本变更后，才创建应用目录、测试与构建配置。
2. 逐步完成 API、页面及真实联调，再扩展统一检查与 CI。
3. 更新 README、架构、工作流程及 OpenSpec 项目上下文，移除“尚无应用”的过时描述；不手工改写官方技能。
4. 完成验收后再同步正式规格并归档，规划完成不等于任务完成。

无已有业务数据与部署迁移。若放弃应用实现，回退本变更引入的应用目录和对应入口改动，保留已有 AI 工程骨架与其他用户改动；不通过破坏性 Git 命令清理。

## References

- [Spring Boot 项目与版本](https://spring.io/projects/spring-boot)
- [Spring Boot 系统要求](https://docs.spring.io/spring-boot/system-requirements.html)
- [Maven 维护版本](https://maven.apache.org/docs/history.html)
- [Java LTS 路线图](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [Vite 入门](https://vite.dev/guide/)
- Vue、Vite、Vitest 元数据：规划时通过 `npm view <package> version engines peerDependencies --json` 查询；精确版本见清单与锁文件，安装和检查结果见任务中的验证证据。现有 npm 锁文件使用公开 `registry.npmmirror.com`，不要求企业凭证，也未修改用户全局源。
