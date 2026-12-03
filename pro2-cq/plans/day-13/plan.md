# 第 13 天：支付结果与超时关单

**目标：** 待付款订单可以变成已支付、待接单。超过 15 分钟仍未支付的订单会被定时任务取消。  
**预计：** 3 小时  
**今天不写：** 历史订单、管理端接单、WebSocket。不调用微信支付。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `controller/user/OrderController.java` 的支付方法
  - `controller/user/PayNotifyController.java`（只看，今天不实现回调验签）
  - `task/OrderTask.java`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 支付后 `pay_status = 1`，`status = 2`，`checkout_time` 有值
- [ ] 不能支付别人的订单，也不能重复支付
- [ ] 定时任务只取消「待付款且下单时间早于 15 分钟前」的订单
- [ ] 派送中且下单时间早于 60 分钟前的订单会被标成已完成
- [ ] 笔记写明：正式环境是微信支付回调把状态改成待接单

## 步骤

### 1. 找到昨天的订单

```sql
SELECT id, number, status, pay_status, user_id, order_time
FROM orders
WHERE status = 1;
```

没有就按第 12 天再提交一笔。

### 2. 支付接口

打开 `OrdersPaymentDTO`，字段是 `orderNumber`、`payMethod`。

`PUT /user/order/payment`：

1. 按订单号查询，并且 `user_id` 等于当前用户。查不到抛「订单不存在」。
2. 只有 `status` 为待付款且 `pay_status` 为未支付才继续。否则抛「订单状态不允许支付」。
3. 更新为已支付、待接单，`checkout_time = now()`。
4. 返回 `Result.success()`。`OrderPaymentVO` 若已存在，`nonceStr`、`paySign`、`timeStamp`、`signType`、`packageStr` 填占位字符串。小程序真环境不会用这些占位值。

`OrderMapper` 增加按 `number` 查询，以及按 id 更新状态的方法。更新时带上原来的状态条件：`where id = ? and status = 1`。更新行数为 0 就当失败，避免两个请求同时支付。

在 `OrderServiceImpl` 的支付方法上面写注释，不要写成空话，写这两句：

- 正式环境这里调用微信统一下单，把支付参数返回给小程序，订单仍是待付款。
- 微信再回调 `PayNotifyController`，验签通过后才把订单改成已支付、待接单。
- 本地没有商户号，所以这两步收成了现在这一个更新。

### 3. 定时任务

启动类或一个配置类上加 `@EnableScheduling`。

新建 `com.sky.task.OrderTask`。两个方法都是 `@Scheduled(cron = "0 * * * * ?")`，每分钟第 0 秒。

超时未支付：

```sql
update orders
set status = 6,
    cancel_reason = '支付超时，自动取消',
    cancel_time = now()
where status = 1
  and order_time < date_sub(now(), interval 15 minute)
```

派送超时：

```sql
update orders
set status = 5
where status = 4
  and order_time < date_sub(now(), interval 60 minute)
```

用一条 SQL 完成，不要把全部历史订单查进内存。

### 4. 验收

1. 对待付款订单调用支付。状态变为 2，支付状态变为 1，`checkout_time` 非空。
2. 同一订单号再支付一次，被拒绝，状态不变。
3. 用户 2 的头去支付用户 1 的订单，被拒绝。
4. 另造一条待付款订单，把 `order_time` 改成 20 分钟前。等到下一分钟，状态变为 6，原因是支付超时。已支付的那条不变。
5. 手工把一条订单改成 `status = 4`、`order_time` 为 2 小时前。下一分钟变为 5。

第 1 步的待接单订单留着。若被后面的步骤改掉，再支付一笔新的，留给第 15 天。

## 收工

说明本地支付接口代替了微信流程里的哪一步，以及两条定时 SQL 的 WHERE 条件。
