# 第六章：递归与分治

本章涵盖递归思维、分治算法、回溯法与分支限界——从"函数调用自身"的基础概念到"决策树搜索+剪枝"的高级技巧。

## 目录

| 序号 | 主题 | 文件 | 核心内容 |
|------|------|------|---------|
| 01 | 递归思维与递归树分析 | `01-recursion-thinking.java` + `.md` | 阶乘、斐波那契（朴素/记忆化/迭代）、递归树可视化、汉诺塔、Master定理、栈溢出 |
| 02 | 分治：归并/快排/最近点对 | `02-divide-conquer.java` + `.md` | 归并排序（分合过程追踪）、快速排序（partition可视化）、最近点对 O(n log n) |
| 03 | 回溯法与分支限界 | `03-backtracking-branchbound.java` + `.md` | 全排列、子集、N皇后（剪枝统计）、0/1背包分支限界（上界剪枝） |

## 知识脉络

```
递归（基础工具）
  ├── 递归思维：base case + recursive case
  │     ├── 阶乘、斐波那契、汉诺塔
  │     └── Master 定理分析复杂度
  │
  ├── 分治（递归的应用范式）
  │     ├── 归并排序：分简单(对半切) + 合复杂(merge)
  │     ├── 快速排序：分复杂(partition) + 合简单(无需合)
  │     └── 最近点对：分 + 跨中线检查
  │
  └── 回溯（递归 + 撤销 + 剪枝）
        ├── 约束满足：全排列、子集、N皇后
        ├── 优化问题：分支限界（上界剪枝）
        └── 核心：做选择 → 递归 → 撤销选择
```

## 编译运行

```bash
# 编译运行单个文件
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-recursion-thinking.java && java -cp /tmp/jchk RecursionThinking
javac -d /tmp/jchk 02-divide-conquer.java && java -cp /tmp/jchk DivideConquer
javac -d /tmp/jchk 03-backtracking-branchbound.java && java -cp /tmp/jchk BacktrackingBranchBound
```

## 核心要点

1. **递归三要素**：参数语义、返回语义、递推关系。先想清楚这三点再写代码。
2. **Master 定理**：`T(n) = aT(n/b) + f(n)`，比较 `f(n)` 与 `n^{log_b(a)}` 的大小关系确定复杂度。
3. **记忆化**：朴素递归 fib(10) 调用 177 次，记忆化后只需 19 次。重复计算是递归性能杀手。
4. **Java 无尾递归优化**：深递归必须改迭代，否则 StackOverflowError。
5. **分治三步**：Divide → Conquer → Combine。归并排序合复杂，快排分复杂。
6. **回溯核心**：在决策树上 DFS + 撤销 + 剪枝。剪枝质量决定效率。
7. **分支限界**：在回溯基础上加目标函数的上下界剪枝，用于求最优解。
