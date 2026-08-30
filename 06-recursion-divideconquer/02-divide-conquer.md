# 02 — 分治：归并排序 / 快速排序 / 最近点对

## 比喻

想象你要在 1000 张考试卷子里按分数排序。一个人从头到尾排很慢。于是你把卷子分成两摞，每摞 500 张，分别交给两个人去排；排好后，你再把两摞有序的卷子**合并**（每次取两摞中分数较小的那张）。这就是分治——**把大问题拆成小问题，各自解决，再合并结果**。

再想一个比喻：**折纸找最近点对**。纸上有 100 个点，要找距离最近的两个。暴力方法是两两比较（100×99/2 = 4950 次）。分治方法：把纸从中间对折，分左右两半各 50 个点，分别找各自半边的最近点对，然后只检查"跨中线"的那些点——大部分点会被排除。

分治三步曲：**Divide（分）→ Conquer（治）→ Combine（合）**。

## 定义

分治法（Divide and Conquer）是一种算法设计范式：

| 步骤 | 说明 | 归并排序示例 |
|------|------|-------------|
| **Divide（分）** | 将问题分成规模更小的同类子问题 | 数组从中间切成两半 |
| **Conquer（治）** | 递归求解子问题 | 递归排序左半和右半 |
| **Combine（合）** | 合并子问题的解得到原问题的解 | 用 merge 合并两个有序子数组 |

### 通用递推关系

```
T(n) = a · T(n/b) + f(n)
```
- `a`：子问题个数
- `n/b`：每个子问题的规模
- `f(n)`：分和合的代价

### 三大经典分治算法

| 算法 | 分 | 合 | 复杂度 | 稳定 | 原地 |
|------|----|----|--------|------|------|
| 归并排序 | 对半切 | 两个有序数组合并 O(n) | O(n log n) | 是 | 否（需 O(n) 额外空间） |
| 快速排序 | 按 pivot 分大小 | 无需合并（分完即排好） | 平均 O(n log n)，最坏 O(n²) | 否 | 是 |
| 最近点对 | 按 x 坐标切左右 | 检查跨中线带宽 2d 的条带 | O(n log n) | — | — |

## 为什么需要

1. **暴力解法太慢**：
   - 排序：暴力 O(n²)，分治 O(n log n)。排 100 万元素：10^12 vs 2×10^7，差 5 万倍。
   - 最近点对：暴力 O(n²)，分治 O(n log n)。100 万元素：10^12 vs 2×10^7。
2. **分治天然适合并行**：左半和右半互相独立，可以分配到不同 CPU 核心同时计算。
3. **分治是降低复杂度的核心武器**：很多 O(n²) 问题用分治能降到 O(n log n)，本质是"每次把问题规模减半，只做线性级别的分合工作"。

> **归并 vs 快排**：归并排序"分得简单（对半切），合得复杂（merge 两个有序数组）"；快排"分得复杂（partition 按大小分），合得简单（什么都不用做）"。互补关系。

## 逐字拆解

### 1. 归并排序

```java
static void mergeSort(int[] arr, int lo, int hi) {
    if (lo >= hi) return;                    // base case: 1个元素自然有序
    int mid = lo + (hi - lo) / 2;            // 分：找中点（避免溢出写法）
    System.out.println("分: " + arrStr(arr, lo, mid) + " | " + arrStr(arr, mid+1, hi));
    mergeSort(arr, lo, mid);                 // 治：递归排左半
    mergeSort(arr, mid + 1, hi);             // 治：递归排右半
    merge(arr, lo, mid, hi);                 // 合：合并两个有序子数组
}

static void merge(int[] arr, int lo, int mid, int hi) {
    int[] left = Arrays.copyOfRange(arr, lo, mid + 1);   // 拷贝左半
    int[] right = Arrays.copyOfRange(arr, mid + 1, hi + 1); // 拷贝右半
    int i = 0, j = 0, k = lo;
    while (i < left.length && j < right.length) {        // 双指针取较小者
        if (left[i] <= right[j]) arr[k++] = left[i++];   // <= 保证稳定性
        else arr[k++] = right[j++];
    }
    while (i < left.length) arr[k++] = left[i++];        // 左半剩余
    while (j < right.length) arr[k++] = right[j++];      // 右半剩余
}
```

**执行过程**（`[38, 27, 43, 3, 9, 82, 10]`）：
```
分: [38, 27, 43, 3] | [9, 82, 10]     ← 第1层：对半切
分: [38, 27] | [43, 3]                 ← 第2层左：继续切
分: [38] | [27]                        ← 第3层：到单个元素
合并: [27, 38]                          ← 归来：合并
分: [43] | [3]
合并: [3, 43]
合并: [3, 27, 38, 43]                   ← 第2层合并完成
分: [9, 82] | [10]
...
合并: [3, 9, 10, 27, 38, 43, 82]        ← 最终合并
```

递推：`T(n) = 2T(n/2) + O(n)` → Master 定理案例2 → **O(n log n)**。

**稳定性**：`left[i] <= right[j]` 用 `<=` 而非 `<`，保证相等时左半先放，维持原始相对顺序。

### 2. 快速排序

```java
static void quickSort(int[] arr, int lo, int hi) {
    if (lo >= hi) return;
    int pivot = arr[lo];                    // 选第一个元素做 pivot
    int[] part = partition(arr, lo, hi);    // 分：比 pivot 小的左，大的右
    System.out.println("  ".repeat(indentLevel) + "分区(pivot=" + pivot + "): " + ...);
    quickSort(arr, lo, part[0] - 1);        // 治左半
    quickSort(arr, part[0] + 1, hi);        // 治右半
    // 合：什么都不用做！分完就已经在正确位置
}

static int[] partition(int[] arr, int lo, int hi) {
    int pivot = arr[lo];
    int i = lo;                             // i 指向"小于 pivot 区域"的右边界
    for (int j = lo + 1; j <= hi; j++) {
        if (arr[j] < pivot) {
            i++;                            // 扩大小区域
            swap(arr, i, j);                // 把小元素换进来
        }
    }
    swap(arr, lo, i);                       // pivot 放到正确位置
    return new int[]{i};                    // 返回 pivot 最终位置
}
```

**执行过程**（`[5, 3, 8, 1, 9, 2, 7, 4, 6]`）：
```
分区(pivot=5): [4, 3, 1, 2] 5 [8, 7, 9, 6]    ← 5 到位，左边都<5，右边都>5
  分区(pivot=4): [2, 3, 1] 4 []                ← 4 到位
    分区(pivot=2): [1] 2 [3]                   ← 2 到位
  分区(pivot=8): [6, 7] 8 [9]                  ← 8 到位
    分区(pivot=6): [] 6 [7]                    ← 6 到位
```

**关键区别**：快排的"合"是空操作——partition 之后 pivot 已在最终位置，左右子数组各自递归排序即可，无需 merge。

**最坏情况**：每次 pivot 都是最小/最大值（如已排序数组 + 选第一个元素），分区极度不均衡：`T(n) = T(n-1) + O(n)` → O(n²)。优化：随机选 pivot、三数取中。

### 3. 最近点对（Closest Pair of Points）

```java
static double closestPair(Point[] px, int lo, int hi, Point[] closest) {
    if (hi - lo + 1 <= 3) return bruteForce(px, lo, hi, closest); // ≤3个点暴力

    int mid = lo + (hi - lo) / 2;
    Point midPoint = px[mid];

    double dl = closestPair(px, lo, mid, leftClosest);     // 左半最近距离
    double dr = closestPair(px, mid + 1, hi, rightClosest); // 右半最近距离
    double d = Math.min(dl, dr);                            // 取较小者

    // 合：检查跨中线的点对
    Point[] strip = ...; // 收集 |x - midX| < d 的点
    Arrays.sort(strip, by_y);                               // 按 y 排序
    for (int i = 0; i < stripLen; i++) {
        for (int j = i + 1; j < stripLen && (strip[j].y - strip[i].y) < d; j++) {
            // 关键：内层循环最多跑 7 次（已证明）
            double dd = strip[i].distTo(strip[j]);
            if (dd < d) { d = dd; 更新最近点对; }
        }
    }
    return d;
}
```

**为什么 O(n log n)**：
- 分：O(1) 找中点
- 治：2 个 T(n/2)
- 合：strip 按 y 排序 O(n log n) + 扫描 O(n)（内层最多常数次）

递推 `T(n) = 2T(n/2) + O(n log n)`。但可以优化：预先按 y 排序维护，合并时归并，降为 `T(n) = 2T(n/2) + O(n)` → **O(n log n)**。

**关键洞察**：跨中线的点对，只需检查 y 坐标差 < d 的。按 y 排序后，对于每个点只需往后看最多 7 个点（鸽巢原理证明：d×2d 矩形内最多放 8 个点使两两距离 ≥ d）。

## 易错点

1. **`mid = (lo + hi) / 2` 溢出** → `lo + hi` 可能超过 int 范围。正确写法：`mid = lo + (hi - lo) / 2`。
2. **归并排序 merge 的稳定性** → `left[i] <= right[j]` 写成 `<` 会破坏稳定性（相等元素右半先放）。稳定排序要求相等元素保持原始顺序。
3. **快排最坏情况** → 已排序数组 + 选第一个元素做 pivot → 每次分区 1 和 n-1 → O(n²)。用随机 pivot 或三数取中规避。
4. **快排 partition 后忘记把 pivot 放到正确位置** → `swap(arr, lo, i)` 这行漏掉 → pivot 位置错误 → 排序结果错误。
5. **最近点对的 strip 没按 y 排序** → 内层循环从 O(1) 退化到 O(n) → 整体从 O(n log n) 退化到 O(n²)。
6. **最近点对 base case 阈值太小** → 如果 `<= 1` 才暴力，递归到 2 个点时 strip 逻辑可能出问题。通常 `<= 3` 转暴力。
7. **分治不等于递归** → 递归是一种实现手段，分治是一种设计策略。递归可以做非分治的事（如回溯），分治也可以用迭代实现（如自底向上的归并排序）。
8. **归并排序的额外空间** → merge 需要拷贝子数组，空间 O(n)。写题时如果要求 O(1) 空间，归并不适用。
