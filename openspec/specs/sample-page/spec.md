# sample-page Specification

## Purpose

通过一个最小页面呈现真实后端请求的完整生命周期，使开发者能直观看到前后端联调结果，在请求失败时得到明确反馈，并可用自动化测试验证页面的恢复行为。

## Requirements

### Requirement: Initial greeting request

页面 SHALL 在打开时请求同源路径 `/api/greeting`，请求期间显示可被辅助技术感知的加载状态，成功后将响应中的 `message` 作为文本展示，且不得用本地固定问候语替代真实响应。

#### Scenario: Loading response

- **WHEN** 页面发起请求但尚未收到结果
- **THEN** 页面显示加载状态，且不显示成功结果或失败提示

#### Scenario: Successful response

- **WHEN** 接口返回 HTTP 200 和有效的 `message` 字符串
- **THEN** 页面结束加载并以文本展示返回内容，不将其解释为 HTML

### Requirement: Request failure recovery

页面 SHALL 对网络错误、非成功 HTTP 状态、无效 JSON 或缺失有效 `message` 的响应显示明确且可被辅助技术感知的错误，结束加载并提供重试操作；不得把失败处理成成功或无限等待。

#### Scenario: Backend is unavailable

- **WHEN** 后端不可达或响应非成功状态
- **THEN** 页面展示请求失败提示和重试操作，而不是默认成功内容

#### Scenario: Invalid response

- **WHEN** 返回内容不是有效 JSON，或 `message` 不存在、不是字符串或为空
- **THEN** 页面报告响应无效，不渲染伪造结果

#### Scenario: Request times out

- **WHEN** 一次请求在 5 秒内未完成
- **THEN** 页面取消等待，展示超时错误并允许用户重试

#### Scenario: Retry succeeds

- **WHEN** 请求失败后用户触发重试，且接口恢复正常
- **THEN** 清除旧错误，显示新的加载状态，并在成功后展示新的后端结果

#### Scenario: Duplicate retry is prevented

- **WHEN** 请求仍在进行
- **THEN** 不允许用户重复触发重试而产生并发重复请求
