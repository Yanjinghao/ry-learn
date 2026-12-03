# 第 3 天：员工新增、分页、启用禁用、编辑

**目标：** 在管理端员工页完成新增、按姓名分页、启用禁用、编辑。  
**预计：** 3 小时  
**今天不写：** 公共字段切面。四个时间字段今天在 Service 里手动设。第 4 天再删掉这些手动代码。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `EmployeeController`、`EmployeeServiceImpl`、`EmployeeMapper.java` 与 `resources/mapper/EmployeeMapper.xml`
- 管理端接口已经写在 `admin\src\api\employee.ts`，后端路径要和它经过代理之后的地址一致
- 讲义：https://github.com/shuhongfan/sky-take-out

管理端页面调用的是 `/employee/...`，代理后后端路径是 `/admin/employee/...`。

## 做完应满足

- [ ] 新员工可以用密码 `123456` 登录
- [ ] 用户名重复时 `code` 为 0，不是 500
- [ ] 分页返回 `data.total` 和 `data.records`
- [ ] 不能禁用当前登录员工
- [ ] 编辑后密码列与编辑前相同，接口响应里没有密码

## 步骤

### 1. 先看前端发什么

登录管理端，打开员工管理。F12 看这五个请求的参数名，应是：

| 页面动作 | 后端路径 | 参数 |
| --- | --- | --- |
| 新增 | `POST /admin/employee` | JSON：`username`、`name`、`phone`、`sex`、`idNumber` |
| 分页 | `GET /admin/employee/page` | `name`、`page`、`pageSize` |
| 启用禁用 | `POST /admin/employee/status/{status}` | query：`id` |
| 回显 | `GET /admin/employee/{id}` | |
| 保存编辑 | `PUT /admin/employee` | JSON 里带 `id` |

`sky-pojo` 里已有 `EmployeeDTO`、`EmployeePageQueryDTO`。直接用，不要新建一套字段名不同的类。

### 2. 扩展 Mapper

`EmployeeMapper` 增加：

- `void insert(Employee employee);`
- `Page<Employee> pageQuery(EmployeePageQueryDTO dto);` 返回类型用 PageHelper 的 `com.github.pagehelper.Page`
- `void update(Employee employee);`
- `@Select("select * from employee where id = #{id}") Employee getById(Long id);`

`EmployeeMapper.xml` 放在 `sky-server\src\main\resources\mapper\EmployeeMapper.xml`。`namespace` 写接口全名。

`insert` 列出列：`name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user`。`idNumber` 对应列 `id_number`。

`pageQuery`：`name` 不为空时 `and name like concat('%', #{name}, '%')`。

`update` 用 `<set>`，只在字段非空时更新。**不要**在这段 SQL 里更新 `password`，避免编辑时把密码写成 null。

### 3. Service 方法

在 `EmployeeService` / `EmployeeServiceImpl` 增加：

`save(EmployeeDTO dto)`

1. `getByUsername`，已存在则抛「用户名已存在」。
2. `BeanUtils.copyProperties(dto, employee)`。
3. `password` 设为 `DigestUtils.md5DigestAsHex("123456".getBytes())`。
4. `status` 设为 1。
5. `createTime`、`updateTime` 设为 `LocalDateTime.now()`。
6. `createUser`、`updateUser` 设为 `BaseContext.getCurrentId()`。
7. `insert`。

`page(EmployeePageQueryDTO dto)`

1. `PageHelper.startPage(dto.getPage(), dto.getPageSize());` 紧挨着下一行查询。
2. `Page<Employee> page = employeeMapper.pageQuery(dto);`
3. `return new PageResult(page.getTotal(), page.getResult());`

`startOrStop(Integer status, Long id)`

1. `id` 等于 `BaseContext.getCurrentId()` 时抛「不能禁用当前登录账号」。
2. 只更新 `id`、`status`、`updateTime`、`updateUser`。

`getById(Long id)`：查出后 `setPassword(null)` 再返回。

`update(EmployeeDTO dto)`：

1. 拷贝到一个新的 `Employee`，`setPassword(null)`，防止空密码写入。
2. 设置 `updateTime`、`updateUser`。
3. 调用 `update`。不要先查出来再把旧密码放回去，XML 里本来就不更新密码。

### 4. Controller 方法

都写在已有的 `EmployeeController` 上：

- `POST ""` → `save`，返回 `Result.success()`
- `GET "/page"` → `page`，返回 `Result.success(pageResult)`
- `POST "/status/{status}"`，`@PathVariable status`，`@RequestParam id`
- `GET "/{id}"`
- `PUT ""` → `update`

`/page` 必须写在 `/{id}` 前面，否则字符串 `page` 会被当成 id。Spring 对类型不匹配的路径通常不会这么抢，但两个方法都写明确，不要依赖顺序碰运气。这里路径一个是字面量 `/page`，一个是 `/{id}`，可以共存。

### 5. 验收

1. 新增员工，用户名自定。用该用户名和密码 `123456` 能登录。
2. 再用同一用户名新增，页面提示已存在，后端日志不是一长串 SQL 异常。
3. 按姓名模糊查询，`total` 与行数一致。
4. 禁用新员工后再用该账号登录，被拒绝。启用后又能登录。
5. 当前登录的 `admin` 禁用自己，被拒绝。
6. 编辑新员工姓名。数据库 `password` 与编辑前相同。回显接口的 JSON 里没有 `password` 字段，或值为 null。

## 收工

写出新增时哪四列是手写的。明天这些赋值要删掉，改由切面填充。
