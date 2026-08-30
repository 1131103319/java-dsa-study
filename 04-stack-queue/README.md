# 第 04 章 — 栈与队列

本章覆盖三种核心线性结构：栈（LIFO）、队列（FIFO）、双端队列（Deque），以及高级应用单调栈与单调队列。所有数据结构从零手写，不依赖 `java.util` 的栈/队列实现。

## 目录

| 序号 | 文件 | 主题 |
|------|------|------|
| 01 | `01-stack-impl.java` / `.md` | 栈手写实现（数组/链表）与应用 |
| 02 | `02-queue-impl.java` / `.md` | 队列手写实现（数组/链表/循环队列） |
| 03 | `03-deque-monotonic.java` / `.md` | 双端队列 Deque 与单调栈/单调队列 |

## 知识脉络

```
栈 (LIFO)                    队列 (FIFO)               双端队列 (Deque)
  ├─ 数组实现                   ├─ 朴素数组队列             ├─ 循环数组实现
  ├─ 链表实现                   ├─ 链表队列                 ├─ = 栈 + 队列的超集
  └─ 应用                       ├─ 循环队列                 │
     ├─ 括号匹配                │  ├─ 计数器法              单调栈（递减/递增）
     ├─ 后缀表达式求值          │  └─ 浪费槽位法              ├─ 下一个更大元素 O(n)
     └─ 函数调用模拟            └─ 指针绕回 (取模)            ├─ 每日温度 O(n)
                                                            └─ 柱状图最大矩形 O(n)

                                                         单调队列（递减/递增）
                                                            └─ 滑动窗口最大/最小值 O(n)
```

## 核心思想

1. **栈**：LIFO，只操作栈顶。匹配嵌套、逆序、回退场景。
2. **队列**：FIFO，队尾入队首出。匹配公平调度、BFS 场景。
3. **循环队列**：取模绕回，空间零浪费。核心难点是判空判满。
4. **单调栈/队列**：提前淘汰不可能成为答案的元素，O(n²)→O(n)。

## 编译运行

```bash
cd 04-stack-queue
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-stack-impl.java && java -cp /tmp/jchk StackImpl
mkdir -p /tmp/jchk && javac -d /tmp/jchk 02-queue-impl.java && java -cp /tmp/jchk QueueImpl
mkdir -p /tmp/jchk && javac -d /tmp/jchk 03-deque-monotonic.java && java -cp /tmp/jchk DequeMonotonic
```

每个 `.java` 文件头部有 `// 预期输出:` 注释，可逐行对照验证。
