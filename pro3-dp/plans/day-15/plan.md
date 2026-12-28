# 第 15 天：签到 BitMap 和 UV 统计

**目标：** 登录用户每天可以签到一次。能统计本月截至今天的连续签到天数。再用 HyperLogLog 做一次 UV 统计练习。  
**预计：** 3 小时  
**今天不写：** 积分商城、真实流量统计页面。

## 仓库

- 对照：`ref\hmdp` 的 `UserController`、`UserServiceImpl.sign`、`signCount`

## 做完应满足

- [ ] `POST /user/sign` 把今天对应的 bit 设为 1
- [ ] 同一天重复签到不会把连续天数算乱
- [ ] `GET /user/sign/count` 返回截至今天的连续签到天数
- [ ] Redis key 按用户和月份区分，例如 `sign:用户id:202612`
- [ ] 能用 `PFADD`、`PFCOUNT` 统计一组 UV，并说出它有误差
- [ ] 未登录调用签到接口返回 401

## 步骤

### 1. 补签到接口

在 `UserController` 增加：

- `POST /user/sign`
- `GET /user/sign/count`

`IUserService` 增加 `sign`、`signCount`。

### 2. 用 BitMap 记录每天是否签到

一个月最多 31 天，适合用 bit 记录：

1. 取当前用户和当天日期
2. key 用 `sign:userId:yyyyMM`
3. offset 用 `dayOfMonth - 1`
4. `SETBIT key offset 1`

`tb_sign` 这张表课程主路径可以不用。今天以 Redis 为准。

### 3. 统计连续签到

从今天开始往前数，遇到第一个 0 就停止。

Redis 可以用：

```text
BITFIELD key GET uN 0
```

`N` 是今天是本月的第几天。拿到数字后，从最低位开始判断，连续多少个 1 就是连续签到天数。

注意：今天如果还没签到，连续天数按课程要求计算。先看对照实现，再决定「今天没签到时返回 0」还是「从昨天开始算」。选定一种后，接口和笔记保持一致。

### 4. HyperLogLog 练习

UV 是独立访客。不要为了今天的练习去改首页。单独写一个测试类或临时接口：

1. 循环 `PFADD uv:test user1 user2 ...`
2. 故意重复加入一部分用户
3. `PFCOUNT uv:test` 看结果接近真实去重人数

笔记里写清：

- PV 是浏览次数
- UV 是去重后的人数
- HyperLogLog 占用内存很小，但结果是近似值

### 5. 验收

1. 登录后调用签到
2. Redis 执行 `GETBIT sign:... offset` 得到 1
3. 再查连续签到天数
4. 换一天的 offset 自己在 Redis 里模拟一次，确认统计逻辑

页面如果还没有签到按钮，用 curl 或 Postman 测接口即可。请求头带上 `authorization`。

## 收工

明天做全链路验收。不写新功能，把 15 天的主路径走一遍。
