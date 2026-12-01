# 第 1 周：环境搭建 + 登录与用户 CRUD

**目标：** 跑通「Vue 登录页 → Spring Boot → MySQL」，完成注册 / 登录 / JWT 鉴权 / 用户列表。  
**项目目录建议：** `D:\workspace\ry\week1_shop`  
**本周不做：** 若依、Spring Security 全家桶、验证码、Redis、文件上传。

---

## 周末验收

- [ ] `GET /health` 正常
- [ ] 注册、登录、改昵称、禁用用户都通
- [ ] 不带 token 访问 `/user/list` 返回 401
- [ ] 错误密码不泄露「用户是否存在」这类可枚举信息
- [ ] 前端登录后能看到用户列表
- [ ] 能用自己的话画出一次登录请求经过哪些类

---

## 周一｜环境与空项目（3h）

| 分钟 | 任务 |
|:---:|------|
| 0–20 | 确认 JDK 17、Maven、MySQL 8、Git、Node LTS |
| 20–70 | 建仓库：`backend/`（Spring Boot）+ `frontend/`（先空着）+ 根目录 `.gitignore` |
| 70–120 | `application.yml` 连上 MySQL；写 `GET /health` → `{"ok": true}` |
| 120–160 | 统一返回体 `{code, msg, data}` 先定下来 |
| 160–180 | 笔记 + 提交 |

**验收：** 浏览器或 curl 访问 `http://127.0.0.1:8080/health` 看到 ok。

```powershell
本机windows服务有MySQL80, 用navicat连接
端口3306账号root密码admin

用docker安装并运行redis, 容器名称叫"redis"
docker run -d --name redis -p 6379:6379 redis:7
之后每次先开docker桌面端, 然后启动redis
docker start redis
看容器列表
docker ps
看redis缓存
docker exec -it redis redis-cli

cd D:\workspace\ry\week1_shop\backend
mvn spring-boot:run
或者 mvn clean spring-boot:run

打包 mvn clean package -DskipTests
运行jar包 java -jar target\week1-shop-0.0.1-SNAPSHOT.jar
或者 java -jar target\week1-shop-0.0.1-SNAPSHOT.jar --spring.profiles.active=local

启动 .\nginx.exe
重载配置 .\nginx.exe -s reload
停止 .\nginx.exe -s stop

部署1
前端包塞进后端, 放在resources的static下
拦截器config白名单要加上放行前端路径
打后端jar包: mvn clean package -DskipTests
启动jar包: java -jar target\week1-shop-0.0.1-SNAPSHOT.jar
nginx的80端口直接代理到//127.0.0.1:8080就行
location / {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}
运行nginx.exe, 访问127.0.0.1

部署2
前后端独立部署
拦截器config白名单不用管前端
打后端jar包: mvn clean package -DskipTests
启动jar包: java -jar target\week1-shop-0.0.1-SNAPSHOT.jar
nginx：静态指 dist，只把接口和上传反代到 8080
location / {
    root   D:/workspace/ry/week1_shop/frontend/dist;
    index  index.html;
    try_files $uri $uri/ /index.html;
}
location /api/ {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}
location /uploads/ {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
}
运行 nginx.exe，访问 http://127.0.0.1

（先起 jar，再起 nginx；改前端一般只需重新 build dist + nginx -s reload，不必重打 jar）
```

---

## 周二｜建表 + 用户 CRUD（3h）

| 分钟 | 任务 |
|:---:|------|
| 0–20 | 复习分层：Controller → Service → Mapper |
| 20–70 | 自己写 SQL 建 `user` 表（不要生成器） |
| 70–150 | 注册、按 id 查询、用户列表、改昵称 |
| 150–170 | Apifox 测通 |
| 170–180 | 提交 |

**表结构（自己执行）：**

```sql
CREATE TABLE user (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  username      VARCHAR(32) NOT NULL UNIQUE,
  password      VARCHAR(100) NOT NULL,
  nickname      VARCHAR(32),
  status        TINYINT NOT NULL DEFAULT 1,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 周三｜BCrypt + JWT 登录（3h）

| 分钟 | 任务 |
|:---:|------|
| 0–15 | 复习；跑通昨天接口 |
| 15–50 | 注册时 BCrypt 加密密码（禁止明文入库） |
| 50–140 | 登录：查用户 + 校验密码 + 返回 JWT |
| 140–170 | 错误密码返回统一业务错误，不写「查无此用户」 |
| 170–180 | 提交 |

**示例 curl：**

```bash
curl -X POST http://127.0.0.1:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"123456\"}"
```

---

## 周四｜拦截器鉴权（3h）

| 分钟 | 任务 |
|:---:|------|
| 0–20 | 阅读 JWT 放 Header：`Authorization: Bearer <token>` |
| 20–100 | 拦截器：无 token / 假 token → 401；登录、注册、health 放行 |
| 100–150 | 列表接口必须登录才能访问 |
| 150–180 | 测通后提交 |

---

## 周五｜校验、全局异常、前端登录（3h）

| 分钟 | 任务 |
|:---:|------|
| 0–50 | `@Valid`：用户名为空、密码太短 |
| 50–90 | 全局异常处理，全部走统一返回体 |
| 90–160 | Vue3 登录页 + 用户列表，token 存本地并带上请求头 |
| 160–180 | CORS 放行前端端口；提交 |

---

## 周六｜打磨与 README（3～4h）

1. 禁用用户后不能登录
2. `.gitignore` 排除 `target/`、`node_modules/`、本地配置密钥
3. README：启动方式、建表 SQL、架构三句话
4. 自测后打 tag：`v0.1.0`

---

## 周日｜复盘 + 预习第 2 周（2～3h）

- 口述：一次登录经过哪些层、密码为何 BCrypt、token 丢了会怎样
- 预习：一对多、分页、`LIMIT`、文件上传

---

## 本周注意

- 表结构手写，不要用若依或代码生成器
- JWT + 拦截器够了，不要一上来上完整 Spring Security
- 卡住时记录报错，优先解决：连库失败 / 密码没加密 / CORS / 拦截器把登录也拦了

---

## 口述笔记

### 一次登录经过哪些层

1. 前端提交用户名密码 → `POST /api/auth/login`
2. `AuthController` 接收（可带 `@Valid`）
3. `UserService.login`：查用户 → 校验密码 → 检查是否禁用 → 签发 JWT
4. 返回 token 及用户基本信息；前端保存 token
5. 之后请求在 Header 带 `Authorization: Bearer <token>`
6. `AuthInterceptor` 校验通过后，才进入业务 Controller → Service → Mapper → 数据库

登录、注册等接口在拦截器白名单中，不要求 token。

### 密码为何用 BCrypt

- 不明文存库，降低库泄露后的直接冒用风险
- 带盐，相同明文每次哈希结果不同
- 使用 `matches(明文, 密文)` 校验，而不是字符串直接比较

### token 丢了会怎样

- 请求进不了需登录的接口：拦截器校验失败，返回未登录（如 401）
- 前端应清除本地登录态并回到登录页
- token 过期与未携带，表现类似，都需要重新登录
