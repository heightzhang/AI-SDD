# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
