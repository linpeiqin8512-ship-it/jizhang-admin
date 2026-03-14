# Web 后端对接说明（与 Android 统一配置源）

## 数据库连接（可配置，禁止写死）

Web 后端与 Android 使用**同一套「方案 C：统一配置源」**，连接信息**不得**在代码或配置文件中写死。

### 配置优先级

1. **环境变量（生产推荐）**  
   若已设置下列环境变量，则直接使用，不再请求配置 URL：
   - `DB_HOST`：主机（如 cpolar 域名或 IP）
   - `DB_PORT`：端口
   - `DB_NAME`：库名（可选，默认 `AccountBookDB`）
   - `DB_USER`：用户名（可选，默认 `sa`）
   - `DB_PASSWORD`：密码（可选，默认 `123456`）

2. **统一配置 URL（与 Android 一致）**  
   未通过环境变量提供 `DB_HOST` / `DB_PORT` 时，启动时会请求：
   ```
   https://gist.githubusercontent.com/linpeiqin8512-ship-it/ce6d236c694b44d79e108ef85fa54a16/raw/090ae496648aefd1346dda92453a6f8aab747354/db_config.json
   ```
   - 当前返回格式示例：`{"host":"3.tcp.cpolar.top","port":12345}`
   - 若 JSON 中缺少 `dbName`、`user`、`password`，则使用默认值：库名 `AccountBookDB`，用户名 `sa`，密码 `123456`。

### 实现方式

- 启动时由 `DbConfigEnvironmentPostProcessor` 解析环境变量或请求上述 URL，生成 `spring.datasource.url`、`spring.datasource.username`、`spring.datasource.password` 并注入到 Spring 环境，再由 Spring Boot 自动配置数据源。
- 连接字符串格式：`jdbc:sqlserver://{host}:{port};databaseName={dbName};encrypt=true;trustServerCertificate=true;loginTimeout=30`。

### 协同与维护

- **cpolar 隧道换地址**：只需在 Gist 中修改 `db_config.json` 的 `host` 和 `port`，Android 与 Web 下次启动或拉取配置后都会使用新地址，无需改代码。
- **生产环境**：请使用环境变量或密钥管理存储密码，**不要**将带密码的 JSON 或 `.env` 提交到公开仓库。

## 数据库与表结构

- 与 Android 完全一致，请严格遵循 **docs/ANDROID_DB_REFERENCE.md** 中的表名（`Records`、`Users`）与列名（`record_id`、`user_id`、`amount`、`type_name`、`category`、`remark`、`record_date` 等）。
- Web 端对 `Records`、`Users` 的增删改查需与文档中的 INSERT/查询示例保持一致。

## 技术栈

- Spring Boot + MyBatis，连接 SQL Server（Microsoft JDBC 驱动）。
- 配置注入在应用上下文初始化前完成，无需在 `application.properties` 中填写真实连接信息。
