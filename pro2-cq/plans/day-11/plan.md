# 第 11 天：地址簿

**目标：** 当前用户可以新增、查询、修改、删除地址，并且最多只有一条默认地址。  
**预计：** 3 小时  
**今天不写：** 下单。结束时留下用户 1 的一条默认地址。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/user/AddressBookController.java`、`service/impl/AddressBookServiceImpl.java`、`mapper/AddressBookMapper.java`
- 小程序：在 `WeiXinApp` 里搜 `addressBook`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] `user_id` 来自登录态
- [ ] 设为默认后，该用户其他行的 `is_default` 都是 0
- [ ] 按 id 查询、修改、删除都带 `user_id` 条件
- [ ] 用户 2 拿用户 1 的地址 id 删不掉任何行

## 步骤

### 1. 看实体

打开 `AddressBook`。列包括 `consignee`、`sex`、`phone`、省市区的 `code` 和 `name`、`detail`、`label`、`isDefault`。编码和名称都存。下单时用名称拼地址，没有行政区划表。

### 2. Mapper

`AddressMapper` 或 `AddressBookMapper`，方法和 XML：

- `insert`
- `list(AddressBook)`：`userId` 必带
- `getById`
- `update`
- `deleteById`
- `updateIsDefaultByUserId`：`update address_book set is_default = 0 where user_id = #{userId}`

查询、修改、删除的 SQL 都加上 `and user_id = #{userId}`。Service 在调用前把当前用户 id 设进对象。

### 3. Service

新增：

1. `setUserId(BaseContext.getCurrentId())`。忽略请求体里的用户 id。
2. 若该用户当前地址数为 0，强制 `isDefault = 1`。
3. 若 `isDefault` 为 1，先把该用户全部地址设为 0，再插入。这两步放在同一个 `@Transactional` 方法里。

设为默认，`PUT /user/addressBook/default`，body 里有 `id`：

1. 该用户全部 `is_default = 0`。
2. `update ... set is_default = 1 where id = ? and user_id = ?`。
3. 更新行数为 0，抛「地址不存在」。

按 id 查询、修改、删除同样带 `userId`。行数为 0 就当不存在。

查询默认：`where user_id = ? and is_default = 1 limit 1`。没有时 Controller 返回 `Result.success()`，`data` 为 null，`code` 仍是 1。

### 4. Controller

`@RequestMapping("/user/addressBook")`：

| 动作 | 方法与路径 |
| --- | --- |
| 新增 | `POST /user/addressBook` |
| 列表 | `GET /user/addressBook/list` |
| 默认 | `GET /user/addressBook/default` |
| 按 id | `GET /user/addressBook/{id}` |
| 修改 | `PUT /user/addressBook` |
| 设默认 | `PUT /user/addressBook/default` |
| 删除 | `DELETE /user/addressBook?id=` |

以对照 Controller 的参数位置为准。小程序若把 id 放在 query 而不是 body，按对照类写，不要只按自己的习惯。

### 5. 验收

全部用用户 1 的 `authentication` 头。

1. 新增两条地址。第一条成为默认。
2. 把第二条设为默认。表里只有第二条 `is_default = 1`。
3. `GET /default` 返回第二条。
4. 换成用户 2 的头，用用户 1 的地址 id 去修改和删除。用户 1 的行不变。
5. 用户 1 删除非默认那条。默认地址留着，记下它的 `id`、收货人、电话。

## 收工

说明设默认的两条更新为什么要在同一个事务里。
