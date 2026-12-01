# 06 存储引擎与索引（进阶核心）

## 1. 存储引擎

- **InnoDB**（默认）：事务、行级锁、外键、崩溃恢复 → 业务表首选
- MyISAM：旧引擎，表锁，不支持事务
- Memory：内存表，临时场景

---

## 2. 索引是什么

帮助快速查找的数据结构。InnoDB 主键索引是 **聚簇索引**（叶子节点有完整行）；二级索引叶子是主键值，需要时再回表。

主流结构：**B+Tree**（多路平衡，适合磁盘、范围查询）。

---

## 3. 索引分类与语法

- 主键索引、唯一索引、普通索引、联合索引、前缀索引

```sql
CREATE INDEX idx_user_name ON user(username);
SHOW INDEX FROM user;
DROP INDEX idx_user_name ON user;
ANALYZE / EXPLAIN ...
```

---

## 4. EXPLAIN 快速看什么

```sql
EXPLAIN SELECT * FROM user WHERE username = 'tom';
```

关注：

- `type`：all < index < range < ref < const…（越右越好）
- `key`：实际用了哪个索引
- `rows`：估计扫描行数
- `Extra`：`Using index`（覆盖）、`Using filesort` 等

---

## 5. 使用规则（高频）

### 最左前缀

联合索引 `(a,b,c)`：可用 `a`、`a b`、`a b c`；一般不能跳过 a 只用 b。

### 常见失效

- 对索引列做函数/运算：`WHERE YEAR(created_at)=2024`
- 类型隐式转换：`VARCHAR` 列与数字比较
- `LIKE '%abc'` 前模糊
- `OR` 两侧设计不当
- 违反最左前缀

### 覆盖索引

查询列都在索引里 → 不必回表，Extra 常见 `Using index`。

### 设计原则

- 高区分度列适合建索引
- 不要过多索引（影响写）
- 按查询条件与排序字段设计联合索引

---

## 自测

- [ ] 知道为何选 InnoDB
- [ ] 能解释最左前缀
- [ ] 能看懂 EXPLAIN 的 key/rows
