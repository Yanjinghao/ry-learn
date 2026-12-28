# 第 3 天：Redis 登录、拦截器、Token 刷新

**目标：** 验证码和登录用户都放 Redis。登录后请求头带 `authorization`。未登录访问需要登录的接口返回 401。刷新页面后仍保持登录。  
**预计：** 3 小时  
**今天不写：** 商户缓存、秒杀。

## 仓库

- 对照：`ref\hmdp` 的 `UserServiceImpl`、`LoginInterceptor`、`RefreshTokenInterceptor`、`MvcConfig`

## 做完应满足

- [ ] 验证码存在 Redis，键是 `login:code:手机号`，大约 2 分钟过期
- [ ] 登录成功返回 token，前端把它存进 `sessionStorage`
- [ ] Redis 里有 `login:token:token值`，类型是 Hash，字段能还原成 `UserDTO`
- [ ] 不带 token 访问 `/user/me` 返回 401，前端跳到登录页
- [ ] 首页 `/blog/hot`、`/shop/**`、`/shop-type/**` 未登录也能访问
- [ ] 重启后端后，只要 Redis 里的 token 还在，刷新页面仍是登录状态
- [ ] 请求结束后 `UserHolder` 被清理

## 步骤

### 1. 把验证码改存 Redis

注入 `StringRedisTemplate`。  
`sendCode` 不再写 Session，改成：

```text
SET login:code:手机号 验证码 EX 120
```

常量用现成的 `RedisConstants.LOGIN_CODE_KEY` 和 `LOGIN_CODE_TTL`。

`login` 从 Redis 取验证码比对。比对成功后可以删掉验证码，避免重复使用。

### 2. 登录成功后发 token

1. 生成 token，可用 `UUID.randomUUID().toString(true)`
2. 把 `UserDTO` 转成 `Map<String, String>`，注意字段值都要是字符串
3. `HSET login:token:token` 写入用户
4. 给这个 key 设置过期时间，用 `LOGIN_USER_TTL`
5. `Result.ok(token)` 返回给前端

前端登录页已经会执行 `sessionStorage.setItem("token", data)`，`src/api/http.js` 会把 token 放进请求头 `authorization`。不要改前端。

### 3. 写两个拦截器

`RefreshTokenInterceptor`：

- 从请求头取 `authorization`
- 没有 token 也放行，留给后面的登录拦截器判断
- 用 token 查 Redis Hash
- 查到用户就放进 `UserHolder`，并刷新过期时间
- `afterCompletion` 里调用 `UserHolder.removeUser()`

`LoginInterceptor`：

- `UserHolder.getUser()` 为空就设置 401 并拦截
- 有用户就放行

顺序必须是：先刷新 token，再判断是否登录。刷新拦截器拦截全部路径，登录拦截器排除：

- `/user/code`
- `/user/login`
- `/blog/hot`
- `/shop/**`
- `/shop-type/**`
- `/upload/**`
- `/voucher/**`

注册方式对照 `ref\hmdp\src\main\java\com\hmdp\config\MvcConfig.java`。拦截器如果自己 `new` 出来，`StringRedisTemplate` 要靠构造方法传进去。

### 4. 改 /user/me 和需要登录的旧接口

`/user/me` 改成返回 `UserHolder.getUser()`。

`BlogController` 里 `saveBlog`、`queryMyBlog` 已经在用 `UserHolder.getUser()`。拦截器生效后，这两个接口必须登录才能用。

`likeBlog` 今天仍只做 `liked + 1`，第 11 天再改成可取消。

### 5. 验收

1. 未登录打开首页，分类和热门笔记仍在
2. 未登录打开「我的」，应跳到登录页
3. 登录后再打开「我的」，能看到昵称
4. 重启后端，不要清 Redis，刷新「我的」仍保持登录
5. 在 Redis 里执行 `TTL login:token:你的token`，刷新页面后再看，过期时间应被重新拉长

## 收工

明天给 `GET /shop/{id}` 加缓存。对照：

`ref\hmdp\src\main\java\com\hmdp\service\impl\ShopServiceImpl.java`
