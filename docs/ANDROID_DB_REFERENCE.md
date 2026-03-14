# Android 端数据库参考（与 Web 共用）

本文档约定 Android 与 Web 后端共用的 SQL Server 库、表名与列名，**严禁在 Web 端自创表名或列名**。

## 数据库

- **数据库名**：`AccountBookDB`
- **数据库类型**：SQL Server

## 表结构

### 表：`Records`（账单）

| 列名          | 类型说明        | 说明     |
|---------------|-----------------|----------|
| record_id     | int, 主键       | 自增 ID  |
| user_id       | int             | 用户 ID  |
| amount        | float/decimal   | 金额，支出为负、收入为正 |
| type_name     | nvarchar        | 类型：`N'支出'` / `N'收入'` |
| category      | nvarchar        | 分类     |
| remark        | nvarchar        | 备注     |
| record_date   | datetime        | 记录时间 |

**查询示例（与 Android 一致）：**

```sql
-- 按时间倒序分页
SELECT record_id, user_id, amount, type_name, category, remark,
       CONVERT(varchar(19), record_date, 120) AS record_date
FROM [Records]
ORDER BY record_date DESC, record_id DESC
OFFSET @offset ROWS FETCH NEXT @pageSize ROWS ONLY;
```

**插入示例：**

```sql
INSERT INTO [Records] (user_id, amount, type_name, category, remark, record_date)
VALUES (@userId, @amount, @typeName, @category, @remark, @recordDate);
```

### 表：`Users`（用户）

| 列名     | 类型说明   | 说明       |
|----------|------------|------------|
| user_id  | int, 主键  | 自增 ID    |
| username | nvarchar   | 账号       |
| password | nvarchar   | 密码       |
| nickname | nvarchar   | 昵称       |
| role     | int        | 角色：0=超级管理员，其他见业务约定 |
| parent_id| int, 可空  | 关联家长 ID |

**查询示例：**

```sql
SELECT user_id, username, nickname, role, parent_id
FROM [Users]
WHERE username = @username AND password = @password AND role = 0;
```

## 约定

- 所有表名、列名以本文档为准，Web 端 MyBatis XML 中必须使用 `[Records]`、`[Users]` 及上述列名。
- 日期时间在 SQL Server 中为 `datetime`，输出给前端时可格式化为 `yyyy-MM-dd HH:mm:ss`（如 `CONVERT(varchar(19), record_date, 120)`）。
