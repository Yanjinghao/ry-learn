# 第 14 天：附近商户 GEO

**目标：** 店铺列表按距离排序时，返回由近到远的店铺，并带上距离。翻页结果不重复。  
**预计：** 3 小时  
**今天不写：** 真实定位。继续用前端写死的杭州坐标。

## 仓库

- 对照：`ref\hmdp` 的 `ShopServiceImpl.queryShopByType`、`ShopController.queryShopByType`

## 做完应满足

- [ ] Redis 里按店铺类型存了 GEO，例如 `shop:geo:1`
- [ ] 不传坐标时，仍按原来的数据库分页返回
- [ ] 传了 `x`、`y` 且 `sortBy=distance` 时，结果按距离从近到远
- [ ] 每条店铺带 `distance`
- [ ] 第二页不会重复第一页的店铺
- [ ] 本机 Redis 7 使用 `GEOSEARCH`，不要用已经过时的写法硬扛

## 步骤

### 1. 先改接口参数

起步代码的 `GET /shop/of/type` 只收 `typeId` 和 `current`。  
前端在按距离排序时还会传 `x`、`y`、`sortBy`。

Controller 补上这些参数。`sortBy` 不是 `distance`，或者坐标为空时，继续走数据库分页。

### 2. 把店铺导入 GEO

按类型分组，不要把所有店铺放进同一个 key：

```text
GEOADD shop:geo:类型id 经度 纬度 店铺id
```

`tb_shop.x` 是经度，`tb_shop.y` 是纬度，不要写反。

可以写一个启动时导入的测试类或临时接口。导入前先删掉旧 key，避免重复执行后数据混乱。导入完成后用下面命令抽查：

```powershell
docker exec redis redis-cli ZCARD shop:geo:1
```

### 3. 按距离查询并在内存分页

`GEOSEARCH` 能按坐标查出附近成员和距离，但它不直接等于 SQL 的 `LIMIT 5,5`。课程里的做法是：

1. 先查出从 0 到当前页末尾的结果，例如第 2 页就查前 10 条
2. 在 Java 里截取当前页
3. 再按 id 去数据库查店铺详情
4. 把距离填回 `Shop.distance`

`Shop` 实体已经有 `distance` 字段，它不在表里。

返回顺序必须保持 GEO 的距离顺序，不能按数据库 `IN` 查询的默认顺序。

### 4. 页面验收

1. 打开首页，点一个分类进入店铺列表
2. 默认排序仍能列出店铺
3. 点「距离」，列表顺序变化，并能看到距离
4. 下滑加载第二页，没有重复店铺

如果距离全是空的，检查 Controller 有没有把 `x`、`y` 传进 Service。

## 收工

明天做签到和 UV。签到接口是 `POST /user/sign` 和 `GET /user/sign/count`。起步代码还没有这两个接口。
