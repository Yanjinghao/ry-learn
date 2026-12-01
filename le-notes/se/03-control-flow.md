# 03 流程控制

## 学习目标

- 熟练使用分支与三种循环
- 理解 `break` / `continue`、`switch` 穿透

---

## 1. 分支

### if

```java
if (score >= 90) {
    // ...
} else if (score >= 60) {
    // ...
} else {
    // ...
}
```

条件必须是 `boolean`。

### switch

```java
switch (day) {
    case 1:
        System.out.println("一");
        break; // 没有 break 会穿透到后面 case
    case 2:
        System.out.println("二");
        break;
    default:
        System.out.println("其他");
}
```

适用：等值匹配（`int`/`String`/`enum` 等）。需要区间判断用 `if` 更自然。

---

## 2. 循环

| 形式 | 典型用途 |
|------|----------|
| `for` | 次数明确 |
| `while` | 条件驱动，次数不明 |
| `do-while` | 至少执行一次 |

```java
for (int i = 0; i < 10; i++) { }

int i = 0;
while (i < 10) { i++; }

do { /* ... */ } while (condition);
```

嵌套：外层控制行、内层控制列（打印矩形、九九表）。

死循环：`while(true)` / `for(;;)`，内部用 `break` 退出。

---

## 3. break / continue

- `break`：结束**当前**循环（或 switch）
- `continue`：结束**本轮**，进入下一轮

带标签的 break 可跳出外层循环（了解即可）。

---

## 4. Random

```java
Random r = new Random();
int n = r.nextInt(100);     // 0~99
int m = r.nextInt(100) + 1; // 1~100
```

经典练习：猜数字。

---

## 练习建议

- 累加 1～100、偶数和
- 打印直角三角形 / 九九乘法表
- 猜数字（提示大小）

## 自测

- [ ] 能说清 switch 为什么要 break
- [ ] 三种循环各写一个例子
- [ ] 区分 break 与 continue
