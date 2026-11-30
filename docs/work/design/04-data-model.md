# 数据模型与字段设计

> 本文作为数据库和业务实现的字段依据。

## 1. 模型概览

```text
project 1 --- N project_member
project 1 --- N project_achievement
```

本版使用三张表，不单独建时间线事件表或成果详情表。

## 2. 项目表 `project`

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(100) | NOT NULL | 项目名称 |
| `track` | VARCHAR(50) | NOT NULL | 赛道 |
| `team_name` | VARCHAR(100) | NOT NULL | 团队名称 |
| `status` | VARCHAR(20) | NOT NULL | 项目状态代码 |
| `start_date` | DATE | NULL | 立项日期 |
| `midterm_date` | DATE | NULL | 中期检查日期 |
| `finish_date` | DATE | NULL | 结题日期 |
| `award_date` | DATE | NULL | 获奖日期 |
| `description` | TEXT | NULL | 项目简介 |
| `deleted` | TINYINT | NOT NULL DEFAULT 0 | 逻辑删除 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

索引：

- `idx_project_status_deleted(status, deleted)`
- `idx_project_track_deleted(track, deleted)`
- `idx_project_updated_at(updated_at)`

## 3. 成员表 `project_member`

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `project_id` | BIGINT | NOT NULL, FK | 所属项目 |
| `name` | VARCHAR(50) | NOT NULL | 姓名 |
| `student_no` | VARCHAR(32) | NOT NULL | 学号 |
| `college` | VARCHAR(100) | NOT NULL | 学院 |
| `role` | VARCHAR(20) | NOT NULL | 角色代码 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

约束：

- 唯一索引 `uk_member_project_student(project_id, student_no)`
- 普通索引 `idx_member_project_id(project_id)`
- 外键关联 `project.id`

## 4. 成果标签表 `project_achievement`

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `project_id` | BIGINT | NOT NULL, FK | 所属项目 |
| `type` | VARCHAR(30) | NOT NULL | 成果标签代码 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |

约束：

- 唯一索引 `uk_achievement_project_type(project_id, type)`
- 普通索引 `idx_achievement_project_id(project_id)`
- 外键关联 `project.id`

## 5. 枚举代码

| 类型 | 代码 |
|---|---|
| 项目状态 | `PENDING`、`IN_PROGRESS`、`COMPLETED`、`AWARDED` |
| 成员角色 | `LEADER`、`CORE`、`MEMBER` |
| 成果标签 | `SOFTWARE_COPYRIGHT`、`PATENT`、`COMPETITION_AWARD`、`PAPER`、`OPEN_SOURCE` |

数据库保存代码，页面统一显示中文。

## 6. 计算字段

以下字段不存数据库，由查询或页面计算：

- `leaderName`：`role = LEADER` 的成员姓名。
- `memberCount`：项目成员数量。
- `achievementTypes`：项目成果标签集合。
- `timeline`：由四个日期字段生成的时间线。
- `statusLabel`、`roleLabel`、`achievementLabel`：枚举中文名称。

## 7. 页面字段映射

| 页面区域 | 数据来源 |
|---|---|
| 列表项目名、赛道、团队、状态 | `project` |
| 列表负责人、成员数 | `project_member` 聚合 |
| 列表成果标签 | `project_achievement` 聚合 |
| 统计指标 | `project` + 去重学号统计 |
| 详情基本信息 | `project` |
| 详情成员 | `project_member` |
| 详情时间线 | `project` 的四个日期 |
| 看板分组 | `project.status` |
| Excel 导出 | 列表查询结果 |

## 8. 查询规则

- 所有项目查询默认 `deleted = 0`。
- 关键词匹配 `project.name` 或 `team_name`。
- 赛道和状态精确匹配。
- 成果筛选通过 `EXISTS` 查询 `project_achievement`。
- 列表默认按 `updated_at DESC, id DESC`。
- 成员总人数使用 `COUNT(DISTINCT student_no)`，只统计未删除项目。

## 9. 业务约束

- 每个项目至少 1 名成员。
- 每个项目有且只有 1 名 `LEADER`。
- 同一项目内学号唯一。
- 同一项目内的成果标签不能重复。
- 填写中期、结题或获奖日期时，立项日期必填。
- 立项日期不得晚于中期或结题日期。
- 中期日期不得晚于结题日期。
- `IN_PROGRESS` 必须填写立项日期。
- `COMPLETED` 必须填写立项和结题日期。
- `AWARDED` 必须填写立项、结题、获奖日期，并至少有一个成果标签。

## 10. 关键决策

- 项目逻辑删除，成员和成果数据保留。
- 不建时间线事件表，时间线由日期字段动态生成。
- 成果只存固定标签，不建成果详情子表。
- 赛道使用自由文本，输入时提供已有值建议。

## 11. 下一步

路由与交互规则已完成，见 `05-路由与交互规则.md`。

