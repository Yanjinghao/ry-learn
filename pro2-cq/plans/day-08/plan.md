# 第 8 天：营业状态，并点通管理端前半段

**目标：** 营业状态只存在 Redis 的键 `SHOP_STATUS` 里。员工、分类、菜品、套餐再按真实页面走一遍。  
**预计：** 3 小时  
**今天不写：** 用户端接口。用户端读这个键是第 9 天的事。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/admin/ShopController.java` 和对应 Service
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts ，在 `src/api` 搜索 `shop`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 设置状态后，`redis-cli` 能看到 `SHOP_STATUS`
- [ ] 重启后端，页面开关仍是刚才的值
- [ ] 巡检表 8 步都走过，没有未处理的 500
- [ ] 库里留下至少一道起售菜和一个起售套餐

## 步骤

### 1. 确认 Redis

```powershell
docker start redis
docker exec -it redis redis-cli
```

进入后执行 `PING`，应是 `PONG`。`GET SHOP_STATUS` 今天一开始是空的。

### 2. 写两个接口

在 `src/api` 里搜到店铺状态的 url 后，按代理规则写成后端路径。课程标准是：

| 动作 | 后端 |
| --- | --- |
| 设置 | `PUT /admin/shop/{status}` |
| 查询 | `GET /admin/shop/status` |

`status` 1 营业，0 打烊。查询的 `data` 是整数，不是对象。

新建 `ShopController`，`@RequestMapping("/admin/shop")`。Service 里用已经配置好的 `RedisTemplate`：

- 设置：`opsForValue().set("SHOP_STATUS", status)`。键名不要改。
- 查询：键不存在时返回 `0`。
- 取出来的值可能是 `Integer`，也可能是别的数字类型。用 `Integer.valueOf(value.toString())` 再返回，不要用 `==` 比较两个对象。

不要写 MySQL。没有对应的表。

### 3. 用页面开关核对

管理端切到打烊，再切回营业。每次切换后：

```text
GET SHOP_STATUS
```

值要跟页面一致。重启 `SkyApplication`，再打开页面，开关不能回到默认之外的随机值；键还在 Redis 里。

### 4. 巡检

每一步都看网络面板 `code` 为 1。失败就停在这一步修，不要继续加新接口。

1. 退出，再用 `admin / 123456` 登录。
2. 新增员工，禁用，用该员工登录被拒绝，再启用。
3. 新增一个菜品分类。添加一道带口味的菜，上传图片。把图片 URL 贴到浏览器能打开。
4. 修改这道菜的口味数量。库里旧口味没有残留。菜保持起售。
5. 新增套餐，把这道菜选进去，套餐起售。再停售这道菜，应被拒绝。
6. 先停售套餐，再停售菜，应成功。然后把菜和套餐都重新起售。
7. 删除一个空分类，成功。删除一个下面还有菜的分类，被拒绝。
8. 营业开关打烊再营业，`GET SHOP_STATUS` 跟着变。最后停在营业（值为 1）。

巡检里的 500，先看新的 Mapper `insert` / `update` 有没有 `@AutoFill`。菜品、套餐、分类、员工的写方法都要有。

### 5. 留下给用户端的数据

笔记里写清：哪个分类 id、哪道菜的 id、哪个套餐的 id、店铺当前是 1 还是 0。第 9 天只面向这批数据。

## 收工

说明营业状态为什么放 Redis 而不是 `employee` 或一张新表：它只有一个值，改完要立刻被用户端读到，重启后端也不能丢。
