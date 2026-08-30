# 01 — 递归思维与递归树分析

## 比喻

想象你站在一条长走廊前，要走到尽头。你说："走到尽头就是：如果眼前就是墙，停下；否则往前走一步，然后'走到尽头'。"——你用"走到尽头"来定义"走到尽头"，这就是递归。

再想一个更直观的比喻：**俄罗斯套娃**。打开最大的套娃，里面是个小一号的套娃；再打开，又是一个更小的……直到最小的那个不可拆开（base case）。每一层套娃的"打开"就是一次递归调用，最小套娃就是递归终止条件，然后你从最小的开始一层层盖回去——这就是递归返回。

递归的核心思维：**把大问题拆成同结构的子问题，直到触底，再逐层汇总返回**。

## 定义

递归（Recursion）是指一个函数直接或间接调用自身。一个递归函数必须包含两个要素：

| 要素 | 说明 | 示例 |
|------|------|------|
| **Base case（基本情况）** | 递归终止条件，不可再分 | `factorial(1) = 1` |
| **Recursive case（递归情况）** | 将问题分解为更小的子问题并递归调用 | `factorial(n) = n * factorial(n-1)` |

### 递归三要素

1. **参数语义**：每层递归的参数代表什么（如 `n` 代表"还剩多少"）
2. **返回语义**：每层递归的返回值代表什么（如 `factorial(n)` 返回 `n!`）
3. **递推关系**：当前层如何利用子问题的结果（如 `n * factorial(n-1)`）

### 递归树

每次递归调用是树的一个节点，调用关系是边。树叶是 base case。递归树的**节点总数**等于总调用次数，**树高**等于最大递归深度。

```
fib(5)
├── fib(4)                    ← 左子树
│   ├── fib(3)
│   │   ├── fib(2)
│   │   │   ├── fib(1)=1      ← base case
│   │   │   └── fib(0)=0      ← base case
│   │   └── fib(1)=1
│   └── fib(2)
│       ├── fib(1)=1
│       └── fib(0)=0
└── fib(3)                    ← 右子树
    ├── fib(2)
    │   ├── fib(1)=1
    │   └── fib(0)=0
    └── fib(1)=1
```

fib(5) 的递归树有 15 个节点，说明朴素递归 fib(5) 总共调用了 15 次。

## 为什么需要

递归不是"炫技"，它是解决**自相似结构问题**的最自然工具：

1. **问题本身是递归定义的**：阶乘 `n! = n × (n-1)!`、斐波那契 `fib(n) = fib(n-1) + fib(n-2)`、树的遍历——定义就是递归的，代码自然递归。
2. **分治思想的基础**：归并排序、快速排序都是"把数组分成两半，分别排序，再合并"——递归是分治的语言。
3. **回溯搜索的基础**：全排列、N皇后、迷宫求解——"选一个，走到底，走不通就退回来换一个"——递归天然表达回溯。

> **递归 vs 迭代**：理论上所有递归都能改写成迭代（用显式栈模拟调用栈），但很多问题用递归表达更清晰、更不易出错。代价是递归有栈空间开销（O(深度)），深度过大会 StackOverflow。

### Master 定理（主定理）

分析分治递归 `T(n) = aT(n/b) + f(n)` 的复杂度工具：

| 条件 | 结论 | 示例 |
|------|------|------|
| `f(n) = O(n^c), c < log_b(a)` | `T(n) = Θ(n^{log_b(a)})` | `T(n) = 3T(n/2) + O(n)` → O(n^1.585) |
| `f(n) = Θ(n^c), c = log_b(a)` | `T(n) = Θ(n^c log n)` | `T(n) = 2T(n/2) + O(n)` → O(n log n) |
| `f(n) = Ω(n^c), c > log_b(a)` | `T(n) = Θ(f(n))` | `T(n) = 2T(n/2) + O(n²)` → O(n²) |

口诀：**比较 f(n) 和 n^{log_b(a)} 谁大，取大的那个；相等则多乘个 log**。

## 逐字拆解

### 1. 阶乘：最简单的递归

```java
static long factorial(int n, int depth) {
    maxDepth = Math.max(maxDepth, depth);  // 记录调用栈深度
    if (n <= 1) {                           // base case: 0! = 1! = 1
        return 1;
    }
    long sub = factorial(n - 1, depth + 1); // 递归：先算 (n-1)!
    long result = n * sub;                  // 归来：n * (n-1)!
    return result;
}
```

调用链展开：`factorial(5) → factorial(4) → ... → factorial(1)`（触底返回1）→ 逐层乘回来 `1→2→6→24→120`。

**关键**：`factorial(n-1, depth+1)` 这行执行时，当前函数会**暂停**在等号左边，把控制权交给下一层。等下一层 return 后，当前函数才继续执行 `n * sub`。这就是"递（下去）→ 归（回来）"。

### 2. 斐波那契：朴素递归 vs 记忆化 vs 迭代

```java
// 朴素递归：O(2^n) — 大量重复计算
static int fibNaive(int n) {
    naiveCalls++;                    // 统计调用次数
    if (n <= 1) return n;            // base case
    return fibNaive(n-1) + fibNaive(n-2);
}

// 记忆化递归：O(n) — 算过的存起来，不重算
static int fibMemo(int n) {
    memoCalls++;
    if (n <= 1) return n;
    if (memo.containsKey(n)) return memo.get(n);  // 查缓存
    int val = fibMemo(n-1) + fibMemo(n-2);
    memo.put(n, val);                              // 存缓存
    return val;
}

// 迭代：O(n) — 无栈开销
static int fibIter(int n) {
    if (n <= 1) return n;
    int prev = 0, curr = 1;
    for (int i = 2; i <= n; i++) {
        int next = prev + curr;
        prev = curr;
        curr = next;
    }
    return curr;
}
```

**数据对比**（fib(10)）：

| 方法 | 结果 | 调用次数 | 复杂度 |
|------|------|---------|--------|
| 朴素递归 | 55 | **177** | O(2^n) |
| 记忆化递归 | 55 | **19** | O(n) |
| 迭代 | 55 | — | O(n) |

朴素递归 177 次调用 vs 记忆化 19 次——重复计算是递归最大的性能杀手。

### 3. 汉诺塔：经典递归思维

```java
static void hanoi(int n, char from, char aux, char to) {
    if (n == 1) {                                    // base case: 一个盘子直接搬
        System.out.println("Move disk 1: " + from + " -> " + to);
        return;
    }
    hanoi(n - 1, from, to, aux);   // 步骤1: 把上面 n-1 个盘子从 from 借助 to 移到 aux
    System.out.println("Move disk " + n + ": " + from + " -> " + to);  // 步骤2: 把最大的盘子从 from 移到 to
    hanoi(n - 1, aux, from, to);   // 步骤3: 把 aux 上的 n-1 个盘子借助 from 移到 to
}
```

**递推公式**：`T(n) = 2T(n-1) + 1`，解为 `T(n) = 2^n - 1`。n=3 时 7 步，n=64 时 2^64-1 ≈ 1.8×10^19 步。

### 4. 递归深度溢出

```java
// Java 不支持尾递归优化 (TCO)
// 深度 100000 的递归会抛出 StackOverflowError
// 解决方案：改为迭代
static long factorialIter(int n) {
    long result = 1;
    for (int i = 2; i <= n; i++) result *= i;
    return result;
}
```

Java 默认栈大小约 512KB~1MB，递归深度过万就可能溢出。函数式语言（如 Scala、Haskell）支持尾递归优化，Java 不支持——深递归必须改迭代。

## 易错点

1. **忘记 base case 或 base case 写错** → 无限递归 → StackOverflowError。永远先写终止条件。
2. **递归参数没收缩** → 如 `factorial(n)` 里写 `factorial(n)` 而不是 `factorial(n-1)` → 永远不到 base case。
3. **重复计算不感知** → 朴素 fib(n) 对同一个子问题算了很多遍。加 memo 数组/Map 即可变 O(n)。
4. **混淆递归深度与调用次数** → 递归深度 = 树高 = 栈空间；调用次数 = 树节点总数 = 时间。fib(5) 深度 5，但调用 15 次。
5. **Java 无尾递归优化** → `return n * factorial(n-1)` 不是尾递归（乘法在递归返回之后执行），即使改写成"看起来尾递归"的形式，Java 编译器也不会优化。深递归只能改迭代。
6. **全局状态污染** → 递归函数里用 static 变量计数（如 `naiveCalls`），多个测试用例间忘记重置 → 数据错乱。每次调用前归零。
7. **Master 定理适用条件记错** → `a ≥ 1, b > 1`，且 `f(n)` 必须是多项式。`T(n) = 2T(n-1) + 1`（减法不是除法）不能用 Master 定理，应解为 O(2^n)。
