# 09 登录认证与 JWT（Day12）

## 学习目标

- 区分 Session 与 JWT 思路
- 会签发/校验 JWT，并用拦截器拦未登录
- 分清 401 与 403

---

## 1. 会话思路对比

| | Session + Cookie | JWT |
|--|------------------|-----|
| 服务端 | 存会话 | 可不存（无状态） |
| 客户端 | Cookie 自动带 | 常放 Authorization 头 |
| 扩展 | 多机要共享 Session | 天然易水平扩展 |

前后端分离 + 多端，JWT 很常见。

---

## 2. JWT 结构

`header.payload.signature`  

payload 可放 `userId`、过期时间等；**不要放密码**。  
签名防篡改；仍建议 HTTPS。

流程：

1. 登录校验用户名密码（密码 BCrypt 比对）
2. 签发 token 返回前端
3. 前端存 localStorage/内存，之后请求头：`Authorization: Bearer <token>`
4. 拦截器解析 token，取出 userId 放进 request

---

## 3. 拦截器 / 过滤器

- 白名单：登录、注册、Swagger
- 无 token / 无效 → **401**
- 已登录但权限不足 → **403**（权限字校验）

菜单隐藏 ≠ 接口安全：后端必须再鉴权。

---

## 4. 统一异常

业务异常、鉴权失败，都走全局处理，返回统一 JSON，避免堆栈直接甩给前端。

---

## 自测

- [ ] 能口述登录到带 token 访问的完整链路
- [ ] 能解释 401 vs 403
- [ ] 知道密码为何 BCrypt
