# Copilot 项目上下文

开始工作前阅读根目录 [AGENTS.md](../AGENTS.md)，并按需阅读它链接的架构、流程和相关 OpenSpec 规格。
它是项目工作约定的唯一入口；此文件不复制另一套规则。

OpenSpec 官方技能由 CLI 以 project scope 生成，位于 `.agents/skills/`。
优先使用与任务匹配的技能，项目上下文及产物规则位于 `openspec/config.yaml`。

当前项目尚无应用技术栈。`npm run check` 仅校验规格，不能报告为业务测试通过。
不要声称已安装或执行 Superpowers 官方技能：本骨架只吸收其开发方法。
