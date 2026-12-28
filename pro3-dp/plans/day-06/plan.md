# 第 6 天：缓存击穿和工具封装

**目标：** 热点店铺缓存失效时，只有一个线程去查数据库并重建缓存。把缓存读写收进工具类，店铺查询不再堆一长串 Redis 代码。  
**预计：** 3 小时  
**今天不写：** 秒杀、分布式锁的完整封装。今天的锁只服务于重建缓存。

## 仓库

- 对照：`ref\hmdp` 的 `ShopServiceImpl`、`CacheClient`、`RedisData`

## 做完应满足

- [ ] 能讲出击穿和穿透的差别
- [ ] 互斥锁方案里，没抢到锁的线程会休眠后重试，而不是一起查库
- [ ] 重建完成后会释放锁
- [ ] `CacheClient` 至少提供：写缓存、带空值的查询
- [ ] 店铺查询改成调用工具类，结果和昨天一致

## 步骤

### 1. 先写互斥锁版本

热点 key 失效后，很多请求同时发现缓存没有。如果都去查库，就是击穿。

思路：

1. 缓存未命中时，先 `SET lock:shop:id 1 NX EX 10`
2. 抢到锁的线程再查一次缓存，防止重复重建
3. 查数据库，写入缓存
4. 释放锁
5. 没抢到锁的线程休眠几十毫秒，再走一遍查询

锁 key 用 `RedisConstants.LOCK_SHOP_KEY`。释放锁今天可以用 `DEL`。误删问题第 9 天再处理，笔记里先记一笔。

### 2. 逻辑过期先看懂，不要求今天替换主路径

逻辑过期不给 Redis key 设真正的 TTL，而是在 JSON 里放一个 `expireTime`。  
发现逻辑时间过期后，抢到锁的线程开独立线程重建，其他线程直接返回旧数据。

`RedisData` 这个类起步代码里已经有。今天读懂它即可。主路径继续用「物理过期 + 互斥锁 + 空值」。

### 3. 封装 CacheClient

新建 `com.hmdp.utils.CacheClient`，至少做这些方法：

- `set(key, value, time, unit)`
- `setWithLogicalExpire(...)` 可以先留着
- `queryWithPassThrough(keyPrefix, id, type, dbFallback, time, unit)`

`queryById` 改成调用 `queryWithPassThrough`，数据库查询用函数传入，例如 `this::getById`。

封装之后再测：

- `/shop/1` 仍能返回店铺
- `/shop/9999` 仍能挡住穿透
- 改店铺后缓存仍会失效

### 4. 口头验收

不看代码回答：

1. 为什么释放锁要放在 `finally`
2. 为什么抢到锁之后还要再查一次缓存
3. 空值和热点重建分别解决什么问题

## 收工

明天开始优惠券秒杀。先做全局唯一 ID 和基础下单。对照：

- `ref\hmdp\src\main\java\com\hmdp\utils\RedisIdWorker.java`
- `ref\hmdp\src\main\java\com\hmdp\service\impl\VoucherOrderServiceImpl.java`
