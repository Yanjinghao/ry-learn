# 06 常用 API 基础（String、ArrayList）

## 学习目标

- 掌握 String 不可变与常用方法
- 会用 ArrayList 做增删改查

---

## 1. 包

```java
package com.ry.demo;
import java.util.Scanner;
```

- 包避免类名冲突；`import` 引入其他包的类
- `java.lang`（如 `String`、`System`）自动导入

---

## 2. String

### 特点

- **不可变**：看似修改，实际常产生新对象
- 字面量进字符串常量池，可能共享

```java
String a = "hi";
String b = "hi";
String c = new String("hi");
// a == b 常为 true；a == c 为 false；内容比较用 equals
a.equals(c);          // true
"hi".equals(a);       // 推荐常量在前，防 NPE
```

### 常用方法（要会查文档）

- 长度：`length()`
- 拼接：`+` / `concat`
- 截取：`substring`
- 转换：`toCharArray`、`split`
- 判断：`contains`、`startsWith`、`isEmpty`
- 替换：`replace`
- 大小写：`toLowerCase` / `toUpperCase`

频繁拼接用 `StringBuilder`（见 08），不要在循环里疯狂 `+`。

---

## 3. ArrayList

动态数组，长度可变。

```java
ArrayList<String> list = new ArrayList<>();
list.add("a");
list.add(0, "b");
list.get(0);
list.set(0, "x");
list.remove("x");
list.size();
```

- 泛型 `<String>` 限制元素类型（编译期）
- 遍历：下标 for、增强 for、迭代器

底层：Object 数组扩容（了解「扩容有成本」即可）。

---

## 练习方向

- 字符串：统计字符、验证码、敏感词替换
- ArrayList：学生名单增删查、简单 ATM 存账户列表

## 自测

- [ ] 知道为什么字符串比较用 equals
- [ ] 能独立用 ArrayList 完成 CRUD
