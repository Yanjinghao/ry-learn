# 08 API 进阶与 JDK8

## 学习目标

- 正确实现 `equals` / `hashCode` 意识
- 会用新日期 API、`BigDecimal`、Lambda 基础

---

## 1. Object 核心方法

| 方法 | 用途 |
|------|------|
| `toString` | 打印友好信息 |
| `equals` | 逻辑相等（默认比地址） |
| `hashCode` | 哈希体系使用；equals 相等则 hashCode 应相等 |
| `clone` | 拷贝（了解深浅拷贝） |

实体类常重写 `toString`、`equals`、`hashCode`（或用 Lombok，原理要懂）。

---

## 2. 包装类

`Integer`、`Long`、`Double`、`Boolean`… 让基本类型能当对象用（泛型集合需要）。

- 自动装箱/拆箱：`Integer i = 1;` / `int x = i;`
- 缓存：`Integer` 小范围可能是同一对象（不要用 `==` 比 Integer）

`Objects` 工具：`Objects.equals(a,b)` 防 NPE。

---

## 3. StringBuilder

可变字符序列，适合循环拼接：

```java
StringBuilder sb = new StringBuilder();
sb.append("a").append(1);
String s = sb.toString();
```

`StringBuffer` 方法类似，线程安全、略慢；一般单线程用 Builder。

---

## 4. BigDecimal

金钱、精确小数**不要用 double 直接算**：

```java
BigDecimal a = new BigDecimal("0.1");
BigDecimal b = new BigDecimal("0.2");
a.add(b);
```

注意用字符串构造，避免 `new BigDecimal(0.1)` 的二进制误差。

---

## 5. 时间 API

### 旧（了解遗留代码）

`Date`、`SimpleDateFormat`（线程不安全）、`Calendar`

### 新（推荐）

```java
LocalDate date = LocalDate.now();
LocalDateTime dt = LocalDateTime.now();
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
String text = dt.format(fmt);
LocalDateTime parsed = LocalDateTime.parse(text, fmt);
```

- `Period`：日期间隔（年月日）
- `Duration`：时间间隔（时分秒等）

你项目里实体常用 `LocalDateTime`，和这套一致。

---

## 6. Arrays 与比较器

```java
Arrays.sort(arr);
Arrays.sort(arr, (x, y) -> x - y); // 或 Comparator
```

- `Comparable`：对象自身实现比较
- `Comparator`：外部比较器

---

## 7. Lambda 与方法引用

前提：函数式接口（只有一个抽象方法），如 `Runnable`、`Comparator`。

```java
list.forEach(s -> System.out.println(s));
list.forEach(System.out::println); // 方法引用
```

省略规则：参数类型可推、单参数可省括号、单行可省 `{}` 与 return。

---

## 自测

- [ ] 知道金钱用 BigDecimal
- [ ] 会格式化/解析 LocalDateTime
- [ ] 能写一个简单 Lambda 排序
