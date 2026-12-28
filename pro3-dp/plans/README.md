# 点评学习计划

工程目录：`D:\workspace\ry\pro3-dp`  
每天一份：`plans/day-01/plan.md` … `plans/day-16/plan.md`  
每天约 3 小时。业务代码自己写，页面点不通时再打开对照仓库里的同名类。

课程视频：[Redis 入门到实战](https://www.bilibili.com/video/BV1cr4y1671t)，从实战篇开始。视频里的 Redis 地址、前端启动方式和本机不一致，以本计划为准。

## 仓库

| 用途 | 地址 | 位置 |
| --- | --- | --- |
| 起步空壳。实体、Mapper、Controller 骨架已有 | https://github.com/cs001020/hmdp 的 `init` 分支 | `backend` |
| 完整实现。只对照，不在里面改 | 同上仓库的 `master` 分支 | `ref\hmdp` |
| Vue 前端。`npm run serve` 启动 | 本机已改好 | `frontend` |

第 1 天这些目录已经放好，不用再克隆。

## 本机约定

- 后端端口 **8082**。苍穹外卖继续用 8081，管理端继续用 8888。
- 前端页面端口 **8090**。请求先打到 `/api/...`，Vue 开发服务去掉 `/api` 后转到 `http://127.0.0.1:8082`。
- 统一返回体看 `success`。成功是 `true`，失败看 `errorMsg`。不要改成苍穹外卖的 `code=1`。
- 登录令牌放在请求头 `authorization`。
- MySQL：`root / admin`，端口 3306，库名 `hmdp`。
- Redis：Docker 容器 `redis`，端口 6379，无密码。当前是 7.x，附近商户可以用 `GEOSEARCH`。
- 验证码不发真实短信。发送成功后看后端日志，或查 Redis 的 `login:code:手机号`。
- 种子用户手机号可用 `13686869696`。新手机号验证通过后会自动注册。
- 探店图片存到 `frontend\public\imgs\`。
- 接口用浏览器页面或 curl 测。

## 目录

```text
pro3-dp/
  plans/
  backend/                 init 空壳，每天往这里写
  frontend/                Vue 前端
  ref/hmdp/                master 完整实现
  hmdp.sql
```

## 起步时已经能用的接口

这些在 `init` 里已经写好，第 1 天用来确认环境：

- `GET /shop-type/list`
- `GET /shop/{id}`、`POST /shop`、`PUT /shop`
- `GET /shop/of/type`、`GET /shop/of/name`
- `GET /blog/hot`、`PUT /blog/like/{id}`、`POST /blog`、`GET /blog/of/me`
- `GET /voucher/list/{shopId}`、新增普通券和秒杀券
- `POST /upload/blog`

这些还没做，页面点了会失败，按天补：

- 登录、验证码、`/user/me`
- `GET /blog/{id}`、点赞排行
- 秒杀下单
- 关注、Feed、附近商户、签到

## 日程

| 天 | 主题 | 做完能看到什么 |
| --- | --- | --- |
| [01](day-01/plan.md) | 导库、启动空壳和前端 | 首页出现分类和热门笔记 |
| [02](day-02/plan.md) | Session 短信登录 | 验证码登录成功，`/user/me` 有用户 |
| [03](day-03/plan.md) | Redis 登录、拦截器、续期 | 重启后端后仍保持登录 |
| [04](day-04/plan.md) | 商户缓存和双写一致 | 第二次查店铺走 Redis，改完再查是新数据 |
| [05](day-05/plan.md) | 缓存穿透、雪崩 | 查不存在的 id 不会反复打数据库 |
| [06](day-06/plan.md) | 缓存击穿和工具封装 | 热点 key 失效时只有一个线程重建缓存 |
| [07](day-07/plan.md) | 全局 ID、秒杀下单、超卖 | 能下一单，库存不会变成负数 |
| [08](day-08/plan.md) | 一人一单和分布式锁 | 同一用户抢同一张券只能成功一次 |
| [09](day-09/plan.md) | 锁误删、Lua、Redisson | 锁只能被持有者释放 |
| [10](day-10/plan.md) | Stream 异步秒杀 | 接口先返回订单号，数据库稍后出现订单 |
| [11](day-11/plan.md) | 达人探店 | 能看详情、点赞、取消点赞、看排行 |
| [12](day-12/plan.md) | 关注、取关、共同关注 | 博主页能关注，共同关注列表正确 |
| [13](day-13/plan.md) | Feed 推送和滚动分页 | 关注页能刷到关注的人的新笔记 |
| [14](day-14/plan.md) | 附近商户 GEO | 按距离排序，并能翻页 |
| [15](day-15/plan.md) | 签到 BitMap、UV | 当天签到成功，连续天数能算出来 |
| [16](day-16/plan.md) | 全链路验收 | 登录、逛店、秒杀、发笔记、关注能走通 |

每天只打开当天的 `plan.md`。步骤按编号做。验收有一项失败，就不进入下一天。
