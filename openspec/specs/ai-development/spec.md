# AI development workflow

## Purpose

定义本项目的 AI coding 工程约定，使需求、实现步骤、检查证据与长期知识可以被复用和核对。
本规格描述开发机制，不声明存在业务功能或已安装完整 Superpowers 插件。

## Requirements

### Requirement: Shared project context

项目 SHALL 使用根目录 AGENTS.md 作为共享工作入口，并通过 Copilot 入口指向同一套约定。

#### Scenario: An agent starts a task

- **WHEN** AI 开始处理项目任务
- **THEN** 它先读取共享入口，并按需读取相关架构、流程与规格，而非凭空假设应用技术栈

### Requirement: Specification-driven behavior changes

开发者与 AI SHALL 在实现新功能、可观察行为变更或重大重构前维护对应 OpenSpec change，
记录范围、场景、设计及可验证任务；无行为影响的小修可以使用轻量流程。

#### Scenario: A new capability is requested

- **WHEN** 用户提出新的业务能力
- **THEN** 实现前先对齐需求与设计，并在同一个 change 中维护规格增量和任务清单

#### Scenario: A documentation typo is corrected

- **WHEN** 改动仅修正文档拼写且不改变行为
- **THEN** 可以直接修正并执行适当检查，而不强制创建完整提案

### Requirement: Reproducible validation entry point

项目 SHALL 提供锁定依赖和统一检查入口 `npm run check`，覆盖 OpenSpec 严格校验、后端静态检查、测试与可执行包构建，以及前端 lint、类型检查、行为测试与生产构建；本地与 CI 使用同一入口，任何检查失败都以非零退出码报告。

#### Scenario: The initial scaffold is checked

- **WHEN** 按文档安装项目和前端依赖并准备声明的 JDK 后运行 `npm run check`
- **THEN** 入口运行官方 OpenSpec 严格校验及前后端所有声明的检查，不把仅规格通过报告为整体通过

#### Scenario: Application behavior is first implemented

- **WHEN** 首次加入应用代码
- **THEN** 同时加入真实测试及适用的静态检查与构建，并将它们接入统一检查入口

#### Scenario: A check fails

- **WHEN** 规格、任一应用测试、静态检查或构建失败
- **THEN** 统一入口以非零退出码退出，CI 不得忽略该失败或将其报告为成功

### Requirement: Evidence-based delivery

AI SHALL 对行为变更采用先失败测试再最小实现的方式，在完成前核对验收条件并报告实际验证证据，
不得将规格校验、未执行的测试或未安装的插件描述为业务验证通过。

#### Scenario: A behavior change is verified

- **WHEN** 实现新的可测试行为或修复缺陷
- **THEN** 先观察针对该行为的测试因预期原因失败，再实现并运行相关测试确认通过

#### Scenario: Verification cannot run

- **WHEN** 环境或依赖导致必要验证无法执行
- **THEN** 明确报告阻塞与未验证范围，而不是宣称全部通过

#### Scenario: A change is archived

- **WHEN** 准备归档已实现的 change
- **THEN** 先确认任务和验收完成，同步正式规格，归档后重新运行统一检查

### Requirement: Independent application development

项目 SHALL 提供独立启动前后端的命令、公开依赖源、锁定的工具链说明及后端构建包装器；在具备公开网络和声明工具链的环境中，无需数据库、企业私有依赖、制品仓库凭证或 Git 子模块即可完成依赖安装与本地联调。

#### Scenario: Fresh checkout

- **WHEN** 开发者在具备声明前置条件的环境中按 README 安装依赖并分别启动前后端
- **THEN** 可以从前端页面访问真实后端示例接口，不需要安装全局 Maven 或提供企业配置

#### Scenario: Backend only build

- **WHEN** 开发者从后端目录调用提交的构建包装器执行验证与打包
- **THEN** 无需先启动或构建前端，即可生成可独立运行的后端包

#### Scenario: Frontend only build

- **WHEN** 开发者安装前端锁文件依赖后执行前端生产构建
- **THEN** 无需后端正在运行，即可生成静态资源；运行时 API 连接要求另行明确说明

#### Scenario: Missing prerequisites

- **WHEN** 构建所需 JDK 或 Node.js 不满足声明要求
- **THEN** 相关命令明确失败，文档说明正确的工具链要求，不以跳过测试或构建掩盖问题
