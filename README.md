# AI_SSD

基于 Harness + OpenSpec + Superpowers 理念的 AI coding 项目骨架。
当前目录就是项目根目录，不再嵌套创建另一个项目，也暂不选择应用语言、框架或数据库。

## 三者如何配合

- **Harness：约束与反馈环境。** 用 `AGENTS.md` 提供上下文入口，用统一检查命令和 CI 提供反馈，用版本化文档承接会话知识。
- **OpenSpec：需求事实源。** 用正式规格记录当前约定，用独立 change 记录提案、规格增量、设计与任务；使用官方 CLI 校验、同步和归档。
- **Superpowers：执行方法。** 先澄清和设计，再拆分小任务；行为变更执行红绿重构，故障先复现和定位，完成前审查并提供验证证据。

OpenSpec 已通过项目本地依赖和官方初始化命令接入。Superpowers 仅采用方法论，
**没有安装其官方插件，也没有复制其技能库**。Harness 在这里指工程机制，不是额外的同名软件包。

## 快速开始

需要 Node.js >= 22.20.0 和 npm。Node.js 目前仅用于开发工具，不代表应用技术栈。

```bash
npm ci
npm run check
npm run spec:list
```

当前 `check` 只执行 OpenSpec 严格校验，**不等于业务测试、构建或 lint 已通过**。
尚无业务代码，也没有占位的“永远成功”测试。引入应用技术栈时，必须增加对应测试、
lint、类型检查和构建命令，并将适用检查串入 `npm run check`。

可在执行 CLI 前设置 `OPENSPEC_TELEMETRY=0` 或 `DO_NOT_TRACK=1` 关闭 OpenSpec 遥测；
初始化和 CI 已禁用遥测。

## 开始第一个需求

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
├── src/                          # 应用源码，暂为空
├── tests/                        # 应用测试，暂为空
├── package.json                  # 本地工具与检查命令
└── package-lock.json             # 可复现依赖
```

## 上游参考

- [OpenSpec](https://github.com/Fission-AI/OpenSpec)
- [Superpowers](https://github.com/obra/superpowers)

本项目的流程文档为项目自有约定，不是上述项目的官方文档或完整替代品。
如需完整 Superpowers 技能，请按其 README 为实际使用的 AI 客户端另行安装；
不要将 Copilot CLI 插件安装命令误当作 VS Code 插件安装方式。
