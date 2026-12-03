# 第 14 天：用户侧订单查询和操作

**目标：** 用户能看自己的历史订单和详情，能取消未接单的订单，能再来一单。催单今天只做校验。  
**预计：** 3 小时  
**今天不写：** WebSocket。催单方法末尾留一行注释：`第 16 天在这里推送`。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/user/OrderController.java` 其余方法，`OrderServiceImpl` 里的 `pageQuery`、`details`、`userCancelById`、`repetition`、`reminder`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 历史订单只含当前用户，可按状态分页
- [ ] 每行有 `orderDishes`，形如 `宫保鸡丁*2；单人套餐*1；`
- [ ] 待付款、待接单可以取消；已接单及之后不能取消
- [ ] 已支付订单被取消时 `pay_status` 变为 2
- [ ] 再来一单只改购物车，不新建订单

## 步骤

### 1. 准备三条不同状态的订单

至少要有：一条待接单且已支付、一条已取消、一条已接单（`status = 3`）。没有就复制一笔订单和它的明细，改 `number` 和 `status`。复制时用新的订单号。

### 2. 历史订单

`GET /user/order/historyOrders`，参数 `page`、`pageSize`、`status`。`status` 为空则不筛选。SQL 必须带 `user_id = 当前用户`。

查完订单后，对当前页每一笔再查 `order_detail`，拼 `orderDishes`。返回的 VO 用仓库里的 `OrderVO`，它继承或包含订单字段，并有 `orderDishes`。

`PageHelper.startPage` 只包住订单主表查询，不要包住后面查明细的循环，否则分页会被第二次查询冲掉。

### 3. 详情

`GET /user/order/orderDetail/{id}`。

先按 id 和当前 userId 查订单。不属于当前用户就抛「订单不存在」。再查明细，放进 `orderDetailList`。

### 4. 取消

`PUT /user/order/cancel/{id}`。body 可以有 `cancelReason`，没有就写「用户取消」。

- 订单不存在或不属于当前用户：拒绝
- `status` 是 3、4、5：抛「订单已接单或已完成，不能取消」
- 已经是 6：直接返回成功
- `status` 是 1 或 2：改为 6，写 `cancel_time`、`cancel_reason`
- 原 `pay_status` 为 1 时改为 2

注释写明：正式环境在改成退款状态之前要调用微信退款。本地只改这两列。

### 5. 再来一单

`POST /user/order/repetition/{id}`。

1. 订单必须属于当前用户。
2. 查出 `order_detail`。
3. 每条明细变成购物车行：`userId`、`name`、`image`、`dishId`、`setmealId`、`dishFlavor`、`number`、`amount`。
4. 插入前按第 10 天的规则合并。已有同样的菜加口味，或同样的套餐，就在原行上加数量。

不要调用 `submit`。

### 6. 催单

`GET /user/order/reminder/{id}`。

订单必须属于当前用户，且状态是 2、3、4 之一。待付款和已完成返回业务错误。方法最后留注释，第 16 天补推送。今天返回 `Result.success()`。

### 7. 验收

1. 不传 `status`，只能看到用户 1 的订单。用户 2 看不到。
2. `status=2` 只返回待接单。`orderDishes` 里的份数与 `order_detail.number` 一致。
3. 详情的明细条数正确。
4. 取消待接单且已支付的订单。状态 6，支付状态 2，有取消时间。
5. 取消 `status = 3` 的订单，被拒绝。
6. 对一笔已完成或已取消的订单再来一单。购物车出现当时的菜。再调一次添加，数量叠加，不是两套重复行。

如果库里没有待接单了，按第 12、13 天再做一笔，留给第 15 天。

## 收工

说明取消写哪张表，再来一单写哪张表，以及哪张表它们不应该写。
