# 第 2 天：员工登录、JWT、管理端拦截器

**目标：** `http://localhost:8888` 用 `admin / 123456` 进入首页。去掉请求头 `token` 后再访问后台接口，得到 401。  
**预计：** 3 小时  
**今天不写：** 新增员工、分页、启用禁用。

## 仓库

- 对照后端：https://github.com/Danyhug/heima_sky_take_out （本机 `ref\heima_sky_take_out`）
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts
- 讲义：https://github.com/shuhongfan/sky-take-out 的 day02

今天写完如果对不上，只打开这些文件，不要整页抄：

- `sky-server/src/main/java/com/sky/service/impl/EmployeeServiceImpl.java` 的 `login`
- `sky-server/src/main/java/com/sky/interceptor/JwtTokenAdminInterceptor.java`
- `sky-common/src/main/java/com/sky/utils/JwtUtil.java`（这个已经在你的 `backend` 里，直接调用）

## 做完应满足

- [ ] 登录成功时 `code` 为 1，`data` 含 `id`、`userName`、`name`、`token`
- [ ] 账号不存在和密码错误，都返回「用户名或密码错误」
- [ ] `status = 0` 的员工不能登录
- [ ] 登录后刷新首页仍在
- [ ] 请求头没有 `token` 时，`/admin/**`（登录除外）返回 401

## 步骤

先启动 Redis、后端、管理端。管理端启动前执行 `$env:NODE_OPTIONS="--openssl-legacy-provider"`。

### 1. 看已有的类，不要重写

这些在第 1 天复制 `sky-common`、`sky-pojo` 时已经在 `backend` 里：

- `com.sky.dto.EmployeeLoginDTO`：字段 `username`、`password`
- `com.sky.vo.EmployeeLoginVO`：字段 `id`、`userName`、`name`、`token`
- `com.sky.entity.Employee`
- `com.sky.utils.JwtUtil`：`createJWT(secretKey, ttl, claims)`、`parseJWT(secretKey, token)`
- `com.sky.properties.JwtProperties`
- `com.sky.constant.JwtClaimsConstant.EMP_ID`，值是 `"empId"`
- `com.sky.context.BaseContext`
- `com.sky.result.Result`

打开 `com.sky.handler.GlobalExceptionHandler`，看它能接住哪个异常类。登录失败就抛那个类（通常是 `BaseException` 或其子类）。页面只看 `code` 是不是 1。

### 2. 新建 Mapper

新建 `backend\sky-server\src\main\java\com\sky\mapper\EmployeeMapper.java`：

```java
@Mapper
public interface EmployeeMapper {
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);
}
```

### 3. 新建 Service

新建 `com.sky.service.EmployeeService`，方法：`Employee login(EmployeeLoginDTO employeeLoginDTO)`。

新建 `com.sky.service.impl.EmployeeServiceImpl`，`login` 按这个顺序写：

1. `employeeMapper.getByUsername(dto.getUsername())`。
2. 查不到：抛业务异常，消息「用户名或密码错误」。不要写「账号不存在」。
3. `DigestUtils.md5DigestAsHex(dto.getPassword().getBytes())` 与库里的 `password` 比较。不同，抛同一句。
4. `status == 0`：抛「账号已锁定」。禁用可以明确说，因为密码已经对了。
5. `Map<String, Object> claims = new HashMap<>();`，放入 `JwtClaimsConstant.EMP_ID` 和员工 id。
6. `JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims)`。
7. 返回查到的 `Employee`。令牌在 Controller 里放进 VO，Service 不要依赖 VO。

`JwtProperties` 用 `@Autowired` 注入。

### 4. 新建 Controller

新建 `com.sky.controller.admin.EmployeeController`：

- 类上 `@RestController`、`@RequestMapping("/admin/employee")`
- `@PostMapping("/login")`，参数 `@RequestBody EmployeeLoginDTO`
- 调用 `employeeService.login`
- 用 builder 组装 `EmployeeLoginVO`：`id`、`userName`（取实体的 `username`）、`name`、`token`
- `return Result.success(vo)`

再写 `@PostMapping("/logout")`，直接 `return Result.success()`。服务端不存会话。

管理端实际请求是 `POST /api/employee/login`。代理会把它变成 `POST /admin/employee/login`，所以类上的路径必须带 `/admin`。

### 5. 新建管理端拦截器

新建 `com.sky.interceptor.JwtTokenAdminInterceptor`，实现 `HandlerInterceptor`。

`preHandle`：

1. `handler` 不是 `HandlerMethod` 时直接 `return true`（静态资源）。
2. `String token = request.getHeader(jwtProperties.getAdminTokenName());` 头名来自配置，是 `token`。
3. `JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token)`。
4. 从 claims 取出 `JwtClaimsConstant.EMP_ID`，转成 `Long`，`BaseContext.setCurrentId`。
5. 任何异常：`response.setStatus(401); return false;`

新建 `com.sky.config.WebMvcConfiguration` 里的 `addInterceptors`（第 1 天删掉了）：

```java
registry.addInterceptor(jwtTokenAdminInterceptor)
        .addPathPatterns("/admin/**")
        .excludePathPatterns("/admin/employee/login");
```

用户端拦截器今天不要注册，类还没写。

确认 `addResourceHandlers` 仍然放行 `/doc.html` 和 `/webjars/**`。拦截器不要拦这两个路径；它们不在 `/admin/**` 下，本来就不会被拦。

### 6. JDK 17 的 JWT 依赖

启动或登录时如果报 `javax.xml.bind.DatatypeConverter` 找不到，在 `sky-server\pom.xml` 加：

```xml
<dependency>
    <groupId>javax.xml.bind</groupId>
    <artifactId>jaxb-api</artifactId>
    <version>2.3.1</version>
</dependency>
```

这是 jjwt 0.9.1 在 JDK 17 上的缺口，不是业务代码。

### 7. 验收

1. 重启后端。打开 `http://localhost:8888`，`admin / 123456` 应进入首页。
2. 密码改错，提示不能出现「不存在」。
3. Navicat 把 `admin` 的 `status` 改为 0，登录被拒绝。测完改回 1。
4. F12 里找一个登录后的请求，删掉请求头 `token` 再发送，状态 401，并回到登录页。
5. 点退出，再进首页，应回到登录页。

## 收工

在笔记里写出这次登录经过的类：`EmployeeController`、`EmployeeServiceImpl`、`EmployeeMapper`、`JwtUtil`、`JwtTokenAdminInterceptor`、`BaseContext`。
