# 第 9 天：锁误删、Lua 和 Redisson

**目标：** 只能释放自己加的锁。判断锁标识和删除锁要一次完成。再用 Redisson 重做一版可重入锁。  
**预计：** 3 小时  
**今天不写：** 异步秒杀。

## 仓库

- 对照：`ref\hmdp` 的 `SimpleRedisLock`、`unlock.lua`、`RedissonConfig`、`pom.xml` 里的 Redisson 依赖

## 做完应满足

- [ ] 锁的 value 是线程或 UUID 标识，不是固定的 `1`
- [ ] 释放锁前会核对该标识
- [ ] 核对和删除放在同一段 Lua 里执行
- [ ] `pom.xml` 加入 Redisson 后项目能启动
- [ ] 秒杀主路径至少有一版能跑通：自己的 Redis 锁或 Redisson 选一版作为当前实现
- [ ] 能讲清误删是怎么发生的

## 步骤

### 1. 先讲清误删

线程 A 拿到锁，业务执行太久，锁过期。  
线程 B 拿到同一把锁。  
线程 A 执行完后直接 `DEL`，把线程 B 的锁删了。  
线程 C 这时也能进来。

所以释放锁必须确认「这把锁还是我的」。

### 2. 用 Lua 释放锁

在 `backend\src\main\resources` 下新增 `unlock.lua`：

1. 用 `GET` 取出当前值
2. 和传入的标识比较
3. 相同才 `DEL`

Java 里用 `DefaultRedisScript` 执行。不要先 `GET` 再 `DEL`，这两步中间锁仍可能过期并被别人拿走。

### 3. 接入 Redisson

起步 `pom.xml` 没有 Redisson。对照完整仓库，加入：

```xml
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson</artifactId>
    <version>3.17.7</version>
</dependency>
```

再写 `RedissonConfig`，地址用 `redis://127.0.0.1:6379`，不要密码。

用 `redissonClient.getLock("lock:order:" + userId)` 替换自己的锁。`tryLock` 和 `unlock` 都放在原来的位置。

注意：Redisson 默认看门狗会续期，这和自己写的固定 10 秒过期不是一回事。笔记里写一句即可。

### 4. 验收

1. 一人一单仍然成立
2. 重启后项目能连上 Redis
3. 不看代码说出：为什么释放锁要先比对标识

自己的 Lua 锁和 Redisson 都写过即可。最终保留哪一版，在笔记里写明。

## 收工

明天把秒杀改成异步：Redis 先判断资格，数据库下单放到消息队列后面做。
