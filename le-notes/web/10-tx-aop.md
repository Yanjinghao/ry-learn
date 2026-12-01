# 10 事务与 AOP（Day13）

## 学习目标

- 会在 Service 上正确使用 `@Transactional`
- 理解 AOP 通知类型与切面日志场景

---

## 1. 事务

多步写库「要么都成功，要么都失败」。例：下单插订单 + 扣库存。

```java
@Transactional(rollbackFor = Exception.class)
public void createOrder(...) { }
```

### 常见失效原因

- 方法不是 public / 没走 Spring 代理
- **同类自调用**（this.xxx）绕过代理
- 异常被 catch 吃掉且未再抛
- 默认只回滚 RuntimeException（故常写 `rollbackFor`）

传播行为 `propagation`：嵌套调用时新开事务还是加入当前事务（先理解 REQUIRED 默认即可）。

---

## 2. AOP

面向切面：把横切逻辑（日志、计时、权限）从业务方法中抽离。

核心概念：

- 切面 `@Aspect`
- 切入点：匹配哪些方法（`execution` / `@annotation`）
- 通知：`@Before` `@After` `@Around` `@AfterReturning` `@AfterThrowing`

`@Around` 最灵活：可计时、可吞异常（慎用）、可记录成功失败——你项目的操作日志就是这类。

用注解标记更清晰：

```java
@Log("创建订单")
public Result create(...) {}
```

切点：`@Around("@annotation(com.xxx.Log)")`。

---

## 自测

- [ ] 能举一个必须用事务的业务
- [ ] 能说出至少两个事务失效原因
- [ ] 能说明 @Around 相对 @Before 的优势
