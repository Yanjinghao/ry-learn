# 14 反射、注解、动态代理与 JUnit

## 学习目标

- 理解反射：运行时探查类结构并调用
- 理解注解：给代码加元数据，框架靠它干活
- 知道动态代理常用于 AOP / 拦截

---

## 1. JUnit

单元测试框架：把测试方法从 `main` 里解放出来。

```java
@Test
public void testAdd() {
    Assertions.assertEquals(3, calculator.add(1, 2));
}
```

常用：`@Test`、`@BeforeEach`、`@AfterEach`、断言。  
后端项目用测试保证改代码不踩雷。

---

## 2. 反射

核心入口：`Class` 对象。

```java
Class<?> clazz = User.class;
// 或 Class.forName("com.demo.User")
// 或 user.getClass()
```

可以获取并调用：

- 构造器 → `newInstance`
- 字段 → get/set（含 private，需 `setAccessible`）
- 方法 → `invoke`

**用途：** 框架通用处理未知类（Spring IOC、MyBatis 映射、JSON 序列化都大量用反射）。

代价：比直接调用慢、代码绕；业务代码能不用则不用，但要能读懂。

---

## 3. 注解

```java
public @interface Log {
    String value();
}
```

- 元注解：`@Target`（能标哪）、`@Retention`（运行时是否保留）
- 解析：反射读注解信息

Spring 的 `@Service`、`@Autowired`、你写的 `@RequiresPermission` / `@Log`，都是「标记 + 框架扫描处理」。

---

## 4. 动态代理

在不改原类源码的前提下，外包一层代理对象，拦截方法调用。

- JDK 动态代理：基于接口
- CGLIB：基于子类（Spring AOP 常用）

**用途：** 事务、日志、权限、远程 RPC。  
你项目里的 AOP 操作日志，底层就是代理思想。

---

## 自测

- [ ] 能说出反射一个实际用途
- [ ] 知道注解本身不执行逻辑，靠工具/框架解析
- [ ] 能把「动态代理」和 AOP 日志联系起来
