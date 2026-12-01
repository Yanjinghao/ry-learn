# 07 MyBatis（Day09）

## 学习目标

- 会配置数据源与 Mapper 扫描
- 会写单表 CRUD 与动态 SQL

---

## 1. 是什么

持久层框架：把 SQL 和 Java 方法映射起来，结果集映射成对象。

相对「手写 JDBC」：少样板代码；相对「全自动 ORM」：SQL 更可控。

---

## 2. 基本用法

### 接口

```java
@Mapper
public interface UserMapper {
    User selectById(Long id);
    int insert(User user);
}
```

### XML（或注解 `@Select`）

```xml
<select id="selectById" resultType="User">
  SELECT * FROM user WHERE id = #{id}
</select>
```

- `#{}` 预编译防注入；`${}` 字符串拼接慎用
- `resultType` / `resultMap`：字段 ↔ 属性（常开驼峰映射）

---

## 3. 动态 SQL

```xml
<select id="list" resultType="User">
  SELECT * FROM user
  <where>
    <if test="username != null and username != ''">
      AND username LIKE concat('%', #{username}, '%')
    </if>
  </where>
</select>
```

`foreach`：批量 id 删除/查询常用。

---

## 4. 与 Spring Boot

- 依赖：`mybatis-spring-boot-starter`（或 MyBatis-Plus）
- `@MapperScan` 或接口上 `@Mapper`
- `application.yml` 配数据源

MyBatis-Plus：`BaseMapper` 自带常用 CRUD，复杂查询再写 XML/注解——你项目就是这路线。

---

## 自测

- [ ] 能写 select/insert/update/delete 各一条
- [ ] 能写带 if 的动态条件
- [ ] 知道 #{} 与 ${} 差别
