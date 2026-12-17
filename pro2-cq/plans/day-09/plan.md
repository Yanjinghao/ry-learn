# 第 9 天：用户登录，浏览分类、菜品、套餐

**目标：** 用 Postman 模拟一个 C 端用户。只查到起售中的分类、菜品和套餐。  
**预计：** 3 小时  
**今天不写：** 购物车。不打开微信开发者工具。`wechat.appid` 保持空字符串，走本地登录。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `controller/user/UserController.java`
  - `service/impl/UserServiceImpl.java`
  - `interceptor/JwtTokenUserInterceptor.java`
  - `controller/user/DishController.java`、`SetmealController.java`、`CategoryController.java`
- 小程序在 `ref\heima_sky_take_out\WeiXinApp`，今天只用来核对 URL，不必运行
- 讲义：https://github.com/shuhongfan/sky-take-out
- Postman 导入文件（已生成）：
  - `postman/sky-local.postman_environment.json`
  - `postman/sky-user-day09.postman_collection.json`

## 做完应满足

- [ ] `POST /user/user/login` 返回 `id`、`openid`、`token`
- [ ] 同一个 code 登录两次，`user` 表只有一行
- [ ] 用户端请求头名是 `authentication`，不是 `token`
- [ ] 员工的 token 不能访问用户端接口
- [ ] 菜品结果带口味，且没有停售菜
- [ ] `GET /user/shop/status` 与 Redis 里的 `SHOP_STATUS` 一致

## 步骤

### 1. Postman 环境

在 Postman 里 **Import** 导入：

1. `postman/sky-local.postman_environment.json`
2. `postman/sky-user-day09.postman_collection.json`

右上角选中环境 **`sky-local`**。`baseUrl` 应是 `http://127.0.0.1:8081`。  
后面的用户端请求都用这个前缀，不再经过 8888 的代理。

按你库里的真实 id 改环境变量 `categoryId`、`setmealId`。  
先跑 Collection 里的「1-登录」，Tests 脚本会自动把返回的 `token` 写入环境变量。

### 2. 用户登录

打开 `com.sky.dto.UserLoginDTO`，字段是 `code`。打开 `UserLoginVO`，字段是 `id`、`openid`、`token`。

新建 `UserMapper`：

```java
@Select("select * from user where openid = #{openid}")
User getByOpenid(String openid);

@Insert("insert into user (openid, create_time) values (#{openid}, #{createTime})")
@Options(useGeneratedKeys = true, keyProperty = "id")
void insert(User user);
```

`UserServiceImpl.wxLogin`：

1. 读取 `WeChatProperties`。`appid` 为空或空白时，把请求里的 `code` 直接当作 `openid`。
2. `appid` 有值时才请求  
   `https://api.weixin.qq.com/sns/jscode2session?appid=&secret=&js_code=&grant_type=authorization_code`  
   从 JSON 取 `openid`。今天不要注册小程序，这段用注释写在 if 分支里，方法可以先不调用。
3. `getByOpenid`。没有则 `insert`，`createTime` 为现在。
4. claims 放入 `JwtClaimsConstant.USER_ID`（`"userId"`）。
5. `JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims)`。密钥用用户端的，不要用 `adminSecretKey`。
6. 返回 VO。

建议把 `application.yml` 里的 `user-secret-key` 改成和员工不同（例如 `itheimauser`），方便验收「员工 token 不能进用户端」。

`UserController`：`@RequestMapping("/user/user")`，`@PostMapping("/login")`，`@RequestBody UserLoginDTO`。

### 3. 用户端拦截器

新建 `JwtTokenUserInterceptor`，结构和管理端的一样，两处不同：

- 头名用 `jwtProperties.getUserTokenName()`，配置里是 `authentication`
- claims 取 `JwtClaimsConstant.USER_ID`

在 `WebMvcConfiguration.addInterceptors` 追加：

```java
registry.addInterceptor(jwtTokenUserInterceptor)
        .addPathPatterns("/user/**")
        .excludePathPatterns("/user/user/login")
        .excludePathPatterns("/user/shop/status");
```

管理端拦截器保持原样。两个拦截器不要合成一个。

### 4. 浏览接口

新建用户端 Controller，路径和管理端分开：

| 方法 | 路径 | 规则 |
| --- | --- | --- |
| GET | `/user/shop/status` | 读 Redis `SHOP_STATUS`，没有键返回 0。这个路径已放行，可以不带 token 试一次 |
| GET | `/user/category/list` | 参数 `type` 可空。返回数组，不是分页 |
| GET | `/user/dish/list` | 参数 `categoryId`。`dish.status = 1`，每道菜带 `flavors` |
| GET | `/user/setmeal/list` | 参数 `categoryId`。`setmeal.status = 1` |
| GET | `/user/setmeal/dish/{id}` | `id` 是套餐 id，返回 `setmeal_dish` 列表 |

菜品、套餐的查询条件在 SQL 里写死 `status = 1`，不要复用管理端那种「status 可空」的分页 SQL。分类列表可以复用第 4 天的 `CategoryMapper.list`。

### 5. 验收

用 Postman Collection 按顺序点，或对照下面清单：

1. `POST /user/user/login`，body `{"code":"dev-user-001"}`。记下返回的 `token`（Collection 会自动写入环境）。再调一次，`user` 表仍是 1 行。
2. 后续请求加上头 `authentication: <token>`。不要加 `token` 这个头名。
3. 去掉该头再调 `GET /user/dish/list?categoryId=热菜的id`，401。Collection 里有「验收-无token应401」。
4. 把头换成管理端登录得到的员工 token，仍应 401。密钥不同。
5. `GET /user/shop/status` 与 `GET SHOP_STATUS` 一致。
6. 菜品列表能看到「宫保鸡丁」和口味。把这道菜停售后列表里没有它，测完起售。
7. 套餐列表能看到在售套餐。`/user/setmeal/dish/{套餐id}` 的 `copies` 与表里一致。

## 收工

说明两个拦截器各读哪一个请求头、各用哪一把密钥。
