# 第 5 天：上传图片，新增带口味的菜品

**目标：** 管理端新增一道带两种口味的菜。`dish` 一行，`dish_flavor` 两行，图片 URL 在浏览器里能打开。  
**预计：** 3 小时  
**今天不写：** 分页、修改、删除、起售停售。上传存本机，不上传阿里云。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `controller/admin/CommonController.java`
  - `controller/admin/DishController.java` 的新增方法
  - `service/impl/DishServiceImpl.java` 的 `saveWithFlavor`
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts 的 `src/api/dish.ts`、`src/api/common.ts`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] `POST /admin/common/upload` 的 `data` 是一个字符串 URL，不是对象
- [ ] 新增菜品和口味在同一个事务里
- [ ] 口味行的 `dish_id` 是刚插入的菜品 id
- [ ] 页面上能保存成功，库里行数正确

## 步骤

### 1. 看前端的上传和新增请求

打开新增菜品页，选一张图片。F12 里上传请求应是 `POST /api/common/upload`，表单字段名 **`file`**。  
代理之后后端路径是 `POST /admin/common/upload`。

保存菜品的路径是 `POST /admin/dish`。先看 `admin\src\api\dish.ts` 里新增函数的 url。

### 2. 本地上传

新建 `com.sky.controller.admin.CommonController`，`@RequestMapping("/admin/common")`。

`@PostMapping("/upload")`，参数 `@RequestParam("file") MultipartFile file`：

1. 原始文件名取后缀。只允许 `jpg`、`jpeg`、`png`、`webp`。
2. 新文件名 `UUID.randomUUID() + 后缀`。
3. 保存到 `D:\workspace\ry\pro2-cq\uploads`。目录不存在就创建。
4. 返回 `Result.success("http://127.0.0.1:8081/uploads/" + 新文件名)`。`data` 必须是字符串。

在 `WebMvcConfiguration.addResourceHandlers` 增加：

```java
registry.addResourceHandler("/uploads/**")
        .addResourceLocations("file:D:/workspace/ry/pro2-cq/uploads/");
```

路径用正斜杠。拦截器只拦 `/admin/**`，`/uploads/**` 不会被拦，`<img>` 不带 token 也能打开。

课程视频里这一步是 `AliOssUtil.upload`。你的 Controller 可以先写本地保存。对照类 `AliOssUtil` 的方法签名是「字节数组 + 原始文件名，返回 URL」。笔记里写一句：以后只换这个工具类的内部，Controller 仍返回字符串 URL。

用 Postman 或页面上传一张图，把返回的 URL 贴进浏览器，能看到图片再做下一步。

### 3. 菜品和口味的 Mapper

打开已有实体 `Dish`、`DishFlavor`、`DishDTO`。`DishDTO` 里应有 `List<DishFlavor> flavors`。没有就给 `DishDTO` 加上这个字段。

新建 `DishMapper`：

- `insert(Dish dish)`，`@AutoFill(INSERT)`，XML 里 `useGeneratedKeys="true" keyProperty="id"`
- 今天只需要 insert

新建 `DishFlavorMapper`：

- `void insertBatch(@Param("flavors") List<DishFlavor> flavors);`
- XML 用 `<foreach>` 插入 `dish_id, name, value`

`dish_flavor` 没有公共字段，不要加 `@AutoFill`。

### 4. 新增菜品

新建 `DishService` 方法 `void saveWithFlavor(DishDTO dishDTO)`，实现类上这个方法加 `@Transactional`。

顺序：

1. `Dish dish = new Dish(); BeanUtils.copyProperties(dishDTO, dish);`
2. `dishMapper.insert(dish);` 插入后 `dish.getId()` 必须有值。
3. 取出 `flavors`。为空就结束。
4. 每条 `flavor.setDishId(dish.getId())`。
5. `dishFlavorMapper.insertBatch(flavors)`。

`DishController`：`@RequestMapping("/admin/dish")`，`@PostMapping` 接收 `@RequestBody DishDTO`，返回 `Result.success()`。

口味的 `value` 原样入库。前端传来的是字符串，内容像 `[{"value":"微辣"},{"value":"中辣"}]`。不要拆开再存。

价格用 `BigDecimal`。管理端按元提交，不要乘 100。

### 5. 验收

1. 上传图片，浏览器能打开返回的 URL。
2. 新增「宫保鸡丁」，分类选第 4 天的「热菜」，两种口味。`dish` 加 1 行，`dish_flavor` 加 2 行，`dish_id` 都指向这道菜。
3. 在 `insertBatch` 第一行临时抛一个 `RuntimeException`，再保存一道新菜。`dish` 不能多出这道失败的菜。然后删掉这行抛异常的代码，再成功保存一次。

## 收工

说明菜品和口味为什么必须在同一个事务里，以及上传接口的 `data` 为什么是字符串。
