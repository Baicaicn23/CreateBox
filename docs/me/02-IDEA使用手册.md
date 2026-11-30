# IDEA 使用手册

> 按 macOS 默认快捷键编写。Windows/Linux 可在 `Settings > Keymap` 查看对应快捷键。  
> 本项目只需要掌握运行、测试、调试和 Maven 刷新，不需要研究所有 IDEA 功能。

## 0. Java、JDK、JRE、JVM 的区别

- **Java**：编程语言及其规范。
- **JDK**：Java Development Kit，开发工具包，包含编译器和运行环境。
- **JRE**：Java 运行环境，主要负责运行已编译的程序。现代 JDK 已包含运行能力。
- **JVM**：Java 虚拟机，执行 `.class` 字节码。

关系可以简单理解为：

```text
JDK = 开发工具（javac、java 等）+ JRE
JRE = JVM + 标准类库
```

代码流程：

```text
Project.java --javac--> Project.class --JVM--> 运行结果
```

开发项目时安装 JDK，不需要单独安装一个叫“Java”的软件。IDEA 中的 SDK 指向的就是某个 JDK。

## 1. 开始前安装

| 软件 | 要求 | 说明 |
|---|---|---|
| IntelliJ IDEA | Ultimate 优先 | Ultimate 内置 Spring Boot 和 Database 工具 |
| JDK | 17 | Temurin、Azul Zulu、Microsoft OpenJDK 均可 |
| Maven | IDEA 自带即可 | 后续项目会用 `mvnw`，不需要系统 Maven |
| MySQL | 8.x | 到数据库阶段再安装 |
| MySQL Workbench | 可选 | 不想用 IDEA 数据库工具时使用 |
| Git | 可选 | 暂时不是本阶段必需 |

IDEA Community 可以写普通 Java/Maven 项目，但 Spring Boot 和数据库工具体验较差。如果已经安装 Community，不强制更换，后续数据库操作可用 MySQL Workbench。

检查 JDK：

```bash
java -version
```

看到 Java 17 最好；如果提示找不到 Java，先看下面的说明。

### 系统 Java 和 IDEA 项目 SDK 的区别

- IDEA 下载的 JDK 可以只给当前项目使用，不一定会自动加入终端 `PATH`。
- 因此终端 `java -version` 失败，不代表 IDEA 项目不能用。
- 以 `Project Structure > Project > SDK` 中是否显示有效的 17 为准。
- 如果下载中断：删除不完整的 SDK，再点 `SDKs > + > Download JDK` 重新下载。

## 2. 第一次打开项目

1. 打开 IDEA。
2. 选择 `File > Open`。
3. 打开项目根目录 `01-CreateBox`，不要只打开 `docs` 子目录。
4. 如果提示信任项目，选择信任。
5. 等待 IDEA 下载 Maven 依赖并完成索引。

JDK 配置：

1. 打开 `File > Project Structure`。
2. 在 `Project` 中选择 JDK 17。
3. Language level 选择 17。
4. 没有 JDK 时，在 `SDKs > + > Download JDK` 中选择任意 JDK 17。

编码配置建议：

- `Settings > Editor > File Encodings` 全部设为 UTF-8。
- Maven 默认使用 IDEA 自带版本即可。

## 3. 运行项目

1. 打开 Spring Boot 启动类。
2. 点击 `main` 方法左侧的绿色三角。
3. 选择 `Run`。
4. 在 Run 窗口看到 Tomcat 启动和端口号。
5. 浏览器访问 `http://localhost:8080/`。

常用快捷键：

| 操作 | macOS |
|---|---|
| 运行 | `Ctrl + R` |
| 调试 | `Ctrl + D` |
| 停止 | `Cmd + F2` |
| 打开 Run 窗口 | `Cmd + 4` |
| 打开 Terminal | `Option + F12` |

如果快捷键不同，以 Run 窗口顶部的绿色按钮和红色停止按钮为准。

## 4. 运行测试

- 点击测试类或测试方法左侧绿色三角。
- 或打开 Maven 工具窗口，执行 `Lifecycle > test`。
- 项目生成后可用 `./mvnw -q clean test`；没有系统 Maven 也能运行。

失败时先看最上面第一条异常和相关测试方法，不要从整段日志最后一行开始猜。

## 5. 调试

1. 在代码行号左侧点击，添加红色断点。
2. 使用 Debug 启动项目。
3. 浏览器触发对应请求。
4. 程序停在断点后，用 Debug 窗口查看变量和调用栈。

关键操作：

| 操作 | macOS |
|---|---|
| 添加/取消断点 | `Cmd + F8` |
| 查看所有断点 | `Cmd + Shift + F8` |
| 单步跳过 | `F8` |
| 单步进入 | `F7` |
| 计算表达式 | `Option + F8` |
| 打开 Debug 窗口 | `Cmd + 5` |

学习阶段优先用调试器确认：

- Controller 收到的参数是什么。
- Service 拿到的数据是什么。
- Mapper 返回了什么。
- 页面最终拿到什么模型数据。

## 6. 最常用快捷键

| 操作 | macOS |
|---|---|
| 全局搜索 | 连按两次 `Shift` |
| 查找文件 | `Cmd + Shift + O` |
| 查找类 | `Cmd + O` |
| 全局搜索文本 | `Cmd + Shift + F` |
| 查找动作/设置 | `Cmd + Shift + A` |
| 最近文件 | `Cmd + E` |
| 跳转定义 | `Cmd + B` |
| 查找使用位置 | `Option + F7` |
| 返回上一个位置 | `Cmd + [` |
| 格式化代码 | `Cmd + Option + L` |
| 重命名 | `Shift + F6` |
| 生成代码 | `Cmd + N` |
| 注释/取消注释 | `Cmd + /` |
| 打开 Project 窗口 | `Cmd + 1` |

## 7. Maven 与依赖

- Maven 负责下载依赖、编译、测试和打包，不负责运行 Java 代码。
- IDEA 内置 Maven，打开项目后可以直接在 Maven 工具窗口执行生命周期命令。
- Spring Boot 项目会带 `mvnw`，它使用项目指定版本，不需要系统安装 `mvn`。
- 因此 `mvn: command not found` 只表示终端没有全局 Maven，不影响 IDEA 或 `mvnw`。
- 修改 `pom.xml` 后，点击右上角出现的 Maven 刷新图标。
- 或打开 Maven 工具窗口，点击 `Reload All Maven Projects`。
- 如果出现 `Cannot resolve symbol`，先检查 JDK 和 Maven 是否刷新成功。
- 终端提示 `mvn: command not found` 时，不影响 IDEA 使用；优先使用 Maven 工具窗口或 `./mvnw`。
- 不要手动修改 `target/` 或 IDEA 的 `out/` 目录。
- `.idea/` 是 IDEA 自动生成的项目配置，不要手写代码进去。

## 7.1 数据库环境变量

当前应用需要数据库密码才能启动。

在 IDEA 中文界面中操作：

1. 打开右上角运行配置下拉框。
2. 点击“编辑配置…”。
3. 左侧选择“Spring Boot → CreateBoxApplication”。
4. 点击“修改选项(M)”。
5. 勾选“环境变量”。
6. 在出现的输入框中填写：

   ```text
   DB_PASSWORD=你的本机数据库密码
   ```

7. 点击“应用”，再点击“确定”。
8. 启动前确认 MySQL 服务已运行。

“有效配置文件”一栏不需要填写。不要把密码写入 `application.yml` 或提交到 Git。

## 8. 数据库工具

IDEA Ultimate：

1. 打开右侧 `Database` 工具窗口。
2. 添加 MySQL 数据源。
3. 填写 host、port、database、username、password。
4. 先点 `Test Connection`。
5. 成功后即可执行 SQL。

IDEA Community：

- 使用 MySQL Workbench 或命令行客户端。
- 不要把数据库密码提交到仓库。

## 9. 常见问题

| 问题 | 先检查 |
|---|---|
| 项目无法运行 | JDK 是否为 17、启动类是否在正确包下 |
| 终端找不到 Java | IDEA 内 SDK 是否完整；项目内可先直接运行 |
| Maven 依赖标红 | 刷新 Maven、检查网络和 `pom.xml` |
| 终端找不到 Maven | 使用 IDEA Maven 工具窗口或 `./mvnw` |
| 端口被占用 | 停掉旧进程或修改 `server.port` |
| 页面 404 | Controller 路由、模板路径、访问 URL |
| CSS 不生效 | 静态资源路径、浏览器缓存、Network 面板 |
| 测试通过但页面错误 | 查看 Run 窗口异常和浏览器实际请求 |

向 AI 提问时，只给：

- 当前任务卡。
- 出错文件和最小相关代码。
- 完整异常堆栈。
- 你执行的命令和预期结果。

不要一次粘贴整个项目。

## 10. 当前要求

现在不需要安装 MySQL，也不需要配置数据库。

先完成两条检查：

1. `Project Structure > Project > SDK` 显示完整的 JDK 17，且没有红色错误。
2. IDEA 能正常打开项目根目录。

终端没有 `mvn` 不阻塞开发；编码阶段优先在 IDEA 内运行，或使用项目自带的 `mvnw`。

