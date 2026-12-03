# 第 17 天：四个统计接口

**目标：** 营业额、用户、订单、销量 Top10 按日期返回。没有数据的日期用 0 补上，不能把这一天从列表里拿掉。  
**预计：** 3 小时  
**今天不写：** Excel。导出放在第 18 天，直接调用今天的查询。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `controller/admin/ReportController.java`、`service/impl/ReportServiceImpl.java`、`mapper/ReportMapper.java` 或订单、用户 Mapper 里的统计方法
- 管理端：https://github.com/HeFeng-Lab/project-sky-admin-vue-ts ，在 `src/api` 搜索 `report` 或 `turnover`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] `dateList`、金额列表、数量列表都是逗号分隔的字符串，不是 JSON 数组
- [ ] 日期从 `begin` 到 `end` 连续，缺数据的一天是 0
- [ ] 营业额和 Top10 只统计 `status = 5`
- [ ] 用库里已有的已完成订单能对上至少一天的营业额

## 步骤

### 1. 准备跨天数据

选一个包含今天的 3 天区间。保证其中一天有已完成订单，另一天没有任何订单。  
订单不够就复制一笔 `status = 5` 的订单和它的明细，改 `number`，把 `order_time` 改到另一天。

### 2. 四个接口

都是 GET，参数 `begin`、`end`，格式 `yyyy-MM-dd`。Controller 用 `@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate`。

| 路径 | data 字段 |
| --- | --- |
| `/admin/report/turnoverStatistics` | `dateList`、`turnoverList` |
| `/admin/report/userStatistics` | `dateList`、`totalUserList`、`newUserList` |
| `/admin/report/ordersStatistics` | `dateList`、`orderCountList`、`validOrderCountList`，外加三个合计 |
| `/admin/report/top10` | `nameList`、`numberList` |

字符串示例：`"2026-12-01,2026-12-02"` 和 `"76.00,0"`。用 `StringUtils.join` 或 `String.join`。空金额写 `0`，不要写空串。

订单统计的另外三个字段：

- `totalOrderCount`：区间内全部订单
- `validOrderCount`：区间内 `status = 5`
- `orderCompletionRate`：有效除以全部。全部为 0 时返回 0

VO 用 `TurnoverReportVO`、`UserReportVO`、`OrderReportVO`、`SalesTop10ReportVO`。这些类在 `sky-pojo` 里已经有，先打开看字段名，按字段名填。

### 3. 日期轴在 Java 里生成

```java
List<LocalDate> dates = new ArrayList<>();
for (LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)) {
    dates.add(d);
}
```

SQL 只按天聚合，返回 `date -> 数值`。Java 拿这个 Map 去填每一天，Map 里没有的日期写 0。  
不要直接把 `group by` 的结果当日期轴，否则没订单的日期会消失，前端折线图会错位。

当天的时间范围用 `[当天 00:00, 次日 00:00)`，不要用 `between` 去猜最后一秒。

口径：

- 营业额：`sum(amount)`，`status = 5`，`order_time` 落在当天
- 新增用户：`user.create_time` 落在当天
- 累计用户：`create_time` 早于次日 0 点
- 每天订单数：当天全部状态
- 每天有效订单：当天且 `status = 5`
- Top10：

```sql
select od.name, sum(od.number) number
from order_detail od
join orders o on od.order_id = o.id
where o.status = 5
  and o.order_time >= #{begin}
  and o.order_time < #{end}
group by od.name
order by number desc
limit 10
```

`end` 传结束日的次日 0 点。

### 4. 验收

1. 营业额接口的日期个数等于区间天数。没订单的那天是 `0`。有订单的那天等于这些已完成订单的 `amount` 之和。
2. 把一笔已完成改成已取消后再查，营业额不再包含它。测完改回 5。
3. `dev-user-002` 注册的那一天，新增用户至少为 1。更早的日期，累计用户不包含他还没注册的人数。
4. Top10 第一名的份数，等于已完成订单明细里该名称的 `number` 之和。
5. 打开管理端数据统计页，选择同一区间，折线的天数和接口一致。

## 收工

写下三个定义：营业额、有效订单、新增用户。第 18 天不再另定口径。
