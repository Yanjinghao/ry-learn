# 第 16 天：来单提醒和催单

**目标：** 用户支付成功后，管理端收到来单；用户催单后，管理端收到催单。  
**预计：** 3 小时  
**今天不写：** 统计报表。

## 仓库

- 对照：https://github.com/Danyhug/heima_sky_take_out 的 `websocket/WebSocketServer.java`、`config/WebSocketConfiguration.java`
- 管理端连接地址写在 `admin\.env.development` 的 `VUE_APP_SOCKET_URL`，第 1 天已改为 `ws://localhost:8081/ws/`
- 讲义：https://github.com/shuhongfan/sky-take-out

## 做完应满足

- [ ] 管理端登录后能连上 `/ws/{sid}`
- [ ] 支付成功推送 `type = 1`
- [ ] 催单推送 `type = 2`
- [ ] 没有管理端在线时，支付和催单仍然成功
- [ ] 推送失败不会把已支付订单退回待付款

## 步骤

### 1. 看前端连到哪里

登录 `http://localhost:8888`。F12 选 WS。应看到连接 `ws://localhost:8081/ws/` 后面跟一个 sid。  
如果连的是 `localhost:8080`，回到 `.env.development` 改 `VUE_APP_SOCKET_URL`，重启 `npm run serve`。改 env 不重启不会生效。

### 2. 写端点

把第 1 天删掉的配置补回来。新建 `com.sky.config.WebSocketConfiguration`：

```java
@Configuration
public class WebSocketConfiguration {
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
```

新建 `com.sky.websocket.WebSocketServer`：

- `@ServerEndpoint("/ws/{sid}")`
- `@Component`
- 静态 `Map<String, Session> sessionMap`
- `@OnOpen` 放入，`@OnClose` 和 `@OnError` 移除
- 提供静态方法 `sendToAllClient(String message)`：遍历 map 发送文本。某个 session 发送抛异常时，从 map 移除并记日志，不要把异常抛出去

`pom` 里如果还没有 `spring-boot-starter-websocket`，从对照仓库的 `sky-server/pom.xml` 把这一条依赖抄过来。只抄依赖，不抄业务类。

### 3. 支付成功后推送

在第 13 天的支付方法里，订单更新成功之后调用：

```java
Map<String, Object> map = new HashMap<>();
map.put("type", 1);
map.put("orderId", orders.getId());
map.put("content", "订单号：" + orders.getNumber());
WebSocketServer.sendToAllClient(new ObjectMapper().writeValueAsString(map));
```

调用放在事务方法的更新之后，并且 `sendToAllClient` 内部已经吞掉异常。不要让 JSON 或发送失败触发事务回滚。外层再包一层 try/catch 也可以。

### 4. 催单

回到第 14 天的 `reminder`。校验通过后，用同样的 JSON，`type` 改为 2，`content` 仍带订单号。删掉那天留下的占位注释。

消息格式不要改字段名。管理端是按 `type`、`orderId`、`content` 解析的。

### 5. 验收

1. 登录管理端，后端日志能看到 onOpen，sid 与 WS 地址一致。
2. Postman 支付一笔待付款订单。管理端出现来单提示，订单号正确。数据库状态已经是待接单。
3. 用该订单调用 `GET /user/order/reminder/{id}`。管理端出现催单提示，文案和来单不是同一种。
4. 关掉管理端页面，再支付另一笔。接口仍是 `code = 1`，订单状态是待接单。重新打开管理端，不会补投刚才那条。

## 收工

说明 Session 存在哪个 Map 里，以及为什么发送失败不能让支付事务回滚。
