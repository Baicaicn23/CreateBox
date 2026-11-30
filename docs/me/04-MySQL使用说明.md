# MySQL 使用说明

> 当前机器已通过 Homebrew 安装 MySQL 8.4.13.1。

## 1. 已安装内容

- Homebrew：`/opt/homebrew`
- MySQL：`/opt/homebrew/opt/mysql@8.4`
- 数据目录：`/opt/homebrew/var/mysql`
- 服务名：`mysql@8.4`

## 2. 常用命令

```bash
brew services start mysql@8.4
brew services stop mysql@8.4
brew services list
mysql --version
```

登录数据库：

```bash
mysql -u createbox_app -p createbox
```

## 3. 已创建资源

- 数据库：`createbox`
- 用户：`createbox_app`
- 字符集：`utf8mb4`
- 排序规则：`utf8mb4_0900_ai_ci`

数据库密码只用于本机开发，不写入仓库。

## 4. 项目连接参数

```text
DB_URL=jdbc:mysql://127.0.0.1:3306/createbox
DB_USERNAME=createbox_app
DB_PASSWORD=本机数据库密码
```

## 5. 验证

- `brew services list` 显示 `mysql@8.4 started`
- `mysql -u createbox_app -p createbox` 可以登录
- `SELECT DATABASE();` 返回 `createbox`

