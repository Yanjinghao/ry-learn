# 第 10 天：Redis 消息队列和异步秒杀

**目标：** 抢购接口先在 Redis 里判断库存和一人一单，成功后立刻返回订单号。真正写数据库由后台线程消费 Stream 完成。  
**预计：** 3 小时  
**今天不写：** 支付、超时关单。

## 仓库

- 对照：`ref\hmdp` 的 `seckill.lua`、`VoucherOrderServiceImpl` 里的 Stream 消费逻辑

## 做完应满足

- [ ] 能说出 List、PubSub、Stream 三种队列的差别，至少 Stream 要在项目里用起来
- [ ] 秒杀资格判断在 Lua 里完成，包含库存和一人一单
- [ ] 接口成功时立刻返回订单 id，不必等数据库插入完成
- [ ] 稍后 `tb_voucher_order` 能查到这张订单，库存被扣减
- [ ] 同一用户再次抢购失败
- [ ] 启动时如果没有消费者组，代码会创建 `stream.orders` 的 `g1`

## 步骤

### 1. 三种队列只要求 Stream 落地

- List：`LPUSH` / `BRPOP`，消息取走就没了
- PubSub：没有订阅者时消息会丢
- Stream：可以有消费者组，消息能确认

今天用命令在 Redis 里各试一次即可。项目主路径用 Stream。

### 2. 把库存提前放进 Redis

新增秒杀券时，把库存写入 `seckill:stock:券id`。  
已有测试券可以手工：

```powershell
docker exec redis redis-cli SET seckill:stock:1 10
```

具体券 id 以你库里的秒杀券为准。

### 3. 写 seckill.lua

Lua 里做三件事：

1. 库存不足返回 1
2. 用户已在 `seckill:order:券id` 这个 Set 里，返回 2
3. 否则扣库存、把用户放进 Set、`XADD stream.orders`，返回 0

Java 根据返回值决定失败还是返回订单 id。订单 id 仍用第 7 天的全局 ID，在进 Lua 之前生成，并作为消息字段传进去。

### 4. 后台消费

项目启动后开一个线程：

1. 没有消费者组就 `XGROUP CREATE stream.orders g1 0 MKSTREAM`
2. 循环 `XREADGROUP GROUP g1 c1 COUNT 1 BLOCK 2000 STREAMS stream.orders >`
3. 读到消息后写数据库：扣库存、插订单
4. `XACK`

完整仓库启动时如果没建组会报 `NOGROUP`。你的代码要自己处理这件事。

数据库扣库存继续带 `stock > 0`。Redis 已经挡过一次，数据库仍要兜底。

### 5. 验收

1. 登录后抢购，页面马上提示成功
2. 立刻查库，订单可能还没出现；等一秒再查，订单出现
3. 同一用户再抢，失败
4. Redis 执行 `XINFO GROUPS stream.orders`，能看到 `g1`

如果接口成功但库里一直没有订单，去看消费线程有没有报错，以及有没有 `XACK`。

## 收工

明天做达人探店：补 `GET /blog/{id}`，把点赞改成可取消，并做点赞排行。
