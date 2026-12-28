# 第 1 天：导库，跑通空壳和前端

**目标：** 库 `hmdp` 有 11 张表；`backend` 能在 8082 启动；浏览器打开 `http://localhost:8090` 能看到首页分类和热门笔记。  
**预计：** 3 小时  
**今天不写：** 登录、缓存、秒杀。点登录返回「功能未完成」是对的。

## 仓库

- 起步空壳：本机 `backend`，来源 https://github.com/cs001020/hmdp 的 `init`
- 完整实现：本机 `ref\hmdp`，只对照
- 前端：本机 `frontend`，用 `npm run serve` 启动

目录第 1 天已经放好，不要再克隆一遍。

## 做完应满足

- [ ] Navicat 里库 `hmdp` 有 11 张表，`tb_user` 能查到手机号 `13686869696`
- [ ] `http://localhost:8082/shop-type/list` 返回 `success: true`，`data` 里有分类
- [ ] `http://localhost:8090` 是点评首页
- [ ] 首页能看到分类图标和热门笔记
- [ ] 点登录后，网络面板里有 `POST /api/user/code`，返回「功能未完成」，不是连接失败
- [ ] `backend` 里登录、缓存、秒杀相关方法仍是空的或 TODO

## 步骤

### 1. 确认 Redis

```powershell
docker start redis
docker exec redis redis-cli ping
```

输出要是 `PONG`。苍穹外卖不用关，它占的是 8081 和 8888。

### 2. 导入数据库

`hmdp.sql` 不会自己建库。用 Navicat 连接本机 `3306`，用户 `root`，密码 `admin`。  
先执行：

```sql
CREATE DATABASE IF NOT EXISTS hmdp DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

再打开 `D:\workspace\ry\pro3-dp\hmdp.sql`，选中库 `hmdp` 后运行整个文件。  
文件里有 `DROP TABLE`，这个库里原有的表会被删掉重建。不要在 `sky_take_out` 上运行。

运行后执行：

```sql
USE hmdp;
SHOW TABLES;
SELECT id, phone, nick_name FROM tb_user;
SELECT COUNT(*) FROM tb_shop;
```

应有 11 张表：`tb_blog`、`tb_blog_comments`、`tb_follow`、`tb_seckill_voucher`、`tb_shop`、`tb_shop_type`、`tb_sign`、`tb_user`、`tb_user_info`、`tb_voucher`、`tb_voucher_order`。  
`tb_user` 至少有手机号 `13686869696`。`tb_shop` 应有 14 行。

### 3. 核对已经改好的本机配置

打开 `backend\src\main\resources\application.yaml`，确认：

- `server.port` 是 `8082`
- 数据库驱动是 `com.mysql.cj.jdbc.Driver`
- 用户名 `root`，密码 `admin`
- Redis 是 `127.0.0.1:6379`，没有密码

打开 `frontend\vite.config.js`，确认：

- `server.port` 是 `8090`
- `/api` 代理到 `http://127.0.0.1:8082`

打开 `backend\src\main\java\com\hmdp\utils\SystemConstants.java`，确认图片目录是：

`D:\workspace\ry\pro3-dp\frontend\public\imgs\`

这三处已经按本机改过。如果被改回去，按上面的值改回来。

### 4. 启动后端

```powershell
cd D:\workspace\ry\pro3-dp\backend
mvn spring-boot:run
```

看到 `Tomcat started on port(s): 8082` 即可。浏览器打开：

`http://localhost:8082/shop-type/list`

应返回 JSON，`success` 为 `true`。如果报 `Unknown database 'hmdp'`，就是第 2 步没建库。如果报 Redis 连接失败，就是 Redis 容器没起来。

### 5. 启动前端

新开一个终端：

```powershell
cd D:\workspace\ry\pro3-dp\frontend
npm install
npm run serve
```

第一次启动前要先 `npm install`。之后每天只跑 `npm run serve`。

浏览器打开 `http://localhost:8090`。应看到点评首页。  
如果 8090 被占用，先看是不是已经开着这个前端。不要改回课程里的 8080。

改过 `vite.config.js` 之后，停掉再重新 `npm run serve`。停止用终端里的 Ctrl+C。

### 6. 点首页和登录

打开 `http://localhost:8090`，F12 看网络：

- `GET /api/shop-type/list` 应成功
- `GET /api/blog/hot?current=1` 应成功，页面出现笔记卡片

再打开登录页，输入任意手机号，点发送验证码。网络面板应出现：

`POST http://localhost:8090/api/user/code?phone=...`

响应体是 `{"success":false,"errorMsg":"功能未完成"}`，表示代理已经打到后端。页面仍会开始 60 秒倒计时，这是前端原有逻辑，今天不用改。连接被拒绝表示 8082 没启动，或前端代理仍指向 8081。

### 7. 读五张表，分清今天不用写的代码

在 Navicat 里看这五张表：

- `tb_user`：登录后按手机号查或新建
- `tb_shop`：`x` 是经度，`y` 是纬度
- `tb_voucher` 和 `tb_seckill_voucher`：普通券和秒杀库存分两张表
- `tb_blog`：`liked` 是点赞数

今天先打开这些文件，知道它们已经存在，不要重写：

- `com.hmdp.dto.Result`
- `com.hmdp.controller.ShopTypeController`
- `com.hmdp.controller.ShopController`
- `com.hmdp.utils.RedisConstants`

`UserController` 里发送验证码、登录、`/me` 现在都返回「功能未完成」，明天再写。

## 收工

明天要写的第一个接口是 `POST /user/code`。对照文件届时再打开：

`ref\hmdp\src\main\java\com\hmdp\service\impl\UserServiceImpl.java`
