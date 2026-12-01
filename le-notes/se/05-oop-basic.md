# 05 面向对象基础

## 学习目标

- 理解类与对象、`this`、构造器
- 会写标准 JavaBean（封装）

---

## 1. 类与对象

- **类**：模板（属性 + 行为）
- **对象**：根据类 new 出来的实例

```java
public class Student {
    String name;
    int age;

    public void study() {
        System.out.println(name + " study");
    }
}

Student s = new Student();
s.name = "tom";
s.study();
```

### 内存简述

```text
栈：引用 s ──► 堆：Student 对象 {name, age}
```

`new` 在堆上分配对象；未赋值的引用成员默认 `null`，数值默认 0 等。

---

## 2. this

- 代表**当前对象**
- 常用于区分成员变量与局部变量：`this.name = name;`
- `this(...)` 调用本类其他构造器（必须第一句）

---

## 3. 构造器

- 方法名与类名相同，无返回类型（连 void 都没有）
- 作用：创建对象时初始化
- 若不写，编译器给无参构造；一旦手写有参，无参不再自动生成（需要就显式写上）

```java
public Student() {}
public Student(String name, int age) {
    this.name = name;
    this.age = age;
}
```

---

## 4. 封装与 JavaBean

封装：属性私有，对外提供 getter/setter，保护内部数据。

```java
public class User {
    private Long id;
    private String username;

    public User() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
```

标准 JavaBean 常见约定：

- 私有字段
- 无参构造
- getter/setter
- 可序列化（进阶场景）

你在 Spring/MyBatis 项目里写的 `entity`/`dto` 基本都是这套。

---

## 5. 成员变量 vs 局部变量

| | 成员变量 | 局部变量 |
|--|----------|----------|
| 位置 | 类中方法外 | 方法/代码块内 |
| 默认值 | 有 | 无，必须先赋值 |
| 作用域 | 对象生命周期内 | 所在方法/块 |

---

## 自测

- [ ] 能手写一个带私有字段的实体类
- [ ] 能解释 this 的用途
- [ ] 知道写了有参构造后要不要补无参
