# 01 HTML（Day01）

## 定位

浏览器里页面的骨架。后端同学够用即可：看得懂标签、能写简单表单。

---

## 核心概念

- 标签：`<h1>` 标题、`<p>` 段落、`<a>` 链接、`<img>` 图片、`<div>`/`<span>` 布局容器
- 表格：`<table><tr><td>`
- 表单：`<form>` + `<input>` / `<select>` / `<textarea>` + `name` 属性

```html
<form action="/login" method="post">
  <input name="username" />
  <input name="password" type="password" />
  <button type="submit">登录</button>
</form>
```

前后端分离后，很多表单不再传统 submit，而是 JS 收集字段调 API——但 **name/字段含义** 仍对应后端参数。

---

## 自测

- [ ] 能写一个含用户名密码的表单
- [ ] 认识常见布局标签
