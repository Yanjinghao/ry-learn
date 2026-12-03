# 第 6 天：菜品分页、回显、修改、删除、起售停售

**目标：** 菜品列表能筛选；修改会换掉旧口味；起售中的菜不能删；被起售套餐引用的菜不能停售。  
**预计：** 3 小时  
**今天不写：** 套餐页面。停售规则用手工插入的 `setmeal`、`setmeal_dish` 来测。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `DishController.java`、`DishServiceImpl.java`、`DishMapper.xml`、`DishFlavorMapper.java`
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts 的 `src/api/dish.ts`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 分页能按名称、分类、售卖状态筛选，行里有分类名称
- [ ] 编辑页能看到原口味；保存后旧口味不残留
- [ ] 起售中的菜删除被拒绝；停售后菜和口味一起删掉
- [ ] 批量删除时只要有一条不允许删，整批都不删
- [ ] 菜被起售套餐引用时不能停售

## 步骤

### 1. 对一下 dish.ts

打开 `admin\src\api\dish.ts`，把每个 url 抄到笔记里。代理后应是：

| 动作 | 后端 |
| --- | --- |
| 分页 | `GET /admin/dish/page` |
| 回显 | `GET /admin/dish/{id}` |
| 修改 | `PUT /admin/dish` |
| 删除 | `DELETE /admin/dish?ids=1,2,3` |
| 起售停售 | `POST /admin/dish/status/{status}?id=` |

`ids` 在 Controller 里用 `List<Long>` 或 `String` 再拆。先看前端是 query 还是 path，以 `dish.ts` 为准。

### 2. 分页和回显

`DishMapper.pageQuery` 连接 `category`，查出 `category_name`。`Dish` 实体上如果没有 `categoryName`，就加上这个非表字段，并在 XML 里起别名 `category_name`。驼峰映射会填上。

条件：`name` 模糊，`categoryId`、`status` 非空才过滤。

`GET /{id}` 调用 `getByIdWithFlavor`：

1. `dishMapper.getById`
2. `dishFlavorMapper.getByDishId`
3. 组装成 `DishDTO` 或 `DishVO` 返回，字段里要有 `flavors`

### 3. 修改

`updateWithFlavor`，方法上 `@Transactional`：

1. 拷贝到 `Dish`，`dishMapper.update`，方法加 `@AutoFill(UPDATE)`。
2. `dishFlavorMapper.deleteByDishId(dish.getId())`。
3. 请求里的口味重新 `setDishId` 后 `insertBatch`。口味为空则不插入。

不要按口味 id 做差分。前端提交的是整份口味列表。

### 4. 删除

`deleteBatch(List<Long> ids)`，`@Transactional`：

1. 按这些 id 查出菜。有任意 `status == 1`，抛「起售中的菜品不能删除」，不要执行删除。
2. `dishFlavorMapper.deleteByDishIds(ids)`。
3. `dishMapper.deleteByIds(ids)`。

两个 delete 都用 `<foreach>`。

### 5. 起售停售

`startOrStop(Integer status, Long id)`：

当 `status` 为 0（停售）时，先查这道菜是否出现在 `setmeal_dish` 中，且对应 `setmeal.status = 1`。是则抛「菜品被起售套餐关联，不能停售」。

SQL 可以写在 `SetmealMapper`：

```sql
select count(*) from setmeal_dish sd
join setmeal s on sd.setmeal_id = s.id
where sd.dish_id = #{dishId} and s.status = 1
```

通过后只更新这道菜的 `status`。`update` 走 `@AutoFill(UPDATE)`。起售（改为 1）不做套餐检查。

今天还没有套餐页面。验收前在 Navicat 插入一条 `setmeal`（`status = 1`，补上非空列）和一条 `setmeal_dish` 指向「宫保鸡丁」。

### 6. 验收

1. 按名称「宫保」能筛到，分类列是分类名不是 id。
2. 编辑时两种口味都在。删掉一种再保存，`dish_flavor` 只剩 1 行。
3. 起售时删除，被拒绝。停售后删除，两张表都没有这道菜。再按第 5 天加回「宫保鸡丁」并起售。
4. 套餐为起售且引用了这道菜时，停售菜品被拒绝。把套餐 `status` 改成 0 后可以停售。测完把菜和套餐都改回起售，或删掉测试套餐，第 7 天会做正式套餐。

## 收工

说明修改口味为什么全删再插，以及批量删除为什么要先检查再动数据。
