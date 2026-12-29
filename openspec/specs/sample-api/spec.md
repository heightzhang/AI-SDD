# sample-api Specification

## Purpose

提供一个不依赖持久化存储或外部业务服务的公开示例接口，让开发者能够验证后端请求处理、前后端响应契约与错误路径，并以此作为后续业务接口测试的参考。

## Requirements

### Requirement: Sample greeting response

系统 SHALL 提供 `GET /api/greeting`，以 JSON 返回 `message` 字符串；无 `name` 参数时使用 `World`，有参数时去除首尾空白后生成 `Hello, {name}!`。响应不得依赖数据库或企业私有服务。

#### Scenario: Default greeting

- **WHEN** 客户端不带参数请求 `/api/greeting`
- **THEN** 返回 HTTP 200、JSON 内容类型和 `{"message":"Hello, World!"}`

#### Scenario: Named greeting

- **WHEN** 客户端以 `name=Vue` 请求 `/api/greeting`
- **THEN** 返回 HTTP 200 和 `{"message":"Hello, Vue!"}`

#### Scenario: Surrounding whitespace

- **WHEN** 客户端提交首尾带空白的有效 `name`
- **THEN** 返回的问候语使用去除首尾空白后的名字

### Requirement: Invalid greeting input

系统 SHALL 对显式提供但去除首尾空白后为空或超过 40 个 Unicode 码点的 `name` 返回 HTTP 400 和 `application/problem+json`，包含非空 `title`、`detail` 及数值 `status=400`，不得返回成功问候语或堆栈信息。

#### Scenario: Blank name

- **WHEN** 请求中 `name` 为空字符串或仅包含空白
- **THEN** 返回约定的 400 问题响应，说明名字不得为空

#### Scenario: Name length boundary

- **WHEN** 去除首尾空白后的名字恰有 40 个 Unicode 码点
- **THEN** 请求成功，返回相应的完整问候语

#### Scenario: Name exceeds length limit

- **WHEN** 去除首尾空白后的名字包含 41 个 Unicode 码点
- **THEN** 返回约定的 400 问题响应，说明长度限制，且不包含内部异常细节
