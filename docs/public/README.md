# CreateBox 项目文档

## 1. 项目介绍

CreateBox 是一个科创竞赛项目档案管理系统，用于登记和维护项目、团队成员、进度、成果和关键时间节点。

目标是把分散的竞赛项目信息整理成可查询、可展示、可导出的统一档案。

## 2. 核心功能

- 项目新增、编辑、删除和详情查看。
- 多成员及角色管理。
- 按关键词、赛道、状态和成果筛选。
- 项目进度看板。
- 项目关键节点时间线。
- 项目统计概览。
- 按筛选条件导出 Excel。

## 3. 技术栈

- Java 17
- Spring Boot 3
- MyBatis-Plus
- MySQL 8
- Thymeleaf
- Maven
- EasyExcel

## 4. 架构

```text
Browser
  -> Spring MVC Controller
  -> Service
  -> MyBatis-Plus Mapper
  -> MySQL
  -> Thymeleaf
  -> Browser
```

## 5. 当前状态

核心功能已完成，可在本地运行。

- 项目新增、编辑、删除和详情查看。
- 项目成员与成果标签维护。
- 项目筛选、分页和统计。
- 进度看板与项目时间线。
- 按筛选条件导出 Excel。
- 统一的档案式响应式界面，支持桌面与手机浏览。
- 自动化测试和完整业务流程验收。

## 6. 本地运行

需要 JDK 17、MySQL 8.x 和 Maven Wrapper。

初始化数据库：

```bash
mysql -u createbox_app -p createbox < db/schema.sql
mysql -u createbox_app -p createbox < db/seed.sql
```

启动应用：

```bash
DB_PASSWORD=你的数据库密码 ./mvnw spring-boot:run
```

访问 <http://localhost:8080/projects>。

## 7. 路线

1. 项目骨架。
2. 数据库和第一条查询。
3. 项目详情、新增、编辑、删除。
4. 成员和成果标签。
5. 筛选、分页和统计。
6. 看板和时间线。
7. Excel 导出。
8. 测试和演示发布。

