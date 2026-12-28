# 第 4 天：商户缓存和双写一致

**目标：** 按 id 查店铺时先走 Redis。更新店铺后，再次查询得到新数据。  
**预计：** 3 小时  
**今天不写：** 缓存穿透、击穿、空值缓存。

## 仓库

- 对照：`ref\hmdp` 的 `ShopServiceImpl.queryById`、`update`，以及 `ShopController`

## 做完应满足

- [ ] 第一次查店铺会打数据库，Redis 出现 `cache:shop:店铺id`
- [ ] 第二次查同一家店，日志里不再出现这条查询 SQL
- [ ] 修改店铺名称后，再查详情是新名称
- [ ] 更新策略是：先更新数据库，再删除缓存
- [ ] 店铺不存在时今天可以直接返回失败，空值缓存明天再做

## 步骤

### 1. 把按 id 查询改到 Service

现在 `ShopController.queryShopById` 直接 `shopService.getById(id)`。  
在 `IShopService` 增加 `queryById`，Controller 改成调用它。

`queryById` 今天只做：

1. 用 `cache:shop:` + id 查 Redis
2. 命中则把 JSON 转成 `Shop` 返回
3. 未命中则查数据库
4. 数据库有数据就写入 Redis，并设置过期时间，先用 `CACHE_SHOP_TTL` 分钟
5. 返回店铺

JSON 转换可用 Hutool 的 `JSONUtil`，或自己注入 `ObjectMapper`。前后两次查询要用同一种序列化方式。

### 2. 更新时删除缓存

`ShopController.updateShop` 现在直接 `updateById`。  
在 `IShopService` 增加 `update`，加上 `@Transactional`：

1. id 为空则失败
2. 更新数据库
3. 删除 `cache:shop:` + id
4. 返回成功

不要先删缓存再更新数据库。先把「先更新库，再删缓存」写成笔记里的一句话。

### 3. 对照日志验收

打开 `http://localhost:8090`，点一家店进详情。看后端日志：

- 第一次有 `select ... from tb_shop`
- 第二次没有这条 SQL
- Redis 执行 `GET cache:shop:1` 能看到 JSON

然后用接口改店铺，例如：

```powershell
curl -X PUT http://localhost:8082/shop -H "Content-Type: application/json" -d "{\"id\":1,\"name\":\"103茶餐厅-测试\"}"
```

再打开详情页，名称应已变化。验收完把名称改回原来的，避免影响后面几天。

### 4. 今天先不管的情况

- 查询一个不存在的 id
- 缓存刚好过期时来了很多请求
- 更新数据库成功但删除缓存失败

这三件事分别在第 5、6 天处理。今天只要正常店铺的读写是对的。

## 收工

明天处理缓存穿透和雪崩。继续改 `ShopServiceImpl.queryById`。
