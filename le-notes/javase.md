# JavaSE 复习总结

> 来源：黑马程序员《Java 入门基础视频教程》  
> 视频：[BV1Cv411372m](https://www.bilibili.com/video/BV1Cv411372m/)（约 200 集）  
> 说明：本文按 B 站公开选集标题与课程结构整理，属于**知识体系级复习笔记**，不是逐集听写。

---

## 1. 课程定位

- 面向零基础，从环境、语法到集合、IO、多线程、网络、反射注解。
- 阶段内有综合案例（如 ATM、医院挂号）和阶段/期末真题。
- 官方建议学完后进入 JavaWeb：`BV1m84y1w7Tb`。

---

## 2. 模块大纲（按学习顺序）

### 2.1 入门与工具

- Java 是什么、JDK 安装、DOS 常用命令
- HelloWorld、程序执行原理、跨平台原理
- `JAVA_HOME` / `Path`、IDEA 使用与快捷键

**要会：** 能独立用 IDEA 写并运行一个类。

### 2.2 基础语法

- 注释、字面量、变量、关键字与标识符
- 进制、数据类型、自动/强制类型转换
- 运算符（算术、自增自减、赋值、关系、逻辑、三元）
- `Scanner` 键盘录入

**易错：** 表达式里整型提升；`==` 与引用比较；自增在表达式中的先后顺序。

### 2.3 流程控制

- 分支：`if` / `switch`（注意穿透）
- 循环：`for` / `while` / `do-while`、嵌套、死循环
- `break` / `continue`、`Random`

**要会：** 独立完成猜数字、累加、打印图形类小练习。

### 2.4 数组与方法

- 静态/动态初始化、遍历、内存图
- 求最值、反转、随机排名
- 方法定义、重载、`return`、参数传递（基本类型 vs 引用类型）

**易错：** 数组越界；方法里改引用指向 vs 改对象内容。

### 2.5 综合小案例（语法巩固）

- 买机票、验证码、打分/加密/拷贝、抢红包、素数、乘法表/三角形、双色球

### 2.6 面向对象基础

- 类与对象、内存执行、`this`、构造器
- 封装、标准 JavaBean
- 成员变量 vs 局部变量

**要会：** 写出带私有字段 + getter/setter + 构造器的实体类。

### 2.7 常用 API（基础）

- 包、`String` 常用方法与注意点
- `ArrayList` 增删改查与综合案例

### 2.8 项目：ATM

- 开户、登录、存取款、转账、销户、改密
- 练习：菜单驱动、用集合存账户、简单业务校验

### 2.9 面向对象进阶

| 主题 | 要点 |
|------|------|
| static | 类变量/类方法、工具类、代码块、单例（饿汉/懒汉） |
| 继承 | 权限修饰符、单继承、重写、`super`/`this`、构造器链 |
| 多态 | 好处、向上转型、向下转型 |
| final | 常量、不可继承/重写 |
| 抽象类 | 模板方法模式 |
| 接口 | 多实现、JDK8 默认/静态方法 |
| 内部类 | 成员/静态/匿名内部类 |
| 枚举 | 固定常量集合 |
| 泛型 | 泛型类/接口/方法、通配符上下限 |

### 2.10 常用 API（进阶）与 JDK8

- `Object`：`toString` / `equals` / `clone`
- 包装类、`Objects`、`StringBuilder` / `StringJoiner`
- `Math` / `System` / `Runtime` / `BigDecimal`
- 旧时间：`Date` / `SimpleDateFormat` / `Calendar`
- 新时间：`LocalDate` / `LocalDateTime` / `DateTimeFormatter` / `Period` / `Duration`
- `Arrays`、`Comparable` / `Comparator`
- Lambda、方法引用

### 2.11 算法入门、正则、异常

- 冒泡、选择排序、二分查找
- 正则匹配与替换
- 异常体系、自定义异常、`try-catch-finally` / throws

### 2.12 集合框架

- `Collection` 遍历：迭代器、增强 for、Lambda
- `List`：`ArrayList` / `LinkedList`（栈、队列思想）
- `Set`：`HashSet` / `LinkedHashSet` / `TreeSet`、哈希去重
- `Map`：`HashMap` / `LinkedHashMap` / `TreeMap`、遍历方式
- `Collections`、可变参数、集合嵌套
- 案例：斗地主
- Stream：创建、中间操作、终结操作

**易错：** 并发修改异常；Hash 存自定义对象要重写 `hashCode`/`equals`；Tree 要比较规则。

### 2.13 IO 与特殊文件、日志

- `File`、递归（搜文件、删目录）
- 字符集与乱码
- 字节流 / 字符流 / 缓冲流 / 转换流
- 打印流、数据流、序列化
- `Properties`、XML 读写与约束
- Logback 入门与级别

### 2.14 多线程

- 创建线程：继承 Thread、实现 Runnable、Callable
- 线程安全、同步、通信（了解）
- 线程池、`Executors`
- 并发 vs 并行、生命周期、乐观锁概念

### 2.15 网络编程

- IP / 端口 / 协议、`InetAddress`
- UDP、TCP 一发一收 / 多客户端 / 简易群聊
- TCP 模拟 B/S、线程池优化

### 2.16 Java 高级技术

- JUnit 单元测试
- 反射：Class / 构造器 / 字段 / 方法
- 注解：自定义、元注解、解析
- 动态代理：场景与好处

---

## 3. 核心 Checklist（自测用）

- [ ] 基本类型与引用类型区别说得清
- [ ] 能手写 JavaBean + 简单业务类
- [ ] 继承 / 多态 / 接口能各举一个例子
- [ ] `ArrayList` / `HashMap` 会日常 CRUD
- [ ] 知道 `==` 与 `equals` 何时不同
- [ ] 会用 try-catch 处理异常
- [ ] 会读文件、写文件的基本代码
- [ ] 知道多线程为什么需要同步
- [ ] 知道反射/注解大概解决什么问题

---

## 4. 复习建议

1. **先过大纲勾选**，不会的回对应选集看，不必从头二刷 200 集。
2. **ATM / 集合案例 / IO 拷贝** 建议自己敲一遍。
3. 进阶重点优先：集合、异常、IO、多线程基础、JDK8 时间与 Lambda。
4. 反射、动态代理、复杂网络可先理解概念，做项目时再深挖。

---

## 5. 和后续学习的衔接

学完 JavaSE 后，常见下一段是 **JavaWeb**（前端基础 + SpringBoot + MyBatis）和 **MySQL**。  
Web 课里也会再讲一遍 MySQL 基础；若时间紧，可先跟 Web 课里的 SQL，再回来刷本目录的 `mysql.md` 进阶/运维部分。
