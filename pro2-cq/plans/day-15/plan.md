# 第 15 天：管理端订单

**目标：** 管理端可以搜索订单、看各状态数量，并把一笔订单从待接单点到已完成。  
**预计：** 3 小时  
**今天不写：** 来单声音。状态先在页面和数据库里走通。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/admin/OrderController.java`、`OrderServiceImpl` 里管理端那几个方法
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts ，在 `src/api` 搜索 `order`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 搜索支持订单号、手机号、状态、下单时间范围，并分页
- [ ] 列表有 `orderDishes`，详情有明细
- [ ] 统计三个数字：待接单、已接单、派送中
- [ ] 非法状态流转不会改表
- [ ] 拒单和商家取消时，已支付订单的 `pay_status` 变为 2

## 步骤

### 1. 对前端 url

打开管理端订单页，F12 看搜索请求；同时打开 `src/api` 里的订单文件。路径以文件为准，预期是：

| 动作 | 后端 |
| --- | --- |
| 搜索 | `GET /admin/order/conditionSearch` |
| 统计 | `GET /admin/order/statistics` |
| 详情 | `GET /admin/order/details/{id}` |
| 接单 | `PUT /admin/order/confirm` |
| 拒单 | `PUT /admin/order/rejection` |
| 取消 | `PUT /admin/order/cancel` |
| 派送 | `PUT /admin/order/delivery/{id}` |
| 完成 | `PUT /admin/order/complete/{id}` |

接单、拒单、取消的 body 用 `OrdersConfirmDTO`、`OrdersRejectionDTO`、`OrdersCancelDTO`。先打开这三个类看字段，再写 Controller。确认和取消至少有 `id`，拒单和取消还有原因字段。

这些接口走管理端拦截器，用员工头 `token`。在 8888 页面上点，不用 Postman，除非要测非法流转。

### 2. 搜索和统计

搜索条件：`number`、`phone`、`status`、`beginTime`、`endTime`、`page`、`pageSize`。时间作用在 `order_time` 上。前端传什么格式，就按那个格式解析，不要改前端。

分页查订单之后，再给当前页拼 `orderDishes`。和用户端一样，`PageHelper` 不要包住查明细的查询。

统计直接三条 count：

- `toBeConfirmed`：status = 2
- `confirmed`：status = 3
- `deliveryInProgress`：status = 4

返回类型用已有的 `OrderStatisticsVO`。

详情：`GET /details/{id}` 不分用户，管理端可以看任何订单。带上明细列表。

### 3. 状态只允许这样变

写一个私有方法 `checkStatus(orders, expected)`，当前状态不是预期值就抛「订单状态不允许该操作」。

| 操作 | 当前状态必须是 | 改成 |
| --- | --- | --- |
| 接单 | 2 | 3 |
| 拒单 | 2 | 6，写 `rejection_reason`、`cancel_time` |
| 商家取消 | 2 或 3 或 4 | 6，写 `cancel_reason`、`cancel_time` |
| 派送 | 3 | 4 |
| 完成 | 4 | 5，写 `delivery_time` |

拒单和商家取消时，若 `pay_status` 为 1，改为 2。注释标明正式环境要调微信退款。

更新 SQL 带上旧状态：`where id = ? and status = ?`。行数为 0 就抛异常，避免重复点击。

### 4. 验收

准备一笔待接单且已支付的订单。

1. 管理端按手机号搜到它，摘要份数正确。统计里的待接单数量包含它。
2. 接单。状态变为 3，刷新后统计数字变化。
3. Postman 用员工 token 对同一笔再接一次，被拒绝。
4. 页面上派送，状态 4；完成，状态 5，`delivery_time` 有值。
5. 另做一笔待接单并拒单。详情里能看到拒绝原因，支付状态为 2。
6. 对已完成订单调用派送，被拒绝。

再留一笔停在待接单的订单给第 16 天。没有就再支付一笔。

## 收工

画出 1 到 6 哪些箭头存在。不存在的箭头对应今天哪一次被拒绝的请求。
