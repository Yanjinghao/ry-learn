# 第 8 天：一人一单和分布式锁

**目标：** 同一用户对同一张秒杀券只能下一单。单机 `synchronized` 和 Redis 锁都要亲手写一遍，并知道单机锁在集群下为什么不够。  
**预计：** 3 小时  
**今天不写：** Lua、Redisson、异步下单。

## 仓库

- 对照：`ref\hmdp` 的 `VoucherOrderServiceImpl`、`SimpleRedisLock`

## 做完应满足

- [ ] 同一用户连续抢同一张券，第二次返回「不能重复下单」
- [ ] 数据库里这个用户这张券只有一行订单
- [ ] 锁的粒度是用户，不是整张券
- [ ] Redis 锁用 `SET key value NX EX` 实现
- [ ] 能讲清为什么 `synchronized` 挡不住两个后端实例

## 步骤

### 1. 先复现一人多单

用同一个账号对同一张券连续点两次。如果昨天没做并发控制，通常会成功两次。

### 2. 在事务方法外加锁

不要在已经开启事务的方法内部才开始加锁。常见写法是：

1. `seckillVoucher` 里查出用户 id
2. 按用户 id 加锁
3. 调用另一个带 `@Transactional` 的创建订单方法
4. 释放锁

如果锁加在事务里面，可能出现：锁已经释放，事务还没提交，另一个请求又进来了。

创建订单时再查一次：

```text
user_id = 当前用户 AND voucher_id = 这张券
```

已经有订单就失败。

### 3. 先写 synchronized，再换成 Redis 锁

第一版可以对 `userId.toString().intern()` 加 `synchronized`。单机下一人一单能成立。

然后改成 Redis 锁：

- 获取锁：`SET lock:order:用户id 线程标识 NX EX 10`
- 释放锁：删除这个 key

今天锁的 value 可以先写死成 `1`。误删问题明天再修。

自己写一个简单的 `SimpleRedisLock`，包含 `tryLock` 和 `unlock`。不要第一天就上 Redisson。

### 4. 验收

1. 同一用户第二次抢购失败
2. 换一个用户仍能抢到
3. 两个用户抢不同券互不影响
4. Redis 里能看到加锁 key，请求结束后 key 消失

## 收工

明天解决锁误删，并用 Lua 保证释放锁的原子性。随后再接入 Redisson。
