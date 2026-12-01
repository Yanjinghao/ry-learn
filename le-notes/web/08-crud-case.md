# 08 业务案例：CRUD、上传、配置（Day10～11）

## 学习目标

- 串通「页面 → 接口 → Service → Mapper → DB」
- 会做列表分页、增删改
- 理解 multipart 上传与配置外置

---

## 1. 标准接口形状

| 功能 | 方法 | 路径示例 |
|------|------|----------|
| 分页列表 | GET | `/api/employees?page=1&pageSize=10` |
| 详情 | GET | `/api/employees/{id}` |
| 新增 | POST | `/api/employees` |
| 修改 | PUT | `/api/employees/{id}` |
| 删除 | DELETE | `/api/employees/{id}` |

Service 里编排业务；Controller 保持薄。

---

## 2. 列表联调流程

1. 前端带分页参数请求
2. 后端查 `records` + `total`
3. 表格渲染；翻页再请求

---

## 3. 文件上传

- `Content-Type: multipart/form-data`
- 后端：`MultipartFile`
- 存本地磁盘或 OSS；库里常存 **URL 路径**，不存二进制大字段

本地开发：保存到 `uploads/`，用静态资源映射访问。

---

## 4. 配置

`application.yml`：

```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:mysql://...
```

- 敏感信息可放 `application-local.yml`（不提交密钥）
- `@ConfigurationProperties` / `@Value` 注入自定义配置
- 多环境：`dev` / `prod` profile

---

## 自测

- [ ] 能独立完成一张表的前后端增删改查
- [ ] 能上传图片并回显 URL
- [ ] 知道密码、JWT 密钥不要写死进仓库
