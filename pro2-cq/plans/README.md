# 苍穹外卖学习计划

工程目录：`D:\workspace\ry\pro2-cq`  
每天一份：`plans/day-01/plan.md` … `plans/day-20/plan.md`  
每天约 3 小时。业务代码自己写，页面点不通时再打开对照仓库里的同名类。

## 仓库

| 用途 | 地址 | 克隆到 |
| --- | --- | --- |
| 完整后端、SQL、小程序。只对照，不在里面改 | https://github.com/Danyhug/heima_sky_take_out | `ref\heima_sky_take_out` |
| 管理端 Vue 源码。用来点页面 | https://github.com/HeFeng-Lab/project-sky-admin-vue-ts | `admin` |
| 黑马按天讲义。是笔记，不是工程 | https://github.com/shuhongfan/sky-take-out | `ref\notes` |

GitHub 超时时，把上面的地址换成 `https://gitclone.com/github.com/作者/仓库.git` 再克隆。三个仓库第 1 天一起克隆，后面每天不再下载。

## 本机约定

- 后端端口 **8081**。`week1_shop` 继续用 8080，不用关。
- 管理端页面端口 **8888**，这是前端仓库 `vue.config.js` 里写死的。
- 管理端请求先打到 `/api/...`，代理去掉 `/api` 后转到 `http://localhost:8081/admin/...`。
- 员工令牌放在请求头 `token`。用户端令牌放在请求头 `authentication`。
- 成功码是 **1**。`week1_shop` 的成功码是 0，这里不要改。
- 员工密码是 MD5。种子账号 `admin / 123456`。
- MySQL：`root / admin`，端口 3306，库名 `sky_take_out`。
- Redis：Docker 容器 `redis`，端口 6379，无密码。
- 图片先存 `D:\workspace\ry\pro2-cq\uploads`。支付不申请商户号。
- 用户端接口用 **Postman** 测（不用 Apifox，也不强制开微信开发者工具）。导入文件在 `postman/`。
- 浏览器 H5 用户端：`project-sku-user-vue-ts`（端口 **8899**），仿小程序点餐流程，未完成的后端接口会提示 404。

## 目录

```text
pro2-cq/
  plans/
  backend/     从对照仓库复制出来的空壳，每天往这里写
  admin/       管理端源码（实际目录也可能是 project-sky-admin-vue-ts）
  project-sku-user-vue-ts/  H5 用户端（浏览器调试）
  postman/     Postman 环境与 Collection，可直接 Import
  ref/
    heima_sky_take_out/   完整实现
    notes/                讲义
  uploads/
```

## 日程

| 天 | 主题 | 做完能看到什么 |
| --- | --- | --- |
| [01](day-01/plan.md) | 克隆、建库、空壳、管理端 | 登录页请求打到 8081 |
| [02](day-02/plan.md) | 员工登录、JWT、拦截器 | `admin / 123456` 进入后台 |
| [03](day-03/plan.md) | 员工管理 | 新增、分页、启用禁用、编辑 |
| [04](day-04/plan.md) | 公共字段、分类 | 有菜品的分类删不掉 |
| [05](day-05/plan.md) | 上传、新增菜品 | 图片能打开，口味入库 |
| [06](day-06/plan.md) | 菜品其余接口 | 修改口味、删除、起售停售 |
| [07](day-07/plan.md) | 套餐 | 套餐和菜品关联 |
| [08](day-08/plan.md) | 营业状态 | 管理端四个模块再点一遍 |
| [09](day-09/plan.md) | 用户登录、浏览 | Postman 只看到起售商品 |
| [10](day-10/plan.md) | 购物车 | 相同口味合并数量 |
| [11](day-11/plan.md) | 地址簿 | 默认地址只有一条 |
| [12](day-12/plan.md) | 提交订单 | 购物车变成订单 |
| [13](day-13/plan.md) | 支付、超时关单 | 待付款变成待接单 |
| [14](day-14/plan.md) | 用户侧订单 | 历史、取消、再来一单 |
| [15](day-15/plan.md) | 管理端订单 | 从待接单点到已完成 |
| [16](day-16/plan.md) | WebSocket | 管理端弹出新订单 |
| [17](day-17/plan.md) | 四个统计 | 没订单的日期补 0 |
| [18](day-18/plan.md) | Excel、工作台 | 下载的报表能打开 |
| [19](day-19/plan.md) | 菜品缓存 | 改菜后用户端不再是旧数据 |
| [20](day-20/plan.md) | 全链路验收 | 能讲清一次下单 |

每天只打开当天的 `plan.md`。步骤按编号做。验收有一项失败，就不进入下一天。
