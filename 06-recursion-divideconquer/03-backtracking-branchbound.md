# 03 — 回溯法（全排列/子集/N皇后）与分支限界（Branch and Bound）

## 比喻

想象你在走迷宫。每到岔路口，你选一条路走到底；如果走到死胡同，就**退回**上一个岔路口，换一条路走。这就是回溯——**系统地试，走不通就退**。

再想一个比喻：你在树上找果子。从树根出发，每根树枝都试一遍。走到一根没有果子的枝头，就退回来换另一根。回溯就是**深度优先地遍历决策树**，发现走不通就剪掉这条枝（剪枝 pruning）。

分支限界则更聪明：你不是盲目走到底，而是在走之前先估算"这条路最好能得多少分"。如果最好情况都不如已知的解，直接不走——**带着预算的剪枝**。就像你在拍卖中竞标，如果最高出价预算都不够，就不用举牌了。

## 定义

### 回溯法（Backtracking）

回溯法是一种系统搜索所有候选解的方法，核心是在决策树上做 **DFS + 剪枝**：

| 概念 | 说明 |
|------|------|
| **决策树** | 每一层代表一个决策点，每个分支代表一种选择 |
| **状态** | 当前已做的部分选择（路径） |
| **扩展** | 在当前状态下尝试所有可能的选择 |
| **撤销（回溯）** | 尝试完一个选择后撤销，恢复到选择前的状态，再试下一个 |
| **剪枝** | 提前判断当前路径不可能产生有效解，直接放弃 |

通用模板：
```
backtrack(路径, 选择列表):
    if 满足结束条件:
        记录解
        return
    for 选择 in 选择列表:
        做选择（加入路径）
        backtrack(路径, 选择列表)
        撤销选择（移出路径）  ← 这就是"回溯"
```

### 分支限界法（Branch and Bound）

分支限界是在回溯基础上加入**界限函数（bounding）**，用于优化问题（求最优解而非所有解）：

| 概念 | 说明 |
|------|------|
| **分支（Branch）** | 同回溯，将问题分成子问题 |
| **限界（Bound）** | 计算当前部分解的"最好可能结果"（上界/下界） |
| **剪枝** | 如果当前上界 ≤ 已知最优解，剪掉此分支 |

### 回溯 vs 分支限界

| 特征 | 回溯 | 分支限界 |
|------|------|---------|
| 目标 | 找所有解 / 任意解 | 找最优解 |
| 策略 | DFS 遍历 | DFS/BFS + 上下界剪枝 |
| 剪枝依据 | 约束合法性（可行剪枝） | 约束 + 目标函数界（最优性剪枝） |
| 典型问题 | 全排列、子集、N皇后 | 0/1背包、TSP、任务分配 |

## 为什么需要

1. **很多问题没有公式解**：全排列、N皇后、数独——没有数学公式能直接算出答案，只能搜索。
2. **暴力枚举太慢**：N=8 的皇后问题，8×8 棋盘放 8 个皇后有 C(64,8) ≈ 44 亿种放法。回溯+剪枝只需检查 1965 次（15.7 万倍加速）。
3. **剪枝是关键**：回溯的威力不在于"试所有"，而在于"尽早放弃不可能的分支"。N=4 皇后：尝试 60 次，剪枝 44 次（73% 的分支被跳过）。
4. **分支限界用于优化问题**：0/1背包用回溯最坏 O(2^n)，加上上界剪枝后实际运行远快于 2^n——大部分分支因"上界不够好"被跳过。

> **回溯 = 决策树上的 DFS + 撤销操作**。核心技巧是"做选择 → 递归 → 撤销选择"三步循环。撤销是为了让下一次循环从干净状态开始。

## 逐字拆解

### 1. 全排列（交换法回溯）

```java
static void permute(int[] nums, int start, List<List<Integer>> results) {
    permCallCount++;
    if (start == nums.length) {             // 所有位置都确定了 → 记录一个排列
        results.add(copy(nums));
        return;
    }
    for (int i = start; i < nums.length; i++) {
        swap(nums, start, i);               // 做选择：把第 i 个元素放到 start 位置
        permute(nums, start + 1, results);  // 递归：确定下一个位置
        swap(nums, start, i);               // 撤销选择：换回来，恢复原状
    }
}
```

**决策树**（`[1,2,3]`）：
```
              [1,2,3]
           /     |     \
       swap0,0  swap0,1  swap0,2
         [1,2,3]  [2,1,3]  [3,2,1]
        /    \    / \      / \
   [1,2,3][1,3,2] ...    [3,2,1][3,1,2]
```

每层 `start` 确定一个位置，从 `start` 开始依次和每个元素交换。递归调用次数 16 = 1 + 3 + 6 + 6（各层节点数之和）。

### 2. 子集（选/不选回溯）

```java
static void subsets(int[] nums, int start, List<Integer> current, List<List<Integer>> results) {
    results.add(new ArrayList<>(current));  // 每个节点都是一个子集（包括空集）
    for (int i = start; i < nums.length; i++) {
        current.add(nums[i]);               // 做：选 nums[i]
        subsets(nums, i + 1, current, results); // 递归：从 i+1 继续选
        current.remove(current.size() - 1); // 撤销：移除最后一个
    }
}
```

**关键区别**：全排列用 swap（因为顺序重要），子集用 add/remove（因为只选不排）。子集的 `i + 1` 保证只往后选，避免重复（`[1,2]` 和 `[2,1]` 是同一个子集）。

### 3. N皇后（约束剪枝）

```java
static void solveNQueens(int n, int row, int[] cols, List<int[]> solutions) {
    if (row == n) {                         // 所有行都放好了 → 记录解
        solutions.add(cols.clone());
        return;
    }
    for (int col = 0; col < n; col++) {
        nQueensAttempts++;                  // 统计尝试次数
        if (isValid(cols, row, col)) {      // 剪枝：检查列冲突和对角线冲突
            nQueensPlaced++;
            cols[row] = col;                // 做：在第 row 行放皇后到 col 列
            solveNQueens(n, row + 1, cols, solutions);  // 递归：放下一行
            cols[row] = -1;                 // 撤销：移走皇后
        }
    }
}

static boolean isValid(int[] cols, int row, int col) {
    for (int r = 0; r < row; r++) {
        if (cols[r] == col) return false;                              // 同列冲突
        if (Math.abs(cols[r] - col) == Math.abs(r - row)) return false; // 对角线冲突
    }
    return true;
}
```

**剪枝效果**（N=4）：
- 尝试放置：60 次
- 成功放置：16 次
- 剪枝：44 次（73% 的尝试被 `isValid` 拒绝）

**对角线检测原理**：两个位置 `(r1,c1)` 和 `(r2,c2)` 在同一条对角线上，当且仅当 `|r1-r2| == |c1-c2|`（行差等于列差）。

### 4. 分支限界：0/1背包

```java
// 上界 = 当前价值 + 剩余容量按单位价值贪心填充（允许拆分物品）
static double upperBound(int idx, int capacity, int curWeight, int curValue, Item[] items) {
    double bound = curValue;
    int remaining = capacity - curWeight;
    int i = idx;
    while (i < items.length && items[i].weight <= remaining) {
        remaining -= items[i].weight;       // 整个装
        bound += items[i].value;
        i++;
    }
    if (i < items.length && remaining > 0) {
        bound += remaining * items[i].valuePerWeight;  // 拆分装一部分
    }
    return bound;
}

static void knapsackBB(int idx, int curW, int curV, int cap, Item[] items, boolean[] chosen) {
    if (idx == items.length) {
        if (curW <= cap && curV > bestValue) { bestValue = curV; bestChoice = chosen.clone(); }
        return;
    }
    double bound = upperBound(idx, cap, curW, curV, items);
    if (bound <= bestValue) return;         // 剪枝：上界不如已知最优，放弃

    // 分支1：选第 idx 个物品
    if (curW + items[idx].weight <= cap) {
        chosen[idx] = true;
        knapsackBB(idx + 1, curW + items[idx].weight, curV + items[idx].value, cap, items, chosen);
        chosen[idx] = false;
    }
    // 分支2：不选第 idx 个物品
    if (upperBound(idx+1, cap, curW, curV, items) > bestValue) {
        knapsackBB(idx + 1, curW, curV, cap, items, chosen);
    }
}
```

**执行过程**（物品 `[(10,60), (20,100), (30,120)]`，容量 50，按单位价值已排序）：

```
选[0]:      重=10, 值=60,  上界=240.0  ← 贪心上界：60+100+120×(20/30)=240
选[0,1]:    重=30, 值=160, 上界=240.0  ← 60+100+120×(20/30)=240
选[0,1]+2:  重=60(超限), 剪枝          ← 超重
不选[2]选[0,1]: 重=30, 值=160, 上界=160.0  ← 60+100=160
不选[1]选[0]:  重=10, 值=60,  上界=180.0  ← 60+120=180
选[0,2]:    重=40, 值=180, 上界=180.0  ← 60+120=180
不选[0]:    重=0,  值=0,   上界=220.0  ← 100+120=220
选[1]:      重=20, 值=100, 上界=220.0
选[1,2]:    重=50, 值=220, 上界=220.0  ← 最优解！
```

**关键**：上界是"允许拆分物品的贪心解"——它一定 ≥ 不可拆分的 0/1 背包最优解。如果上界 ≤ 当前最优值，这条分支不可能产生更好的解，直接剪掉。

## 易错点

1. **忘记撤销选择** → 回溯的核心是"做选择 → 递归 → 撤销选择"。漏掉撤销会导致后续分支状态错误。全排列用 `swap` 必须swap回来；子集用 `add` 必须 `remove`。
2. **全排列 swap 法的重复元素** → 如果数组有重复元素（如 `[1,1,2]`），交换法会产生重复排列。需要用 Set 去重或跳过相同元素。
3. **子集忘记 `new ArrayList<>(current)`** → 直接把 `current` 引用加入 results，后续修改 current 会影响已存入的解。必须拷贝。
4. **N皇后对角线判断写反** → `Math.abs(cols[r] - col) == Math.abs(r - row)` 是正确的。注意是行差和列差都取绝对值后比较，不是 `cols[r] - col == r - row`（这只检测一条对角线）。
5. **分支限界的上界计算错误** → 上界必须 ≥ 真实最优解（对于最大化问题）。如果上界算低了，会错误剪掉含最优解的分支。用"松弛"技巧：允许拆分物品使问题变简单，从而快速得到上界。
6. **分支限界初始 bestValue 设为 0** → 如果所有价值都是正数可以，但如果价值可能为负，应设为负无穷。对于 0/1 背包，物品价值非负，初始 0 没问题。
7. **回溯效率取决于剪枝质量** → 没有剪枝的回溯就是暴力枚举。N皇后如果没有 `isValid` 剪枝，N=8 需要 8^8 ≈ 1677 万次；有剪枝只需约 2000 次。
8. **递归深度等于决策步数** → 全排列 [1,2,3] 递归深度 3（每层确定一个位置）。N皇后 N=4 递归深度 4（每层放一行）。大数据量时注意栈溢出。
