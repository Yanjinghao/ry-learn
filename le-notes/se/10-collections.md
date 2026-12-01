# 10 集合框架

## 学习目标

- 会选 List / Set / Map
- 会遍历、知道 Hash 去重与 Tree 排序的前提
- 会用 Stream 做简单过滤映射

---

## 1. 总览

```text
Collection
├── List  有序、可重复      → ArrayList, LinkedList
└── Set   不可重复          → HashSet, LinkedHashSet, TreeSet

Map 键值对（不是 Collection 子接口）
└── HashMap, LinkedHashMap, TreeMap
```

---

## 2. Collection 常用

`add` / `remove` / `contains` / `size` / `isEmpty` / `clear`

遍历：

1. 迭代器 `Iterator`（可安全 remove）
2. 增强 for
3. `forEach` + Lambda

**并发修改异常：** 用增强 for 遍历时直接 `list.remove` 容易炸；用迭代器的 `remove` 或收集待删再删。

---

## 3. List

| 实现 | 特点 |
|------|------|
| ArrayList | 数组，随机访问快，中间插入删较慢 |
| LinkedList | 链表，头尾操作方便；可当队列/栈用 |

`List` 有下标：`get` / `set` / `indexOf`。

---

## 4. Set

- `HashSet`：无序（哈希），去重靠 `hashCode` + `equals`
- `LinkedHashSet`：保留插入顺序
- `TreeSet`：排序，元素需可比较（`Comparable`/`Comparator`）

自定义对象放 HashSet：**必须正确重写 hashCode/equals**。

---

## 5. Map

```java
map.put("k", "v");
map.get("k");
map.containsKey("k");
map.remove("k");
```

遍历：

- `keySet()`
- `entrySet()`（一次取键值，推荐）
- `forEach((k,v) -> ...)`

| 实现 | 特点 |
|------|------|
| HashMap | 常用，无序 |
| LinkedHashMap | 保序 |
| TreeMap | 按键排序 |

---

## 6. Collections 工具

`sort` / `shuffle` / `reverse` / `max` / `min` / `frequency` 等。

可变参数：`method(String... args)` 当数组用。

---

## 7. Stream（JDK8）

```java
list.stream()
    .filter(s -> s.length() > 2)
    .map(String::toUpperCase)
    .collect(Collectors.toList());
```

- 中间操作：`filter` / `map` / `sorted` / `distinct`（惰性）
- 终结操作：`collect` / `forEach` / `count` / `findFirst`

适合可读的数据管道；简单场景别过度 Stream 化。

---

## 选型速记

| 需求 | 选型 |
|------|------|
| 常按下标访问 | ArrayList |
| 只要不重复 | HashSet |
| 键值缓存/字典 | HashMap |
| 要排序 | TreeSet / TreeMap |

---

## 自测

- [ ] 能画 Collection/Map 继承关系简图
- [ ] 知道 HashSet 去重依赖什么
- [ ] 会用 entrySet 遍历 Map
- [ ] 能写一段 filter + collect
