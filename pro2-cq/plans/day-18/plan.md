# 第 18 天：导出 Excel 和工作台

**目标：** 管理端能下载运营数据报表。工作台显示今日订单、菜品、套餐和营业数据。  
**预计：** 3 小时  
**今天不写：** 缓存。不自己画 Excel 样式，填课程模板。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out
  - `controller/admin/ReportController.java` 的 export
  - `controller/admin/WorkSpaceController.java`
  - `service/impl/ReportServiceImpl.java` 的 export
  - `service/impl/WorkspaceServiceImpl.java`
  - `sky-server/src/main/resources/templates` 下的 xlsx
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts ，搜索 `export`、`workspace`、`businessData`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 下载的 xlsx 能用 Excel 打开
- [ ] 模板里的数字和第 17 天同一口径
- [ ] 明细是最近 30 天，含今天，日期连续
- [ ] 工作台今日营业额只含今天 `status = 5` 的订单
- [ ] 菜品、套餐的起售和停售数量与表中 `status` 一致

## 步骤

### 1. 放入模板

对照仓库的模板在 `sky-server/src/main/resources/templates`。把 xlsx 复制到你的 `backend` 同一路径。不要改单元格布局。

用 Excel 打开模板，记下概览区和每一天明细行对应的行号、列号。对照 `ReportServiceImpl` 里的 `row.getCell` 或 `getRow`，以模板实际格子为准。两边不一致时，改你的填充代码，不改模板。

### 2. 导出接口

`GET /admin/report/export`。响应是文件流，不是 `Result`。

```java
response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("运营数据报表.xlsx", "UTF-8"));
```

用 POI 从 classpath 读取模板：`this.getClass().getClassLoader().getResourceAsStream("templates/文件名.xlsx")`。不要写死盘符。

时间范围：今天往前第 29 天到今天，共 30 天。

概览：营业额、有效订单数、订单完成率、平均客单价、新增用户。  
平均客单价 = 营业额 / 有效订单数，有效订单为 0 时写 0。  
明细：每一天的日期、营业额、有效订单数。

这些数调用第 17 天的 Mapper。如果第 17 天只返回逗号字符串，今天把「按天返回 `List`」抽出来，统计接口和导出都调用它。不要再写一套 SQL。

写完后 `workbook.write(response.getOutputStream())`，关闭流。

`pom` 里没有 POI 时，从对照 `pom.xml` 只抄 poi-ooxml 依赖。

### 3. 工作台

先打开 `src/api` 里的工作台文件，再写后端。预期路径：

| 动作 | 后端 |
| --- | --- |
| 今日数据 | `GET /admin/workspace/businessData` |
| 订单总览 | `GET /admin/workspace/overviewOrders` |
| 菜品总览 | `GET /admin/workspace/overviewDishes` |
| 套餐总览 | `GET /admin/workspace/overviewSetmeals` |

今日数据不传时间时，`begin` 为今天 0 点，`end` 为明天 0 点。字段用 `BusinessDataVO`：`turnover`、`validOrderCount`、`orderCompletionRate`、`unitPrice`、`newUsers`。口径与第 17 天相同。

订单总览用 `OrderOverViewVO`。先打开类里的字段名，再打开管理端页面上卡片的文案。常见对应是：

- 待接单：status = 2
- 待派送：status = 3
- 已完成：status = 5
- 已取消：status = 6
- 全部：count 全部

页面上如果「待派送」显示成了已完成的数量，就是这两个字段填反了，改赋值，不改前端。

菜品总览：`sold` 是 `status = 1` 的数量，`discontinued` 是 `status = 0`。套餐相同。各写一条 `select count(*)`。

### 4. 验收

1. 在管理端点导出。文件能打开，明细 30 行，日期连续。
2. 选一天你知道营业额的日期，Excel 那一行与第 17 天接口一致。
3. 工作台今日营业额等于今天 status = 5 的金额和。把今天唯一的完成订单改成取消后再刷新，营业额变为 0，然后改回去。
4. 停售一道菜，停售数量加 1。再起售，数量回到原值。

## 收工

说明导出和工作台没有新的统计定义，它们用的是第 17 天的哪几个数。
