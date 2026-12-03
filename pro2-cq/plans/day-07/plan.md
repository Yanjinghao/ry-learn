# 第 7 天：套餐

**目标：** 管理端可以新增、分页、修改、删除、起售停售套餐。关系写在 `setmeal_dish`。  
**预计：** 3 小时  
**今天不写：** 营业状态。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `SetmealController.java`、`SetmealServiceImpl.java`、`SetmealMapper.xml`、`SetmealDishMapper.java`
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts 的 `src/api/setMeal.ts`（文件名以仓库里实际文件为准，在 `src/api` 下搜索 `setmeal`）
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 新增后 `setmeal` 一行，`setmeal_dish` 行数等于所选菜品数
- [ ] 回显能看到每道菜的份数
- [ ] 起售中的套餐不能删除
- [ ] 套餐内有停售菜时，套餐不能起售
- [ ] 修改后旧的菜品关系不残留

## 步骤

### 1. 对前端请求

在 `admin\src\api` 搜索 `setmeal`。把 url 记下来。代理后应是：

| 动作 | 后端 |
| --- | --- |
| 新增 | `POST /admin/setmeal` |
| 分页 | `GET /admin/setmeal/page` |
| 回显 | `GET /admin/setmeal/{id}` |
| 修改 | `PUT /admin/setmeal` |
| 删除 | `DELETE /admin/setmeal?ids=` |
| 起售停售 | `POST /admin/setmeal/status/{status}?id=` |

打开 `SetmealDTO`，确认有 `List<SetmealDish> setmealDishes`。没有就加上。  
`SetmealDish` 的字段要能接住前端的 `dishId`、`name`、`price`、`copies`。名称和价格冗余进关系表，展示套餐明细时不再查 `dish`。

### 2. Mapper

`SetmealMapper`：

- `insert`，`@AutoFill(INSERT)`，回填 id
- `update`，`@AutoFill(UPDATE)`
- `pageQuery`，连接分类，带 `categoryName`，条件与菜品分页相同
- `getById`
- `deleteByIds`

`SetmealDishMapper`：

- `insertBatch`
- `getBySetmealId`
- `deleteBySetmealId` 和 `deleteBySetmealIds`

第 6 天如果已经写过「按菜品 id 数起售套餐」的 SQL，留在 `SetmealMapper`，不要重复造一个。

### 3. 新增、修改、删除

都加 `@Transactional`。

新增 `saveWithDish`：

1. 拷贝到 `Setmeal`，`insert`。
2. 给每个 `SetmealDish` 设 `setmealId`。
3. `insertBatch`。请求体里的 `name`、`price`、`copies` 原样写入，不要只存 `dishId`。

修改：

1. `update` 套餐。
2. 按 `setmealId` 删除旧关系。
3. 插入新关系。

删除：

1. 这些 id 里有 `status == 1` 的，抛「起售中的套餐不能删除」，整批不动。
2. 先删 `setmeal_dish`，再删 `setmeal`。

### 4. 起售规则

`startOrStop` 在把状态改成 1 之前：

查出该套餐的全部 `dishId`。任意一道菜 `dish.status == 0`，抛「套餐内包含未启售菜品，不能启售」。

停售套餐没有这条检查。通过后更新套餐 `status`。

### 5. 验收

1. 准备两道起售菜。新增「单人套餐」，份数 1 和 2。`setmeal_dish` 两行，`copies` 与页面一致，`name` 不是空的。
2. 把其中一道菜停售，再起售套餐，被拒绝。菜重新起售后，套餐可以起售。
3. 起售中删除套餐，被拒绝。停售后删除，两张表都没有它。
4. 再新增一次并修改：去掉一道菜。关系表只剩 1 行。

第 6 天手工插入的残缺套餐如果还在列表里，在 Navicat 删掉它和它的关系行，避免页面出现空名称。

## 收工

说明 `setmeal_dish` 里为什么要冗余菜名和价格。
