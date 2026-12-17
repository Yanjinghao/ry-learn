# 第 20 天：全链路验收

**目标：** 从管理端备菜到用户下单、支付、接单、完成，自己走一遍。不看代码能讲清提交订单那一次请求。  
**预计：** 3 小时  
**今天不写：** 新接口。不换成真实微信支付，不换成阿里云 OSS。

## 仓库

- 对照后端：https://github.com/Danyhug/heima_sky_take_out
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts
- 讲义：https://github.com/shuhongfan/sky-take-out

今天只有主路径走不通时才打开对照仓库，打开和失败接口同名的那一个类。

## 做完应满足

- [ ] 主路径 14 步走完，中间不用 Navicat 改状态
- [ ] 三条拒绝路径仍然有效
- [ ] 笔记里的「提交订单」类和表清单是自己写的
- [ ] 前 19 天没做完的验收，要么今天补上，要么在笔记里写明原因

## 步骤

### 1. 拉起环境

```powershell
docker start redis
```

启动 `com.sky.SkyApplication`，确认端口 8081。  
管理端：

```powershell
cd D:\workspace\ry\pro2-cq\admin
$env:NODE_OPTIONS="--openssl-legacy-provider"
npm run serve
```

打开 `http://localhost:8888`，`admin / 123456` 能进首页。Postman 的 `baseUrl` 仍是 `http://127.0.0.1:8081`（环境 `sky-local`）。

### 2. 主路径

按顺序做。某一步失败就停，修完从这一步重做，不要用 SQL 把状态改到下一步。

1. 管理端确认店铺营业。`GET SHOP_STATUS` 为 1。
2. 新建菜品分类，新增一道带口味的菜，图片 URL 在浏览器能打开，菜为起售。
3. 新建套餐分类，用这道菜做套餐，套餐起售。
4. Postman：`POST /user/user/login`，body `{"code":"dev-user-final"}`。保存返回的 token，后面的头名是 `authentication`。
5. `GET /user/dish/list` 和 `GET /user/setmeal/list` 能看到刚建的菜和套餐。看不到就修起售过滤，不要换旧数据。
6. 菜加入购物车并带口味字符串，套餐也加入。再加一次菜。表里菜只有 1 行，`number = 2`。
7. 新增一条默认地址。
8. `POST /user/order/submit`。核对 `orders` 一行、`order_detail` 两行、购物车为空、状态为待付款、支付状态为未支付。金额是单价乘数量。
9. 立刻把这次请求经过的类和表写进笔记，再继续。
10. `PUT /user/order/payment`。状态变为待接单，支付状态为已支付。管理端开着时应收到来单，`type` 为 1。
11. 管理端接单、派送、完成。不要用 SQL 改这三步。
12. `GET /user/order/historyOrders` 能看到这张已完成订单，`orderDishes` 份数正确。
13. `POST /user/order/repetition/{id}`。购物车恢复，`orders` 没有自动多出一张。
14. 数据统计把今天算进区间。营业额包含这张已完成订单。

第 8 步之后笔记要能回答：

- 进了哪个 Controller 方法、哪个 Service 方法
- 读了 Redis 的哪个键，读了哪几张表
- 写了哪几张表，订单状态和支付状态写成了多少
- 事务从哪里开始。插入明细之前抛错的话，购物车还在不在

### 3. 三条拒绝路径

用主路径之外的数据，避免改坏刚完成的订单。

1. 店铺改为打烊，购物车里加一件再提交。失败，且没有新订单。测完改回营业。
2. 新建一道起售菜，直接删除，被拒绝。停售后可以删除。
3. 再提交一张订单，不要支付。把这条的 `order_time` 改到 20 分钟前。这里允许改时间。下一分钟状态变为已取消，原因是支付超时。

### 4. 对照清单

把下面这份抄进自己的笔记，每一项标「能」或「不能」。不能的写原因。不要把勾写回计划文件。

- 员工登录和员工管理
- 分类、菜品、口味、套餐
- 图片 URL 可打开
- 营业状态在重启后端后还在
- 用户登录的本地分支，头名 `authentication`
- 购物车按口味合并
- 默认地址只有一条
- 下单事务
- 本地支付和 15 分钟关单
- 管理端从待接单到完成
- 来单或催单至少通一种
- 统计日期补 0
- 导出的 xlsx 能打开
- 改菜后用户端看不到旧缓存

## 收工

主路径 14 步走完，这 20 天的计划就结束。之后只做一件事：把支付方法上面的注释展开成阅读笔记，写清统一下单和支付回调各改哪一个状态；或者把上传从本地目录换成 `AliOssUtil`。不要两件一起改。
