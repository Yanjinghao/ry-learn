# 07 SQL 优化要点

## 插入

- 批量 insert 比一条条快
- 事务中批量提交
- 主键尽量顺序，减少页分裂

## 主键

- 用自增/有序，避免随机 UUID 当聚簇主键导致频繁页分裂（了解）

## ORDER BY / GROUP BY

- 尽量利用索引顺序，避免 `Using filesort`
- 与 WHERE 联合索引设计一起考虑

## LIMIT 深分页

`LIMIT 100000, 10` 成本高；可用「记下上次最大 id」关键翻页：

```sql
WHERE id > last_id ORDER BY id LIMIT 10
```

## COUNT

- `COUNT(*)` 在 InnoDB 要统计；大表近似可用计数表/缓存
- `COUNT(列)` 不统计 NULL

## UPDATE

- WHERE 走索引，避免锁升级/锁更多行
- 不要无条件更新

---

## 自测

- [ ] 能说出深分页一个优化思路
- [ ] 知道无 WHERE 的 UPDATE/DELETE 的危害
