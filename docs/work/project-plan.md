# CreateBox 项目规划（内部）

> 科创竞赛项目档案管理系统。  
> 目标：完成项目、成员、成果、筛选、看板、时间线和 Excel 导出的完整闭环。  
> 本文件给你本人和指导之用。具体开发只阅读 `docs/work/CURRENT.md` 和相关设计文档。

## 1. 范围

### P0 基础闭环

- 项目新增、编辑、删除、详情。
- 项目字段：名称、赛道、团队、状态、立项/中期/结题/获奖日期、简介。
- 成员：姓名、学号、学院、角色。
- 关键词、赛道、状态、成果标签筛选。
- 分页查询。

### P1 展示增强

- 待立项、进行中、已结题、已获奖四栏看板。
- 项目详情时间线。
- 成果标签：软著、专利、竞赛奖项、论文、开源项目。
- 统计：项目总数、进行中、已获奖、成员总人数。

### P2 进阶功能

- 按当前筛选条件批量导出 Excel。

### 本版不做

- 登录、权限、多租户。
- 附件上传。
- 拖拽看板。
- 复盘笔记。
- 前后端分离。
- 字典管理后台。

## 2. 技术栈

| 部分 | 选择 |
|---|---|
| 语言 | Java 17 |
| 后端 | Spring Boot 3.x |
| 持久层 | MyBatis-Plus 3.5.x |
| 数据库 | MySQL 8.x |
| 页面 | Thymeleaf + 原生 HTML/CSS |
| 校验 | Jakarta Validation + Service 校验 |
| Excel | EasyExcel |
| 构建 | Maven |

## 3. 核心业务规则

### 项目状态

| 代码 | 名称 |
|---|---|
| `PENDING` | 待立项 |
| `IN_PROGRESS` | 进行中 |
| `COMPLETED` | 已结题 |
| `AWARDED` | 已获奖 |

### 成员

- 角色：`LEADER` 负责人、`CORE` 核心成员、`MEMBER` 普通成员。
- 每个项目至少 1 名成员，且必须只有 1 名负责人。
- 同一项目内学号不能重复。
- 同一学生可以参与多个项目。
- 成员总人数按学号去重统计。

### 成果标签

- `SOFTWARE_COPYRIGHT` 软著
- `PATENT` 专利
- `COMPETITION_AWARD` 竞赛奖项
- `PAPER` 论文
- `OPEN_SOURCE` 开源项目

一个项目可选多个标签，同一标签不能重复。

### 日期与状态

- 填写中期、结题或获奖日期时，必须填写立项日期。
- 立项日期不得晚于中期或结题日期。
- 中期日期不得晚于结题日期。
- 获奖日期不得早于立项日期。
- `IN_PROGRESS` 必须有立项日期。
- `COMPLETED` 必须有立项和结题日期。
- `AWARDED` 必须有立项、结题、获奖日期，并至少有一个成果标签。

### 删除

- 项目使用逻辑删除。
- 成员和成果数据保留。
- 列表、看板、统计、导出只查未删除项目。

## 4. 数据模型

### `project`

- `id`、`name`、`track`、`team_name`、`status`
- `start_date`、`midterm_date`、`finish_date`、`award_date`
- `description`、`deleted`、`created_at`、`updated_at`

### `project_member`

- `id`、`project_id`、`name`、`student_no`、`college`、`role`
- 唯一约束：`project_id + student_no`

### `project_achievement`

- `id`、`project_id`、`type`
- 唯一约束：`project_id + type`

## 5. 页面

| 页面 | 路由 |
|---|---|
| 项目列表 | `GET /projects` |
| 进度看板 | `GET /projects/board` |
| 新增项目 | `GET /projects/new` |
| 新增提交 | `POST /projects` |
| 项目详情 | `GET /projects/{id}` |
| 编辑页面 | `GET /projects/{id}/edit` |
| 编辑提交 | `POST /projects/{id}` |
| 删除项目 | `POST /projects/{id}/delete` |
| Excel 导出 | `GET /projects/export` |

## 6. 开发顺序

| 阶段 | 内容 |
|---|---|
| 需求与页面设计 | 需求、页面地图、线框图 |
| 项目骨架 | Spring Boot、Thymeleaf、首页 |
| 数据模型设计 | 数据字典、表结构 |
| 路由与交互规则 | 路由、参数、表单、错误和跳转规则 |
| 开发任务拆分 | 可独立验收的开发任务 |
| 数据库与第一条查询 | 建表、连接、只读链路 |
| 项目详情 | 根据 ID 查询和展示 |
| 项目新增与编辑 | 表单、校验、保存 |
| 成员与成果 | 一对多关联数据 |
| 筛选、分页与统计 | 查询条件和统计指标 |
| 看板与时间线 | 四栏看板和日期节点 |
| Excel 导出 | 按筛选条件导出 |
| 测试与交付 | 测试、文档和演示 |

## 7. 完成标准

- 项目、成员、成果可完整维护。
- 组合筛选和分页结果正确。
- 看板、时间线、统计与数据一致。
- 删除后所有查询口径一致。
- Excel 导出与当前筛选结果一致。
- 核心业务规则有测试或明确的手工验收记录。
- 能解释一次请求从页面到数据库再返回页面的完整链路。

## 8. 学习重点

重点掌握：

- Java、Spring MVC、Service、事务、异常和参数绑定。
- MySQL 表关系、约束、索引、SQL、分页和关联查询。
- 页面与后端之间的数据契约、联调和排错。

前端只掌握：

- Thymeleaf 如何渲染数据。
- 表单如何提交、错误如何回显、保存后如何跳转。
- 如何用浏览器开发者工具定位请求问题。

CSS、布局、配色和动效可以交给 AI。

