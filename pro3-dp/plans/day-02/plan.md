# 第 2 天：基于 Session 的短信登录

**目标：** 发送验证码后，用手机号和验证码登录成功；`GET /user/me` 能返回当前用户。  
**预计：** 3 小时  
**今天不写：** Redis 共享 Session、登录拦截器。重启后端后需要重新登录，这是今天的正常结果。

## 仓库

- 对照后端：`ref\hmdp`
- 今天写完如果对不上，只打开 `UserServiceImpl` 的 `sendCode`、`login`，以及 `UserController`。对照仓库里验证码已经改存 Redis，今天先按 Session 写，不要整段抄 Redis 版。

## 做完应满足

- [ ] 手机号格式错误时返回「手机号格式错误」
- [ ] 发送验证码成功后，后端日志能看到 6 位验证码
- [ ] 验证码错误时不能登录
- [ ] 已有手机号 `13686869696` 能登录，新手机号会自动注册
- [ ] 登录成功后 `GET /user/me` 返回用户 `id`、`nickName`，没有手机号和密码
- [ ] 返回给前端的用户对象是 `UserDTO`，不是完整的 `User`

## 步骤

先启动 Redis、后端、前端。前端在 `frontend` 里执行 `npm run serve`。页面地址是 `http://localhost:8090`。

### 1. 看已有的类，不要重写

- `LoginFormDTO`：`phone`、`code`、`password`
- `UserDTO`：`id`、`nickName`、`icon`
- `RegexUtils.isPhoneInvalid`
- `UserHolder`：把当前用户放到 ThreadLocal
- `SystemConstants.USER_NICK_NAME_PREFIX`，值是 `user_`

`IUserService` 今天先加上两个方法：`sendCode`、`login`。签到方法第 15 天再加。

### 2. 实现发送验证码

在 `UserController.sendCode` 里调用 `userService.sendCode(phone, session)`。

`UserServiceImpl.sendCode` 按这个顺序写：

1. 用 `RegexUtils.isPhoneInvalid` 校验手机号
2. 用 `RandomUtil.randomNumbers(6)` 生成验证码
3. 把验证码存进 `session.setAttribute("code", code)`
4. 用日志打印验证码，代替真实短信
5. 返回 `Result.ok()`

前端登录页会请求 `POST /user/code?phone=...`。成功后页面开始倒计时。

### 3. 实现登录和自动注册

`UserController.login` 调用 `userService.login(loginForm, session)`。

`login` 按这个顺序写：

1. 校验手机号
2. 从 Session 取出验证码，和用户提交的比对
3. 不一致就返回失败
4. 按手机号查 `tb_user`
5. 用户不存在就新建：手机号、昵称 `user_` 加随机串
6. 把 `UserDTO` 存进 Session，键名自己定，例如 `user`
7. 返回 `Result.ok()`。前端登录成功后会自己跳转，今天可以不返回 token

注意：Session 里存 `UserDTO`，不要把带手机号的 `User` 直接返回给前端。

### 4. 实现 /user/me

`UserController.me` 从 Session 取出用户并返回。现在这个方法还返回「功能未完成」。

同时改「我的」页面依赖的登录态：登录成功后打开「我的」，应能看到昵称。如果 `/user/me` 失败，前端会跳回登录页。

### 5. 用页面和 curl 各测一遍

页面：打开 `http://localhost:8090/login`，勾选协议，用 `13686869696` 收验证码。验证码看后端日志。

curl 示例：

```powershell
curl -X POST "http://localhost:8082/user/code?phone=13686869696"
```

登录要用同一个 Session，浏览器测更直观。至少确认：

- 错误验证码失败
- 正确验证码成功
- 新手机号登录后，`tb_user` 多一行

### 6. 今天故意留下的问题

关掉后端再启动，原来的登录会失效。这是 Session 放在单机内存里的结果，明天用 Redis 解决。先把这个问题记在笔记里，不要今天提前改。

## 收工

明天把验证码和用户从 Session 挪到 Redis，并补上拦截器。对照：

- `ref\hmdp\src\main\java\com\hmdp\service\impl\UserServiceImpl.java`
- `ref\hmdp\src\main\java\com\hmdp\interceptor\LoginInterceptor.java`
- `ref\hmdp\src\main\java\com\hmdp\interceptor\RefreshTokenInterceptor.java`
