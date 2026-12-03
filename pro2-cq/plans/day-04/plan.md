# 第 4 天：公共字段自动填充，分类管理

**目标：** 员工新增和修改不再手写四个公共字段；分类页可以增删改查、启用禁用。  
**预计：** 3 小时  
**今天不写：** 菜品。删除分类的规则要用一条手工插入的菜来测。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `sky-server/src/main/java/com/sky/annotation/AutoFill.java`
  - `sky-server/src/main/java/com/sky/aspect/AutoFillAspect.java`
  - `sky-server/src/main/java/com/sky/controller/admin/CategoryController.java`
  - `sky-server/src/main/java/com/sky/service/impl/CategoryServiceImpl.java`
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts 的 `src/api/category.ts`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] `EmployeeServiceImpl` 的 `save`、`update`、`startOrStop` 里没有四个公共字段的 `set`
- [ ] 再新增一名员工，`create_user` 仍是当前登录人的 id
- [ ] 分类增删改查、启用禁用都能在页面上完成
- [ ] 分类下还有菜或套餐时，删除被拒绝
- [ ] `type = 1` 只出现在菜品下拉，`type = 2` 只出现在套餐下拉

## 步骤

### 1. 写注解和切面

新建 `com.sky.annotation.AutoFill`：

- `@Target(ElementType.METHOD)`
- `@Retention(RetentionPolicy.RUNTIME)`
- 属性 `OperationType value()`

`OperationType` 用 `sky-pojo` 或 `sky-common` 里已有的枚举。打开 `com.sky.enumeration.OperationType`，确认有 `INSERT` 和 `UPDATE`。没有就自己建这个枚举。

新建 `com.sky.aspect.AutoFillAspect`：

- `@Aspect` `@Component`
- 切点：`execution(* com.sky.mapper.*.*(..)) && @annotation(autoFill)`
- `@Before` 方法取出注解和参数 `args[0]`（约定实体是第一个参数）
- `INSERT`：反射调用 `setCreateTime`、`setUpdateTime`、`setCreateUser`、`setUpdateUser`
- `UPDATE`：只调用 `setUpdateTime`、`setUpdateUser`
- 时间用 `LocalDateTime.now()`，用户 id 用 `BaseContext.getCurrentId()`
- 某个 setter 不存在就跳过，不要把反射异常抛到页面

公共字段名必须和实体的 setter 一致：`setCreateTime` 对应列 `create_time`。

### 2. 接到员工 Mapper，并删掉手写赋值

在 `EmployeeMapper` 的 `insert`、`update` 上加 `@AutoFill(value = OperationType.INSERT)` 或 `UPDATE`。注解要加在 **Mapper 接口方法**上，切面才切得到。写在 XML 上无效。

回到 `EmployeeServiceImpl`，删掉 `save`、`update`、`startOrStop` 里对 `createTime`、`updateTime`、`createUser`、`updateUser` 的 `set`。密码和 `status` 仍由 Service 设置。

重启后新增一名员工。四列仍有值，才说明切面生效。`create_user` 应等于当前 `admin` 的 id。

### 3. 分类 Mapper

打开 `com.sky.entity.Category` 和 `com.sky.dto.CategoryDTO`、`CategoryPageQueryDTO`，字段已经对齐表：`type`、`name`、`sort`、`status`。

新建 `com.sky.mapper.CategoryMapper` 和 `CategoryMapper.xml`。

方法：

- `insert`，加 `@AutoFill(INSERT)`
- `update`，加 `@AutoFill(UPDATE)`
- `pageQuery(CategoryPageQueryDTO)`，`name` 模糊，`type` 非空才作为条件，按 `sort` 升序
- `deleteById(Long id)`
- `getById(Long id)`
- `list(Integer type)`，`type` 可空；空则查全部。按 `sort` 升序
- `countByCategoryId` 不放在这个 Mapper。菜品、套餐的计数放到各自 Mapper，今天可以先写在 `CategoryMapper` 里用注解 SQL：

```java
@Select("select count(*) from dish where category_id = #{categoryId}")
Integer countDishByCategoryId(Long categoryId);

@Select("select count(*) from setmeal where category_id = #{categoryId}")
Integer countSetmealByCategoryId(Long categoryId);
```

### 4. 分类 Service 和 Controller

新建 `CategoryServiceImpl`：

- `save`：`BeanUtils.copyProperties`，`status` 设 1，然后 `insert`。不要再写四个公共字段。
- `page`：`PageHelper.startPage` 后查询，返回 `PageResult`。
- `update`：拷贝 DTO，调用 `update`。
- `startOrStop`：只设 `id` 和 `status`。
- `list`：直接返回 Mapper 结果。
- `delete`：两个 count 有一个大于 0，抛「当前分类下关联了菜品或套餐，不能删除」。否则 `deleteById`。

新建 `com.sky.controller.admin.CategoryController`，`@RequestMapping("/admin/category")`：

| 方法 | 路径 |
| --- | --- |
| POST | `` |
| GET | `/page` |
| DELETE | ``，`@RequestParam Long id` |
| PUT | `` |
| POST | `/status/{status}`，`@RequestParam Long id` |
| GET | `/list`，`@RequestParam(required = false) Integer type` |

页面分类接口在 `admin\src\api\category.ts`。写完后用这个文件对一下方法名和参数，不要猜。

### 5. 验收

1. 新增菜品分类「热菜」、套餐分类「商务套餐」。
2. 打开新增菜品页，下拉里有「热菜」，没有「商务套餐」。
3. 在 Navicat 给「热菜」插一条能过非空约束的 `dish`。页面删除「热菜」应失败。删掉这行测试菜后，再删分类可以成功。测完把「热菜」加回来。
4. 再新增一名员工。Service 里已经没有公共字段赋值，数据库四列仍有值。

## 收工

说明切面是在 Mapper 方法执行前改了实体，以及它怎么区分新增和修改。
