# JavaWeb 复习总结

> 来源：黑马程序员《JavaWeb 开发教程》（企业开发全流程）  
> 视频：[BV1m84y1w7Tb](https://www.bilibili.com/video/BV1m84y1w7Tb/)（约 200 集，约按 Day01～Day15 组织）  
> 说明：本文按 B 站公开选集标题与公开目录整理，属于**知识体系级复习笔记**，不是逐集听写。

---

## 1. 课程定位

- 按**前后端分离**思路讲 Web：前端页面 + 后端接口。
- 后端主线：`Maven` → `Spring Boot` → `HTTP` → 请求响应 → `IOC/DI` → `MySQL` → `MyBatis` → 业务案例 → 登录 JWT → 事务 / AOP → Spring Boot 原理。
- 贯穿案例常见为**员工 / 部门管理（Tlias 一类）**：列表、分页、增删改、上传、登录鉴权。

---

## 2. 按天大纲

### Day01：HTML

- Web 开发是什么、前端课程安排
- HTML 快速入门、VS Code
- 用新闻页练：标题、样式、超链接、正文排版/布局
- 表格、表单、表单项

**要会：** 看懂常见标签；能写一个带输入框的简单表单页。

### Day02：JavaScript + Vue 入门

- JS 引入方式、变量、类型、运算符、函数
- 对象：`Array`、`String`、`JSON`、BOM、DOM、事件
- Vue 概述；指令：`v-bind` / `v-model` / `v-on` / `v-if` / `v-show` / `v-for`
- Vue 生命周期

**要会：** 用 Vue 做简单列表渲染和双向绑定。

### Day03：Ajax、工程化、Element、路由

- Ajax 思想；Axios 发请求
- 前端工程化、Vue 项目创建与开发流程
- Element：Table / Pagination / Dialog / Form
- 案例：后台页布局 + 组件 + 异步加载数据
- Vue Router、打包部署

**要会：** 前端调接口拿列表并展示到表格。

### Day04：Maven + Spring Boot Web + HTTP + Tomcat

- Maven：安装、IDEA 集成、依赖配置/传递/范围、生命周期
- Spring Boot Web 快速入门
- HTTP：请求行/头/体，响应状态码与响应体
- Tomcat 概念、使用；理解 Boot **内嵌 Tomcat**

**要会：** 新建 Boot 项目，写一个 `@RestController` 返回 JSON。

### Day05：请求响应 + 三层 + IOC/DI

- Postman 调试
- 参数绑定：简单参数、实体、数组/集合、日期、JSON、路径参数
- `@ResponseBody`、统一响应结果（如 `{code,msg,data}`）
- 三层架构：Controller / Service / Dao（Mapper）
- IOC 容器、DI 依赖注入

**要会：** Controller 收参 → Service 处理 → 返回统一结果；用构造器/`@Autowired` 注入。

### Day06～Day07：MySQL 基础（Web 课内嵌）

- 安装、数据模型、SQL 分类
- DDL：库表、类型、增删改结构
- DML：insert / update / delete
- DQL：条件、聚合、分组、排序、分页
- 多表设计：一对多、一对一、多对多、外键

> 更系统的 SQL / 索引 / 事务进阶见同目录 `mysql.md`。

### Day08：多表查询

- 内连接、外连接
- 子查询：标量、列、行、表
- 综合练习

### Day09：MyBatis

- 环境准备、基础 CRUD、条件查询
- XML 映射文件
- 动态 SQL：`if`、`foreach` 等

**要会：** Mapper 接口 + XML（或注解）完成单表增删改查与动态条件。

### Day10～Day11：业务案例（员工管理等）

- 列表、删除、新增、修改
- 文件上传（含云存储方案介绍时了解即可；本地上传也要懂 multipart）
- 配置：`application.yml`、`@ConfigurationProperties`、参数配置化

**要会：** 完整走通「前端表单 → 接口 → Service → MyBatis → MySQL」。

### Day12：登录认证

- 基础登录
- 会话思想；Cookie / Session 概念
- **JWT 令牌**：签发、携带、校验
- 拦截器/过滤器做登录校验
- 统一异常处理

**要会：** 登录返回 token；后续请求带 `Authorization`；未登录拦截。

### Day13：事务 + AOP

- Spring 声明式事务：`@Transactional`、`rollbackFor`、传播行为
- AOP：切入点、通知类型、顺序
- 切入点表达式：`execution`、`@annotation`
- 案例：操作日志

**要会：** 多表写操作加事务；用注解切面记日志。

### Day14：Spring Boot 原理

- 配置优先级
- Bean 获取与第三方 Bean
- 起步依赖、自动配置、`@Conditional`
- 自定义 starter 分析（了解）

### Day15：Maven 高级

- 私服、多模块、依赖管理进阶等（按选集跟即可）

---

## 3. 知识地图（一张图记住主线）

```text
浏览器 (Vue + Element + Axios)
        │  HTTP / JSON
        ▼
Spring Boot Controller  ← 参数绑定、统一返回、异常
        │
        ▼
Service                 ← 业务、事务
        │
        ▼
MyBatis Mapper          ← SQL / 动态 SQL
        │
        ▼
MySQL
```

横切能力：JWT 拦截、AOP 日志、文件上传、配置外置。

---

## 4. 核心 Checklist

- [ ] 说清前后端分离：页面不负责直连库，只调 API
- [ ] 会用 Axios / Postman 调接口
- [ ] 会写 REST 风格接口（GET 查、POST 增、PUT 改、DELETE 删）
- [ ] 理解 IOC：对象由容器创建并注入
- [ ] 会写 MyBatis 单表 CRUD + 简单动态 SQL
- [ ] 会做分页列表接口
- [ ] 会登录发 JWT，并用拦截器校验
- [ ] 知道 `@Transactional` 用在哪一层、失败如何回滚
- [ ] 知道 AOP 适合做什么（日志、权限、计时）

---

## 5. 易错点

| 点 | 说明 |
|----|------|
| 跨域 | 开发时前端端口 ≠ 后端端口，需代理或 CORS |
| 参数注解 | `@RequestBody`（JSON）与 `@RequestParam` / 表单不要混用错 |
| 路径 | 上下文路径、`/api` 前缀前后端要一致 |
| 事务失效 | 同类自调用、异常被吞、非 public、未交给 Spring 代理 |
| JWT | 只解决「身份」，权限字/角色还要自己查库或放 claims |
| 密码 | 必须加密存储（如 BCrypt），不能明文 |

---

## 6. 复习建议

1. **Day04～Day13** 是后端主战场，优先巩固。
2. 前端 Day01～Day03：够用即可（能改页面、调接口、看 Network）。
3. 自己复现一条业务链：登录 → 带 token 查列表 → 新增 → 修改 → 删除。
4. MySQL 只掌握课内基础不够面试/优化时，再系统刷 `mysql.md`。

---

## 7. 和 JavaSE / MySQL 的关系

- **JavaSE**：语法、集合、异常、IO 是本课的地基。
- **MySQL 专项课**：本课 Day06～08 是「够做项目」的 SQL；索引、锁、MVCC、主从等在 `mysql.md`。
