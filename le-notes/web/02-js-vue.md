# 02 JavaScript 与 Vue 入门（Day02）

## 定位

前端你已熟悉，这里只记**和后端协作相关**的要点。

---

## 1. JS 速记

- 引入：内联 / 外链
- 类型与函数；对象、数组、字符串
- `JSON.parse` / `JSON.stringify`（前后端传 JSON 的桥梁）
- DOM：查节点、改内容、绑事件
- BOM：`location`、`localStorage` 等

---

## 2. Vue 核心（Options / 基础指令）

| 指令 | 作用 |
|------|------|
| `v-bind` / `:` | 绑定属性 |
| `v-model` | 双向绑定（表单） |
| `v-on` / `@` | 事件 |
| `v-if` / `v-show` | 条件 |
| `v-for` | 列表 |

生命周期：挂载后发请求拉数据是常见模式（`onMounted` / `mounted`）。

---

## 3. 和后端的交界

- 页面状态在前端；持久数据在数据库
- 前端通过 HTTP 拿 JSON，再 `v-for` 渲染

## 自测

- [ ] 会用 Axios/fetch 的结果驱动表格（结合 Day03）
- [ ] 清楚 localStorage 存 token 的常见做法
