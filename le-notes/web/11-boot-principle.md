# 11 Spring Boot 原理与 Maven 高级（Day14～15）

## 定位

理解「为什么加个依赖就能用」；Maven 多模块了解即可。

---

## 1. 配置优先级

同名配置谁覆盖谁：命令行 > 环境变量 > profile 配置文件 > 默认 `application.yml` 等（记「外部配置优先」思想）。

---

## 2. 起步依赖与自动配置

- 起步依赖：一条 starter 带齐一串传递依赖（版本对齐）
- 自动配置：classpath 里有某类 → 条件成立 → 注入相关 Bean

`@ConditionalOnClass` / `@ConditionalOnMissingBean` 等控制「有没有才配」。

所以：引入 `spring-boot-starter-data-redis` 后，容器里会有 `StringRedisTemplate` 可用。

---

## 3. Bean 管理

- 自己的类：`@Component` 等
- 第三方类：`@Bean` 写在 `@Configuration` 里

---

## 4. Maven 高级（了解）

- 私服：团队共享包
- 多模块：父 POM 管版本，子模块拆分
- `dependencyManagement` 统一版本

---

## 自测

- [ ] 能一句话解释自动配置
- [ ] 知道改端口可以改配置文件或命令行
