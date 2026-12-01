# 03 函数与约束

## 1. 常用函数（会查、会用）

### 字符串

`CONCAT` `LENGTH`/`CHAR_LENGTH` `SUBSTRING` `TRIM` `UPPER`/`LOWER` `REPLACE`

### 数值

`ROUND` `CEIL` `FLOOR` `ABS`

### 日期

`NOW` `CURDATE` `DATE_FORMAT` `DATEDIFF`  
Java 侧也可用 `LocalDateTime`，库内函数按需。

### 流程

```sql
SELECT IF(status = 1, '启用', '禁用');
SELECT CASE status WHEN 1 THEN '启用' ELSE '禁用' END;
```

---

## 2. 约束

| 约束 | 作用 |
|------|------|
| PRIMARY KEY | 主键，唯一且非空 |
| UNIQUE | 唯一 |
| NOT NULL | 非空 |
| DEFAULT | 默认值 |
| FOREIGN KEY | 外键，引用另一表 |

### 外键删除/更新行为（概念）

- `RESTRICT`/`NO ACTION`：有引用则禁止删父行
- `CASCADE`：级联删改
- `SET NULL`：子行外键置空

业务系统常在应用层维护关系；面试仍要能说清外键作用。

---

## 自测

- [ ] 能用 CONCAT/LIKE 做模糊名查询
- [ ] 能解释主键与唯一索引差别
- [ ] 能说出外键的用途
