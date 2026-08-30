# 02 二分查找：左边界与右边界 (Leftmost / Rightmost)

> 配对文件: `02-binary-search-left-right-bound.java`

## 比喻

字典里找"张"姓的词条。标准二分找到一个"张"就停了，但你想知道第一个"张"在哪页、最后一个"张"在哪页（一共多少个"张"）。左边界二分找到目标后不停，继续向左搜；右边界二分找到目标后继续向右搜。

## 定义

**左边界查找**：在有序数组中找第一个等于 key 的位置（等价于第一个 ≥ key 的位置）。**右边界查找**：找最后一个等于 key 的位置（等价于最后一个 ≤ key 的位置）。

- **时间复杂度**: O(log n)
- **空间复杂度**: O(1)

## 为什么需要

标准二分只回答"是否存在"，边界查找回答"在哪一段"。应用场景：(1) 统计某值出现次数 = 右边界 - 左边界 + 1；(2) Range 查询（找值在 [a, b] 范围内的所有元素）；(3) 插入位置确定（`bisect_left`/`bisect_right`）；(4) 数据库索引的范围扫描。

## 逐字拆解

### 左边界

```java
static int leftBound(int[] a, int key) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] >= key) hi = mid - 1;  // 关键：≥ 时也向左收缩
        else lo = mid + 1;
    }
    // lo 是第一个 >= key 的位置
    if (lo < a.length && a[lo] == key) return lo;
    return -1;
}
```

### 右边界

```java
static int rightBound(int[] a, int key) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] <= key) lo = mid + 1;  // 关键：≤ 时也向右收缩
        else hi = mid - 1;
    }
    // hi 是最后一个 <= key 的位置
    if (hi >= 0 && a[hi] == key) return hi;
    return -1;
}
```

以 `[1, 2, 2, 2, 3, 4, 5]` 查找 2 为例：

```
左边界:
  lo=0 hi=6 mid=3 a[3]=2 >= 2 → hi=2
  lo=0 hi=2 mid=1 a[1]=2 >= 2 → hi=0
  lo=0 hi=0 mid=0 a[0]=1 < 2  → lo=1
  lo=1 > hi=0 → 循环结束
  lo=1, a[1]=2 → 返回 1 (第一个 2)

右边界:
  lo=0 hi=6 mid=3 a[3]=2 <= 2 → lo=4
  lo=4 hi=6 mid=5 a[5]=4 > 2  → hi=4
  lo=4 hi=4 mid=4 a[4]=3 > 2  → hi=3
  lo=4 > hi=3 → 循环结束
  hi=3, a[3]=2 → 返回 3 (最后一个 2)
```

关键点拆解：
- 左边界用 `a[mid] >= key` 向左收缩：即使 `a[mid] == key` 也不停，继续找更左的
- 右边界用 `a[mid] <= key` 向右收缩：即使 `a[mid] == key` 也不停，继续找更右的
- 循环结束后 `lo` 指向第一个 ≥ key 的位置，`hi` 指向最后一个 ≤ key 的位置
- 需要额外检查 `lo`/`hi` 位置的值是否真的等于 key（key 可能不存在）

## 易错点

1. **比较符号**: 左边界用 `>=`（大于等于时向左），右边界用 `<=`（小于等于时向右）。弄反会退化为标准二分
2. **返回值检查**: 循环结束后 `lo`（左边界）或 `hi`（右边界）指向的位置不一定等于 key，必须验证
3. **越界检查**: `lo` 可能等于 `a.length`（key 比所有元素大），`hi` 可能等于 -1（key 比所有元素小）
4. **循环条件和更新**: 与标准二分相同的 `lo <= hi` 和 `mid ± 1`，但比较条件不同
5. **出现次数计算**: `count = rightBound - leftBound + 1`，前提是 key 存在（两个边界都非 -1）
