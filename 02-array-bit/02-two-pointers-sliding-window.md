# 02 — 双指针 / 滑动窗口技巧

## 比喻

双指针像"两个人从走廊两头往中间走"（对撞）或"一个人快一个人慢在同一条道上跑"（快慢）。滑动窗口像"火车车窗"：窗框大小固定或可伸缩，你只关心窗内的景色，窗一格一格滑过去看全景。

## 定义

**双指针（Two Pointers）**用两个下标在数组/字符串上协同移动，把暴力 `O(n²)` 的双重循环降为 `O(n)`。分两类：

- **对撞指针**：`lo` 从左、`hi` 从右向中间靠。适用于有序数组的两数之和、回文判定。
- **快慢指针**：`fast` 先走、`slow` 跟上。适用于原地去重、找中点、环检测。

**滑动窗口（Sliding Window）**是双指针的变种，维护一个 `[lo, hi]` 区间（窗口），通过扩张 `hi` 和收缩 `lo` 来遍历所有合法子串/子数组：

- **固定窗口**：窗口大小 `k` 不变，整体平移。
- **可变窗口**：窗口大小随条件伸缩，求最长/最短满足条件的子区间。

## 为什么需要

- 把 `O(n²)` 暴力搜索优化到 `O(n)` 是面试最高频考点之一。
- 原地操作（去重/移除）无需额外数组，`O(1)` 空间。
- 滑动窗口能优雅解决子串/子数组问题，避免每次重新求和。

## 逐字拆解（对应 `02-two-pointers-sliding-window.java`）

### 对撞双指针：有序两数之和
```java
int lo = 0, hi = sorted.length - 1;
while (lo < hi) {
    int sum = sorted[lo] + sorted[hi];
    if (sum == target) return ...;
    else if (sum < target) lo++;   // 和太小，需要更大的数 → 左指针右移
    else hi--;                     // 和太大，需要更小的数 → 右指针左移
}
```
> 前提：数组已排序。每次排除一个不可能的组合。

### 快慢双指针：有序原地去重
```java
int slow = 0;                                  // slow: 已确定的唯一段末尾
for (int fast = 1; fast < sorted.length; fast++) {
    if (sorted[fast] != sorted[slow]) {        // 遇到新值
        slow++;
        sorted[slow] = sorted[fast];           // 搬到 slow 位置
    }
}
return slow + 1;                               // 新长度
```

### 固定窗口：长度 k 最大子数组和
```java
for (int i = 0; i < k; i++) win += a[i];       // 第一个窗口
int max = win;
for (int i = k; i < a.length; i++) {
    win += a[i] - a[i - k];                    // 右进左出，O(1) 更新
    if (win > max) max = win;
}
```
> 关键：不重新求和，只加减增量。

### 可变窗口：和 ≥ target 的最短子数组
```java
for (int hi = 0; hi < a.length; hi++) {
    sum += a[hi];                              // 扩张右端
    while (sum >= target) {                    // 满足条件就收缩
        minLen = min(minLen, hi - lo + 1);
        sum -= a[lo++];                        // 收缩左端
    }
}
```

## 易错点

- **对撞指针前提是有序**：两数之和若数组无序，先排序或用哈希表。
- **快慢去重别忘 `slow++` 再赋值**：先移位再写，否则覆盖已有值。
- **滑动窗口"右进左出"方向别反**：加的是 `a[i]`（新右端），减的是 `a[i-k]`（旧左端）。
- **可变窗口收缩用 `while` 不是 `if`**：可能要连续收缩多次才能退出条件。
- **空数组/越界**：`removeDupInPlace` 要先判 `length == 0`；窗口 `k > length` 要处理。
