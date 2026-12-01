# 05 请求响应、三层架构、IOC/DI（Day05）

## 学习目标

- 会绑定各类请求参数
- 会做统一返回体
- 理解 IOC/DI 与三层职责

---

## 1. 参数绑定（Spring MVC）

| 场景 | 常见写法 |
|------|----------|
| Query / 表单 | `@RequestParam` 或同名自动 |
| 路径 | `@PathVariable` |
| JSON 体 | `@RequestBody` |
| 实体对象 | 字段名对齐即可封装 |

日期、数组/集合需注意格式与是否带中括号等约定。

**易错：** 前端发 JSON 却没用 `@RequestBody`；或 `Content-Type` 不对。

---

## 2. 统一响应

```json
{ "code": 0, "msg": "success", "data": { } }
```

- Controller 返回 `Result<T>`
- 全局异常处理把异常转成相同结构（`@RestControllerAdvice`）

前端只认：`code === 0` 成功，否则弹 `msg`。

---

## 3. 三层架构

```text
Controller  接收请求、校验入参、返回 Result
Service     业务逻辑、事务边界
Mapper/Dao  访问数据库
```

不要在 Controller 里写一大段 SQL 业务；也不要让 Mapper 处理复杂业务规则。

---

## 4. IOC 与 DI

- **IOC（控制反转）**：对象创建交给容器，不是自己到处 `new`
- **DI（依赖注入）**：容器把依赖塞进来（构造器注入推荐）

```java
@Service
public class UserService {
    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
}
```

`@Component` / `@Service` / `@Repository` / `@Controller` 都是交给容器管理的组件。

对前端类比：有点像框架帮你注入 store、router，而不是每个组件自己 new。

---

## 自测

- [ ] 能区分 @RequestParam 与 @RequestBody
- [ ] 能画出三层调用箭头
- [ ] 能解释为什么用构造器注入
