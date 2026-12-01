# 06 Web 课内的 MySQL（Day06～08）

## 定位

够支撑 CRUD 项目的 SQL。更深入的索引/锁见 `../sql/`。

---

## 1. SQL 四类

- **DDL**：建库建表、改结构
- **DML**：增删改数据
- **DQL**：查
- **DCL**：用户权限

---

## 2. 建表要点

- 主键、自增
- 类型：`BIGINT`、`VARCHAR`、`INT`、`DECIMAL`、`DATETIME`、`TINYINT`
- 非空、默认值、注释

---

## 3. 查询骨架

```sql
SELECT ...
FROM ...
WHERE ...
GROUP BY ...
HAVING ...
ORDER BY ...
LIMIT offset, size;
```

分页：`LIMIT (pageNum-1)*pageSize, pageSize`

---

## 4. 多表设计

| 关系 | 典型 |
|------|------|
| 一对多 | 分类 → 商品；用户 → 订单 |
| 一对一 | 较少，用户 ↔ 扩展资料 |
| 多对多 | 用户 ↔ 角色（中间表） |

外键可在库里建，也可应用层保证一致性。

---

## 5. 多表查询

- 内连接：两表匹配才返回
- 左外连接：左表全保留
- 子查询：标量/列/行/表

订单列表带用户名、明细带商品名 → `JOIN`（你项目已练过）。

---

## 自测

- [ ] 能手写分页 SQL
- [ ] 能写一对多的两表 JOIN
- [ ] 知道何时用 LEFT JOIN
