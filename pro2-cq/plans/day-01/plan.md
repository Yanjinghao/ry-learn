# 第 1 天：克隆仓库，跑通空壳和管理端

**目标：** 库里有 11 张表；`backend` 能在 8081 启动；浏览器打开 `http://localhost:8888` 能看到登录页，点登录时请求到达 8081。  
**预计：** 3 小时  
**今天不写：** 登录业务。登录接口今天返回 404 是对的。

## 仓库

- 完整后端、SQL、小程序：https://github.com/Danyhug/heima_sky_take_out
- 管理端源码：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts
- 按天讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] `ref\heima_sky_take_out`、`ref\notes`、`admin` 三个目录都在
- [ ] Navicat 里库 `sky_take_out` 有 11 张表，`employee` 能查到用户名 `admin`
- [ ] `http://localhost:8081/doc.html` 能打开
- [ ] `http://localhost:8888` 是苍穹登录页
- [ ] 点登录后，网络面板里有 `POST /api/employee/login`，状态是 404 或 500，不是连接失败
- [ ] `backend` 里没有 `controller`、`service`、`mapper` 这些业务包

## 步骤

### 1. 准备目录和 Redis

```powershell
cd D:\workspace\ry\pro2-cq
docker start redis
docker exec redis redis-cli ping
```

输出要是 `PONG`。`week1_shop` 不用关，它占的是 8080。

### 2. 克隆三个仓库

```powershell
cd D:\workspace\ry\pro2-cq
git clone --depth 1 https://github.com/Danyhug/heima_sky_take_out.git ref\heima_sky_take_out
git clone --depth 1 https://github.com/HeFeng-Lab/project-sky-admin-vue-ts.git admin
git clone --depth 1 https://github.com/shuhongfan/sky-take-out.git ref\notes
```

某一条超时就停掉，把 `https://github.com/` 换成 `https://gitclone.com/github.com/` 再执行那一条。目录已经存在就不要再克隆。

克隆完成后核对这三个文件在不在：

- `ref\heima_sky_take_out\sky_take_out.sql`
- `ref\heima_sky_take_out\sky-server\src\main\java\com\sky\SkyApplication.java`
- `admin\vue.config.js`
- `admin\.env.development`

### 3. 导入数据库

用 Navicat 连接本机 `3306`，用户 `root`，密码 `admin`。  
打开 `D:\workspace\ry\pro2-cq\ref\heima_sky_take_out\sky_take_out.sql`，运行整个文件。

脚本自己创建库 `sky_take_out`。不要在 `week1_shop` 的库上运行。文件里有 `DROP TABLE`，这个库里原有的表会被删掉重建。

运行后执行：

```sql
USE sky_take_out;
SHOW TABLES;
SELECT id, username, name, status FROM employee;
```

应有 11 张表：`employee`、`category`、`dish`、`dish_flavor`、`setmeal`、`setmeal_dish`、`user`、`address_book`、`shopping_cart`、`orders`、`order_detail`。  
`employee` 至少一行，用户名 `admin`。密码列是 `123456` 的 MD5，不要改它。

对照讲义里的表说明：`ref\notes` 的 day01 章节，或 README 里的「数据库环境搭建」。

### 4. 复制出一份不含业务代码的后端

```powershell
cd D:\workspace\ry\pro2-cq
robocopy ref\heima_sky_take_out backend /E /XD .git
Remove-Item -Recurse -Force backend\.git -ErrorAction SilentlyContinue
```

`robocopy` 结束码是 1 也表示复制成功。

然后删掉业务实现，只留工具、实体、启动类和配置：

```powershell
$base = "D:\workspace\ry\pro2-cq\backend\sky-server\src\main\java\com\sky"
@(
  "controller","service","mapper","interceptor","annotation","aspect","task","websocket"
) | ForEach-Object { Remove-Item -Recurse -Force (Join-Path $base $_) -ErrorAction SilentlyContinue }
Remove-Item -Force "D:\workspace\ry\pro2-cq\backend\sky-server\src\main\java\com\sky\config\WebSocketConfiguration.java" -ErrorAction SilentlyContinue
Remove-Item -Recurse -Force "D:\workspace\ry\pro2-cq\backend\sky-server\src\main\resources\mapper\*" -ErrorAction SilentlyContinue
```

留下的是：`SkyApplication`、`config`（除了刚删的 WebSocket 配置）、`handler`、整个 `sky-common`、整个 `sky-pojo`。  
`sky-pojo` 里的实体和 DTO 今天不要重写，后面每天直接用。

### 5. 改配置：端口 8081，数据库密码 admin

用下面这份**整文件覆盖** `backend\sky-server\src\main\resources\application.yml`。  
对照仓库那份里有 `${sky.alioss.endpoint}` 这种自己引用自己的占位符，直接启动会报错。

```yaml
server:
  port: 8081

spring:
  profiles:
    active: dev
  main:
    allow-circular-references: true
  datasource:
    druid:
      driver-class-name: ${sky.datasource.driver-class-name}
      url: jdbc:mysql://${sky.datasource.host}:${sky.datasource.port}/${sky.datasource.database}?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true
      username: ${sky.datasource.username}
      password: ${sky.datasource.password}
  redis:
    host: ${sky.redis.host}
    port: ${sky.redis.port}

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.sky.entity
  configuration:
    map-underscore-to-camel-case: true

logging:
  level:
    com.sky.mapper: debug

sky:
  jwt:
    admin-secret-key: itcast
    admin-ttl: 7200000
    admin-token-name: token
    user-secret-key: itcast
    user-ttl: 7200000
    user-token-name: authentication
```

再用下面这份覆盖 `application-dev.yml`：

```yaml
sky:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: sky_take_out
    username: root
    password: admin
  alioss:
    endpoint: oss-cn-beijing.aliyuncs.com
    access-key-id: local
    access-key-secret: local
    bucket-name: local
  redis:
    host: localhost
    port: 6379
  wechat:
    appid: ""
    secret: ""
```

`alioss` 的四个值和 `WeChat` 的空字符串只为了让配置类能创建出来。今天不会真的上传到阿里云，也不会请求微信。

### 6. 让空壳能启动

打开 `backend\sky-server\src\main\java\com\sky\config\WebMvcConfiguration.java`。

这个类现在还 `@Autowired` 两个已经删掉的拦截器，不改的话启动会失败。做这三处修改：

1. 删掉两个 interceptor 的 import 和 `@Autowired` 字段。
2. 删掉整个 `addInterceptors` 方法。第 2 天再写回来。
3. `addResourceHandlers` 和两个 `Docket`、`extendMessageConverters` 保留。

IDEA 打开 `backend\pom.xml`，SDK 选 JDK 17。运行 `com.sky.SkyApplication`。

浏览器打开 `http://localhost:8081/doc.html`。能看到 Knife4j，接口分组是空的，这是今天的正常结果。

启动若报 `JwtTokenAdminInterceptor` 不存在，就是第 6 步没删干净。若报 `Could not resolve placeholder`，就是 yml 还有 `${...}` 对不上 `application-dev.yml` 的键，按报错里的键名在 dev 文件里补上。

### 7. 把管理端指到 8081

编辑 `admin\.env.development`，只改这两行：

```text
VUE_APP_URL = 'http://localhost:8081/admin'
VUE_APP_SOCKET_URL = 'ws://localhost:8081/ws/'
```

`VUE_APP_BASE_API` 保持 `/api`。不要改 `vue.config.js` 的 `port: 8888`。  
代理规则已经是：浏览器请求 `/api/employee/login`，去掉 `/api` 后发给 `VUE_APP_URL`，最终到达 `http://localhost:8081/admin/employee/login`。

启动前端：

```powershell
cd D:\workspace\ry\pro2-cq\admin
npm install --legacy-peer-deps --registry=https://registry.npmmirror.com
$env:NODE_OPTIONS="--openssl-legacy-provider"
npm run serve
```

本机 Node 是 20，不加 `NODE_OPTIONS` 会在启动时报 OpenSSL 错误。终端给出的地址应是 `http://localhost:8888`。

### 8. 点一次登录

打开 `http://localhost:8888`。输入 `admin` / `123456`，点登录。  
F12 网络面板应出现：

`POST http://localhost:8888/api/employee/login`

状态 404 表示代理已经打到后端，只是控制器还没写。连接被拒绝表示 8081 没启动，或 `.env.development` 仍指向 8080。

### 9. 读五张表

在 Navicat 里看这五张表的列，对照 `ref\heima_sky_take_out\sky_take_out.sql`：

- `employee`：`status` 1 启用，0 禁用
- `dish` 和 `dish_flavor`：一道菜对多条口味，`value` 是一段 JSON 字符串
- `orders` 和 `order_detail`：今天是空的

在自己的笔记里写三句：库名、后端启动类、前端启动命令。成功码记成 1。

## 收工

明天要新建的第一个接口是 `POST /admin/employee/login`。对照文件届时再打开：

`ref\heima_sky_take_out\sky-server\src\main\java\com\sky\controller\admin\EmployeeController.java`
