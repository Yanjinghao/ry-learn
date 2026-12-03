# 第 12 天：提交订单

**目标：** 购物车变成一条 `orders` 和若干 `order_detail`，购物车被清空。订单是待付款。  
**预计：** 3 小时  
**今天只做这一个接口。** 不写支付、定时任务、管理端接单。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/user/OrderController.java` 里的 `submit`，以及 `service/impl/OrderServiceImpl.java` 的 `submit`
- 讲义：https://github.com/shuhongfan/sky-take-out
- 小程序：在 `WeiXinApp` 里搜 `order/submit`，核对字段名

## 做完应满足

- [ ] 打烊、地址不属于当前用户、购物车为空，这三种情况都不插入订单
- [ ] 成功时 `status = 1`，`pay_status = 0`
- [ ] 金额等于每行单价乘数量之和，不采用前端传来的金额
- [ ] 明细行数等于提交前购物车行数
- [ ] 成功后当前用户购物车为空
- [ ] 中途异常时三张表都回到提交前

## 步骤

### 1. 准备数据

- Redis：`GET SHOP_STATUS` 必须是 `1`。不是就用管理端打开营业。
- 用户 1 有第 11 天的默认地址，记下 `addressBookId`。
- 用户 1 的购物车至少有一行菜和一行套餐。没有就按第 10 天再加。
- 心算金额：每行 `amount * number` 再相加。

### 2. 看 DTO

打开 `OrdersSubmitDTO`。应包含 `addressBookId`、`payMethod`、`remark`、`estimatedDeliveryTime`、`deliveryStatus`、`tablewareNumber`、`tablewareStatus`、`packAmount`、`amount`。

返回用 `OrderSubmitVO`：`id`、`orderNumber`、`orderAmount`、`orderTime`。

### 3. Mapper

`OrderMapper.insert`，回填 `id`。列很多，按 `orders` 表和 `Orders` 实体对齐，用 XML 写全。不要用 `select *` 的反向去猜。

`OrderDetailMapper.insertBatch`。

购物车清空用第 10 天的 `deleteByUserId`。

### 4. submit 方法

`OrderServiceImpl.submit` 加 `@Transactional`。顺序固定：

1. Redis 键 `SHOP_STATUS` 不是 1，抛「店铺已打烊」。
2. 用 `addressBookId` **和当前 userId** 查地址。查不到抛「地址有误」。
3. 查当前用户购物车。空则抛「购物车为空」。
4. 组装 `Orders`：
   - `BeanUtils.copyProperties(address, orders)` 之后立刻 `orders.setId(null)`。地址的 id 不能变成订单的 id。
   - `setAddressBookId(address.getId())`
   - `setUserId`、`setOrderTime(LocalDateTime.now())`
   - `setNumber(String.valueOf(System.currentTimeMillis()))`
   - `setStatus(1)`、`setPayStatus(0)`
   - `setPhone`、`setConsignee`
   - `address` 拼成省名 + 市名 + 区名 + 详细地址
   - 备注、支付方式、预计送达、餐具、打包费从 DTO 来
   - `amount` 用购物车重算。购物车的 `amount` 是单价
5. `orderMapper.insert(orders)`。
6. 每一行购物车变成 `OrderDetail`：`name`、`image`、`dishId`、`setmealId`、`dishFlavor`、`number`、`amount`，`orderId` 用刚得到的订单 id。`insertBatch`。
7. `shoppingCartMapper.deleteByUserId`。
8. 返回 VO。`orderAmount` 用订单上算好的金额。

Controller：`@RequestMapping("/user/order")`，`@PostMapping("/submit")`。

状态数字从今天起用常量类，不要在各处写死。对照仓库里有 `com.sky.entity.Orders` 上的常量，或单独的常量类。以你 `backend` 里已经复制过来的为准：

| 值 | 含义 |
| --- | --- |
| 1 | 待付款 |
| 2 | 待接单 |
| 3 | 已接单 |
| 4 | 派送中 |
| 5 | 已完成 |
| 6 | 已取消 |

支付状态：0 未支付，1 已支付，2 退款。

### 5. 验收

1. 正常提交。`orders` 一行，状态 1，支付状态 0。收货人、电话与地址簿一致。地址是中文全称，不是行政区划编码。
2. `order_detail` 行数等于刚才的购物车。套餐那行 `setmeal_id` 有值、`dish_id` 为空。金额与心算一致。
3. 该用户 `shopping_cart` 为 0 行。
4. 管理端改为打烊，先加一条购物车再提交。失败，且没有新订单。测完改回营业。
5. `addressBookId` 传用户 2 的地址。失败。
6. 购物车为空时提交。失败。

留下一条成功的待付款订单，记下 `id` 和 `number`。第 13 天用它支付。如果第 4 步把唯一成功订单弄乱了，再走一次正常提交。

## 收工

合上代码，按顺序说出读了哪些数据、写了哪些表。说不清 `setId(null)` 那一步，就回到实现里再看一次拷贝地址的代码。
