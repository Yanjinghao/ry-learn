# 01 概述与 DDL

## 1. 基本概念

- 数据库 DB：存放数据的仓库
- DBMS：管理系统（MySQL）
- SQL：操作关系数据库的语言
- 表：行（记录）+ 列（字段）

关系模型：用表表达实体与关系。

---

## 2. SQL 分类

| 类型 | 作用 | 例子 |
|------|------|------|
| DDL | 定义结构 | CREATE/ALTER/DROP |
| DML | 改数据 | INSERT/UPDATE/DELETE |
| DQL | 查询 | SELECT |
| DCL | 权限 | GRANT/REVOKE |

---

## 3. 库操作

```sql
CREATE DATABASE week1_shop DEFAULT CHARACTER SET utf8mb4;
USE week1_shop;
SHOW DATABASES;
DROP DATABASE xxx; -- 危险
```

字符集优先 `utf8mb4`（支持 emoji）。

---

## 4. 表操作

```sql
CREATE TABLE user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(32) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DESC user;
SHOW CREATE TABLE user;

ALTER TABLE user ADD COLUMN nickname VARCHAR(32);
ALTER TABLE user MODIFY COLUMN nickname VARCHAR(64);
ALTER TABLE user DROP COLUMN nickname;

DROP TABLE user; -- 危险
```

### 常见类型

- 整数：`INT` / `BIGINT`
- 字符串：`VARCHAR(n)` / `CHAR(n)` / `TEXT`
- 小数：`DECIMAL(M,D)`（钱用这个）
- 时间：`DATE` / `DATETIME` / `TIMESTAMP`
- 布尔常用：`TINYINT`

---

## 自测

- [ ] 能独立建库建表
- [ ] 能 ALTER 加字段
- [ ] 知道钱为什么不用 FLOAT
