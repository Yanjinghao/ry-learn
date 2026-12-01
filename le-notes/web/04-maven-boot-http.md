# 04 Maven、Spring Boot Web、HTTP、Tomcat（Day04）

## 学习目标

- 会用 Maven 管依赖
- 能启动一个返回 JSON 的 Boot 项目
- 说清 HTTP 请求/响应基本结构

---

## 1. Maven

- 项目对象模型：`pom.xml`
- 坐标：`groupId` + `artifactId` + `version`
- 依赖传递、依赖范围（`compile` / `test` / `provided`…）
- 生命周期：`clean` → `compile` → `test` → `package` → `install`
- 常用：`mvn spring-boot:run`、`mvn clean package`

本地仓库缓存 jar；可配国内镜像加速。

---

## 2. Spring Boot Web 入门

```java
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}

@RestController
@RequestMapping("/api/hello")
class HelloController {
    @GetMapping
    public String hello() { return "ok"; }
}
```

- `@RestController` = `@Controller` + `@ResponseBody`（直接写响应体，常为 JSON）
- 内嵌 Tomcat，默认端口 8080

---

## 3. HTTP 必知

### 请求

- 行：方法 + URL + 版本（`GET /api/user HTTP/1.1`）
- 头：`Content-Type`、`Authorization`…
- 体：POST/PUT 的 JSON 等

### 响应

- 状态码：`200` 成功、`400` 参数错、`401` 未登录、`403` 无权限、`404` 没有、`500` 服务器错
- 体：业务 JSON

REST 习惯：GET 查、POST 增、PUT/PATCH 改、DELETE 删（项目里可灵活）。

---

## 4. Tomcat

传统：独立安装 Tomcat 部署 war。  
Boot：打 jar，**内嵌** Tomcat，`java -jar` 即跑。

---

## 自测

- [ ] 能在 pom 里加依赖并刷新
- [ ] 能写一个 Get 接口用浏览器/Postman 调通
- [ ] 能解释 401 和 403 差别
