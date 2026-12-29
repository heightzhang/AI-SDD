# Copilot 项目上下文

开始工作前阅读根目录 [AGENTS.md](../AGENTS.md)，并按需阅读它链接的架构、流程和相关 OpenSpec 规格。
它是项目工作约定的唯一入口；此文件不复制另一套规则。

OpenSpec 官方技能由 CLI 以 project scope 生成，位于 `.agents/skills/`。
优先使用与任务匹配的技能，项目上下文及产物规则位于 `openspec/config.yaml`。

当前项目是 Java 17 + Spring Boot 与 Vue 的无数据库骨架，工具链和启动前提见 README。
`npm run check` 包含规格、后端、前端及真实浏览器联调；未执行的检查不得声称通过。
不要声称已安装或执行 Superpowers 官方技能：本骨架只吸收其开发方法。
