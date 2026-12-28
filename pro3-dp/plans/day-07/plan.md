# 第 7 天：全局 ID、秒杀下单、超卖

**目标：** 登录用户能抢一张秒杀券。库存扣减后不会变成负数。订单 id 不用数据库自增。  
**预计：** 3 小时  
**今天不写：** 一人一单、分布式锁、异步下单。同一用户连点可能买到多张，这是明天要修的问题。

## 仓库

- 对照：`ref\hmdp` 的 `RedisIdWorker`、`VoucherOrderServiceImpl.seckillVoucher` 的前半段

## 做完应满足

- [ ] `POST /voucher-order/seckill/{id}` 不再返回「功能未完成」
- [ ] 未登录调用返回 401
- [ ] 不在秒杀时间内返回失败
- [ ] 库存不足返回失败
- [ ] 下单成功后 `tb_seckill_voucher.stock` 减 1，`tb_voucher_order` 多一行
- [ ] 订单 id 由 Redis 全局 ID 生成
- [ ] 库存为 0 后再抢，库存仍是 0

## 步骤

### 1. 先看表和现成接口

- `tb_voucher`：券的标题、支付金额、类型
- `tb_seckill_voucher`：`stock`、`begin_time`、`end_time`
- `GET /voucher/list/{shopId}` 已经能查出店铺的券
- `POST /voucher/seckill` 已经能新增秒杀券

打开一家有券的店铺详情页，确认页面能列出优惠券。秒杀按钮现在会失败。

### 2. 写 RedisIdWorker

订单表如果继续用数据库自增，分库后会冲突，也不适合提前把订单号返回给前端。

`RedisIdWorker.nextId(keyPrefix)` 做两段：

1. 高位：当前时间戳减去一个固定起点
2. 低位：`INCR icr:` + 日期，作为当天序号

最后把两段拼成一个 `long`。对照 `RedisIdWorker` 时重点看位运算，不要先抄完整类再倒推。

### 3. 实现基础秒杀

`VoucherOrderController.seckillVoucher` 改为调用 Service。

`seckillVoucher` 今天按这个顺序：

1. 查秒杀券
2. 判断开始、结束时间
3. 判断库存是否大于 0
4. 扣减库存。先用 `stock = stock - 1`，并带上 `stock > 0` 条件
5. 创建订单：用户 id、券 id、全局订单 id
6. 返回订单 id

扣库存和写订单要放在同一个事务里。

### 4. 验收超卖

把某张测试券库存改成 1。用两个登录用户几乎同时下单，或者自己快速点两次。  
今天允许同一用户买到两张，但不允许库存变成负数，也不允许出现两笔成功订单却只扣了一次库存这种对不上的情况。

如果出现超卖，检查扣库存时有没有带 `stock > 0`。只在 Java 里先查再减，并发下仍会超卖。

### 5. 页面验收

登录后打开店铺详情，点抢购。成功后记下订单号。到数据库确认订单和库存。

## 收工

明天做一人一单。同一用户对同一张券只能成功一次。
