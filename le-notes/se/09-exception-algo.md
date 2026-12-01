# 09 异常与算法入门、正则

## 学习目标

- 会分类处理异常，会自定义业务异常
- 理解基础排序/查找思想
- 会写简单正则匹配

---

## 1. 异常体系

```text
Throwable
├── Error          （严重错误，一般不捕获）
└── Exception
    ├── RuntimeException 及子类（非受检，可不声明）
    └── 其他 Exception（受检，必须处理或声明 throws）
```

常见运行时：`NullPointerException`、`IndexOutOfBoundsException`、`IllegalArgumentException`、`ClassCastException`

### 处理方式

```java
try {
    // 可能出错
} catch (SpecificException e) {
    // 处理
} finally {
    // 释放资源（或用 try-with-resources）
}
```

```java
public void read() throws IOException { }
```

### 自定义异常

```java
public class BusinessException extends RuntimeException {
    public BusinessException(String msg) { super(msg); }
}
```

业务里「用户名已存在」「库存不足」抛自定义异常，再统一处理成前端消息——你项目里的 `BusinessException` 就是这思路。

**原则：** 捕获后要么真正处理，要么包装再抛；不要空 `catch`。

---

## 2. 算法入门（思想）

| 算法 | 思想 | 复杂度粗感 |
|------|------|------------|
| 冒泡 | 相邻比较交换，大的沉底 | O(n²) |
| 选择 | 每轮选最小放到前面 | O(n²) |
| 二分查找 | 有序数组中间切开 | O(log n) |

二分前提：**有序**。练习时先写对，再谈优化。

---

## 3. 正则表达式

- 用于校验、提取、替换字符串
- Java：`Pattern` / `Matcher`，或 `String.matches` / `replaceAll`

```java
boolean ok = phone.matches("\\d{11}");
```

常见元字符：`.` `*` `+` `?` `\d` `\w` `[]` `()`  

先会「校验手机号/邮箱」级别即可，复杂表达式查表。

---

## 自测

- [ ] 能说出受检与非受检区别
- [ ] 能写自定义 RuntimeException
- [ ] 能口述二分查找步骤
