# 04 多表查询与子查询

## 1. 连接类型

### 内连接

```sql
SELECT o.id, u.username
FROM orders o
INNER JOIN user u ON o.user_id = u.id;
```

只返回两边匹配的行。

### 外连接

```sql
-- 左表全保留
SELECT ... FROM a LEFT JOIN b ON a.x = b.x;
```

右连接较少用，可改写成左连接。

### 自连接

同一张表起两个别名，如员工与领导。

### UNION

合并结果集；`UNION` 去重，`UNION ALL` 不去重。列数类型要对齐。

---

## 2. 子查询

| 类型 | 返回 | 典型用法 |
|------|------|----------|
| 标量 | 单值 | `WHERE price > (SELECT AVG(price) FROM product)` |
| 列 | 一列多行 | `WHERE id IN (SELECT ...)` |
| 行 | 一行多列 | 少用，比较元组 |
| 表 | 多行多列 | `FROM (SELECT ...) t` |

能 JOIN 就 JOIN 往往更清晰；子查询适合「先算再滤」。

---

## 3. 练习场景

- 订单 + 用户名
- 订单明细 + 商品名 + 单价
- 查「从未下单的用户」（`NOT IN` / `LEFT JOIN ... IS NULL`）

---

## 自测

- [ ] 能手写 INNER JOIN / LEFT JOIN
- [ ] 能写一个 IN 子查询
- [ ] 知道笛卡尔积通常是漏了 ON 条件
