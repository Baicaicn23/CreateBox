# CreateBox

科创竞赛项目档案管理系统。

用于统一维护竞赛项目、团队成员、进度、成果和关键时间节点，支持筛选、看板查看与 Excel 导出。

> 当前状态：核心功能已完成，通过全流程测试，可本地运行。

> GitHub 仓库：<https://github.com/Baicaicn23/CreateBox>

## 核心功能

- 项目 CRUD 与多成员管理
- 赛道、状态、关键词和成果筛选
- 进度看板与项目时间线
- 统计概览
- Excel 项目清单导出
- 档案式响应式界面

## 已知限制

- 暂无登录和权限控制。
- 暂无附件上传和复盘笔记。
- 看板不支持拖拽修改状态。

## 技术栈

Java 17 · Spring Boot 3 · MyBatis-Plus · MySQL 8 · Thymeleaf · Maven · EasyExcel

## 文档

- [公开项目文档](docs/public/README.md)
- [全部文档导航](docs/README.md)

## 本地运行

需要 JDK 17 和 MySQL 8.x。

初始化数据库：

```bash
mysql -u createbox_app -p createbox < db/schema.sql
mysql -u createbox_app -p createbox < db/seed.sql
```

启动应用需要设置数据库密码：

```bash
DB_PASSWORD=你的数据库密码 ./mvnw spring-boot:run
```

启动后访问 <http://localhost:8080/>，使用 `Ctrl+C` 停止应用。

运行测试：

```bash
./mvnw -q clean test
```

