# 第 19 天：菜品缓存

**目标：** 用户端按分类查菜品时第二次不打 SQL。管理端改菜、删菜、起售停售后，用户端不再读到旧数据。  
**预计：** 3 小时  
**今天不写：** 新的业务接口。只给第 9 天的菜品查询加缓存。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 里搜索 `@Cacheable` 和 `@CacheEvict`。有的版本写在 `DishServiceImpl`，有的写在用户端菜品查询上
- 讲义：https://github.com/shuhongfan/sky-take-out 里 Spring Cache 那一节
- 管理端不用改：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts

## 做完应满足

- [ ] 同一分类连续查询两次，第二次日志里没有那条菜品 SELECT
- [ ] 管理端改名称或口味后，用户端立刻是新数据
- [ ] 停售后列表里没有这道菜
- [ ] 不同 `categoryId` 不会共用一个缓存
- [ ] 营业状态开关仍然能读到 0 或 1

## 步骤

### 1. 打开缓存

启动类加 `@EnableCaching`。

`pom` 需要 `spring-boot-starter-cache` 和已有的 redis starter。对照仓库的父 `pom.xml` 里如果声明了版本，只抄 cache 这一条。

新建配置类，`RedisCacheManager` 使用 JSON 序列化，并启用默认类型信息，否则读出来会变成 Map，口味列表转换失败。  
`LocalDateTime` 要能序列化。Spring Data Redis 的 `GenericJackson2JsonRedisSerializer` 可以满足。按这个类配置，不要用 JDK 序列化，否则 `redis-cli` 里是乱码，第 20 天无法查看。

`RedisTemplate` 已经被营业状态使用。Cache 用自己的 `CacheManager`，不要改第 8 天那个 `RedisTemplate` 的 value 序列化。改完后把营业开关切一次，确认 `GET SHOP_STATUS` 仍是 0 或 1。

### 2. 只缓存用户端菜品列表

在用户端按分类查询菜品的 Service 方法上：

```java
@Cacheable(cacheNames = "dishCache", key = "#categoryId")
```

`categoryId` 为空时不要缓存。方法开头若 categoryId 为 null，直接查库并返回，或者不在这个方法上加注解、另写一个带注解的方法只处理非空分类。

不要缓存管理端分页、购物车、订单、`SHOP_STATUS`。

### 3. 写操作清掉整个 dishCache

在这些方法上加 `@CacheEvict(cacheNames = "dishCache", allEntries = true)`：

- 新增菜品
- 修改菜品
- 删除菜品
- 起售、停售

清整个缓存，不要只删当前分类。修改时分类可能变了，旧分类和新分类都要失效。

套餐今天可以不缓存。时间有余再给 `GET /user/setmeal/list` 加 `setmealCache`，并在套餐的写操作上 `allEntries = true`。这不影响验收。

### 4. 验收

1. `redis-cli` 执行 `KEYS *dishCache*`，删掉已有 key。用户端按「宫保鸡丁」的分类查询，日志出现 SELECT。立刻再查，不再出现同样的 SELECT。
2. `KEYS *dishCache*` 能看到这个分类。
3. 管理端把菜名改成「宫保鸡丁-改」。用户端再查，名称已变，并且这次有 SELECT。再查一次又没有 SELECT。
4. 停售这道菜。用户端列表没有它。测完起售，列表恢复。
5. 营业开关切一次，`GET SHOP_STATUS` 仍正确。

## 收工

说明缓存是在哪一次请求写入的、在哪几个方法被清掉。如果只清当前分类，修改菜品所属分类时会留下哪一份旧数据。
