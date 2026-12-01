# 01 入门与工具

## 学习目标

- 说清 JVM / JRE / JDK 分别干什么
- 能解释「一次编写，到处运行」
- 能用 IDEA 创建、运行一个 `main` 方法

---

## 1. Java 是什么

- **语言**：写 `.java` 源码
- **平台**：编译成字节码 `.class`，由 **JVM** 执行
- 常见用途：后端服务、Android（历史）、大数据组件等

对前端的类比：浏览器跑 JS；JVM 跑 Java 字节码。

---

## 2. JDK / JRE / JVM

| 概念 | 含义 |
|------|------|
| JVM | Java 虚拟机，真正执行字节码 |
| JRE | 运行环境 = JVM + 核心类库（只会跑、不开发） |
| JDK | 开发包 = JRE + 编译器 `javac` 等工具 |

开发机器装 **JDK**（你项目用的是 JDK 17）。

---

## 3. 跨平台原理

```text
.java  --javac-->  .class（字节码）  --各平台 JVM-->  机器指令
```

换操作系统不改源码，只要该系统有对应 JVM。

---

## 4. 环境变量

- `JAVA_HOME`：JDK 安装根目录
- `Path` 增加：`%JAVA_HOME%\bin`
- 验证：`java -version`、`javac -version`

---

## 5. HelloWorld 与执行流程

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("hello");
    }
}
```

1. 源文件名通常与 `public` 类名一致：`Hello.java`
2. `javac Hello.java` → `Hello.class`
3. `java Hello`（不要写 `.class`）

IDEA 里点运行，本质仍是编译 + 交给 JVM。

---

## 6. IDEA 最小技能

- 新建 Project / Module
- 写类、运行 `main`
- 常用：格式化、自动导包、断点调试（Debug）
- 项目 SDK 选对 JDK 17

---

## 自测

- [ ] 能画出 JDK ⊃ JRE ⊃ JVM
- [ ] 能口述编译与运行两步
- [ ] IDEA 里独立跑通 HelloWorld
