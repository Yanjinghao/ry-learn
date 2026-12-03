# 第 10 天：购物车

**目标：** 同一用户、同一菜品、同一口味合并数量；口味不同则新开一行；套餐单独成行。  
**预计：** 3 小时  
**今天不写：** 地址簿和下单。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `controller/user/ShoppingCardController.java`（类名是 Card，路径仍是 `/user/shoppingCart`）
  - `service/impl/ShoppingCartServiceImpl.java`
  - `mapper/ShoppingCartMapper.java`
- 小程序请求可在 `ref\heima_sky_take_out\WeiXinApp` 里搜 `shoppingCart`
- 讲义：https://github.com/shuhongfan/sky-take-out

你自己的类名写成 `ShoppingCartController`。路径必须是 `/user/shoppingCart`，和对照类上的 `@RequestMapping` 一致。

## 做完应满足

- [ ] 相同菜品和口味只加 `number`，不插入第二行
- [ ] 口味字符串不同会插入另一行
- [ ] 数量减到 0 时删除该行
- [ ] 清空只删除当前用户
- [ ] 用户 id 来自 `BaseContext`，不来自请求体

## 步骤

### 1. 看表和 DTO

`shopping_cart` 的列：`name`、`image`、`user_id`、`dish_id`、`setmeal_id`、`dish_flavor`、`number`、`amount`、`create_time`。

`ShoppingCartDTO` 应有 `dishId`、`setmealId`、`dishFlavor`。`amount` 在表里是单价，不是数量乘过的总价。

### 2. Mapper

新建 `ShoppingCartMapper` 和 XML。

- `list(ShoppingCart condition)`：按非空字段动态 where。至少支持 `userId`、`dishId`、`setmealId`、`dishFlavor`。
- `insert`
- `updateNumberById`：按 id 更新 `number`
- `deleteById`
- `deleteByUserId`

`dishFlavor` 要参与查询。口味不同不能被当成同一行。XML 里这个条件写成：字段非空才 `and dish_flavor = #{dishFlavor}`。查套餐时 DTO 不带口味，条件不会加上。

### 3. 添加

`POST /user/shoppingCart/add`，`@RequestBody ShoppingCartDTO`。

Service：

1. `userId = BaseContext.getCurrentId()`。
2. 用 userId 加上 dishId 或 setmealId，再加上 dishFlavor，去 `list`。
3. 查到一条：`number + 1`，按 id 更新。
4. 查不到：新对象。`number = 1`，`createTime` 为现在。
   - 有 `dishId`：从 `dish` 表抄 `name`、`image`、`price` 到 `amount`，保存 `dishFlavor`。
   - 有 `setmealId`：从 `setmeal` 表抄 `name`、`image`、`price`。`dishId` 和 `dishFlavor` 为空。
5. `insert`。

`amount` 存单价。不要在这里乘数量。

### 4. 列表、减少、清空

| 方法 | 路径 |
| --- | --- |
| GET | `/user/shoppingCart/list` |
| POST | `/user/shoppingCart/sub` |
| DELETE | `/user/shoppingCart/clean` |

列表：只按当前 `userId` 查，按 `create_time` 倒序。

减少：用和添加相同的条件找到那一行。找不到抛「购物车中没有该商品」。`number > 1` 则减 1；等于 1 则 `deleteById`。

清空：`delete from shopping_cart where user_id = ?`。

### 5. 验收

请求都带用户 1 的 `authentication` 头。

1. 添加「宫保鸡丁」，`dishFlavor` 为 `微辣`，调用两次。表里 1 行，`number = 2`，`amount` 仍是单价。
2. 再添加一次，`dishFlavor` 为 `中辣`。变成 2 行。
3. 添加在售套餐两次。套餐只有 1 行，`number = 2`，`dish_id` 为空。
4. 对「微辣」减少两次。第一次 `number = 1`，第二次该行消失。
5. 用 `dev-user-002` 再登录。清空用户 1。用户 2 的行如果有，不能被删掉。
6. 给用户 1 重新加入「微辣」一份和套餐一份，留给第 12 天。

## 收工

用一句话写下「同一件商品」的判断条件：用户 + 菜品 + 口味，或用户 + 套餐。
