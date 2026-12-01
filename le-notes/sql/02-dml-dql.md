# 02 DML 与 DQL

## 1. DML

```sql
INSERT INTO user(username, password) VALUES ('tom', 'x');

UPDATE user SET nickname = '汤姆' WHERE id = 1;

DELETE FROM user WHERE id = 1;
-- 无 WHERE 会删全表，极度危险
```

`TRUNCATE` 清空表（DDL 色彩，不可回滚细节因引擎而异）——慎用。

---

## 2. DQL 基础

```sql
SELECT id, username AS name FROM user;
SELECT DISTINCT status FROM user;
```

### WHERE 条件

`=` `<>` `>` `<` `>=` `<=`  
`AND` `OR` `NOT`  
`IN` `BETWEEN` `LIKE '%x%'`  
`IS NULL` / `IS NOT NULL`（不能用 `= NULL`）

---

## 3. 聚合与分组

```sql
SELECT status, COUNT(*) AS cnt
FROM user
GROUP BY status
HAVING cnt > 10;
```

- `WHERE`：分组前过滤行
- `HAVING`：分组后过滤聚合结果

聚合函数：`COUNT` `SUM` `AVG` `MAX` `MIN`

---

## 4. 排序与分页

```sql
SELECT * FROM product ORDER BY price DESC, id ASC;

SELECT * FROM product LIMIT 10 OFFSET 20;
-- 或 LIMIT 20, 10  （偏移, 条数）注意方言写法
```

页码换算：`offset = (pageNum - 1) * pageSize`

---

## 5. SELECT 逻辑顺序（记忆）

```text
FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY → LIMIT
```

所以 WHERE 里不能用 SELECT 列表里的别名（多数场景）。

---

## 自测

- [ ] 能写带条件的更新/删除
- [ ] 能区分 WHERE 与 HAVING
- [ ] 能写分页查询
