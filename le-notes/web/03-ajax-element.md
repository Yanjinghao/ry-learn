# 03 Ajax、前端工程化、Element、路由（Day03）

## 1. Ajax 思想

不刷新整页，异步请求服务器更新局部数据。  
现代实践：`Axios` / `fetch`。

```js
axios.get('/api/user').then(res => {
  // res.data 常为 { code, msg, data }
})
```

注意统一处理：token 头、401 跳登录、业务 code ≠ 0 提示。

---

## 2. 前端工程化

- Node + npm/pnpm
- Vite / Vue CLI 创建项目
- 开发服务器、代理 `/api` → 后端 `8080`（解决跨域）
- `npm run build` 产出静态资源

---

## 3. Element Plus（或 Element UI）

后台常见组件：

- Table 表格
- Pagination 分页
- Dialog 对话框
- Form 表单校验

模式：打开 Dialog → 填表 → 调 API → 成功关闭并刷新列表。

---

## 4. Vue Router

- 路由表：path → 组件
- 导航守卫：未登录跳登录页
- 动态路由：按权限 `addRoute`（你项目已做）

---

## 自测

- [ ] 会配 Vite 代理
- [ ] 会写带分页的表格请求
- [ ] 知道打包后是静态文件，由 Nginx 或后端托管
