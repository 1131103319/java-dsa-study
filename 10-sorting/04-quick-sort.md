# 04 快速排序 (Quick Sort)

> 配对文件: `04-quick-sort.java`

## 比喻

一群人要按身高排队。你随便指一个人当"标杆"，比他矮的站左边，比他高的站右边。然后对左右两组各重复这个过程，直到每组只剩一个人。每次分组都在缩小问题规模，整个队伍很快就排好了。

## 定义

快速排序采用分治法：选一个 pivot（基准），将数组分为 ≤pivot 和 >pivot 两部分，pivot 放到正确位置，然后递归排序左右两部分。本例使用 Lomuto 分区方案（选最右元素为 pivot）。

- **时间复杂度**: 最好/平均 O(n log n)，最坏 O(n²)（已有序 + 选端点为 pivot）
- **空间复杂度**: O(log n) 递归栈
- **稳定性**: 不稳定（分区时交换可能跨越相等元素）

## 为什么需要

快速排序是实践中最快的通用排序算法之一。它的常数因子小、缓存友好（原地排序）、平均 O(n log n)。Java 的 `Arrays.sort(int[])` 和 C 的 `qsort` 都基于快速排序。理解快速排序是掌握分治思想的关键。

## 逐字拆解

```java
static int partition(int[] a, int lo, int hi) {
    int pivot = a[hi];           // 选最右元素为 pivot
    int i = lo - 1;              // i 指向"≤pivot 区"的末尾
    for (int j = lo; j < hi; j++) {
        if (a[j] <= pivot) {     // 发现一个 ≤pivot 的元素
            i++;                 // 扩大 ≤pivot 区
            swap(a, i, j);       // 把它交换到 ≤pivot 区末尾
        }
    }
    swap(a, i + 1, hi);          // pivot 放到 ≤pivot 区和 >pivot 区之间
    return i + 1;                // 返回 pivot 最终位置
}
```

分区过程图示（pivot=3）：
```
[5, 2, 8, 1, |3]    pivot=3, i=-1
   j=0: 5>3  不动
   j=1: 2≤3  i=0, swap(0,1) → [2, 5, 8, 1, |3]
   j=2: 8>3  不动
   j=3: 1≤3  i=1, swap(1,3) → [2, 1, 8, 5, |3]
   swap(2,4) → [2, 1, 3, 5, 8]   pivot 到位，返回 2
```

关键点拆解：
- `i` 的语义：始终指向 ≤pivot 区的最后一个元素，初始为 lo-1 表示该区为空
- `j` 扫描 [lo, hi-1]，遇到 ≤pivot 的就交换到 ≤pivot 区
- 最后 `swap(i+1, hi)` 把 pivot 放到正确的分界位置
- 比较用 `<=`：≤pivot 的放左边，>pivot 的放右边

## 易错点

1. **最坏情况退化**: 对已有序数组选最右为 pivot，每次只分出一个元素，退化为 O(n²)。解决方案：随机化 pivot 或三数取中
2. **分区返回值错误**: partition 返回的是 pivot 的最终位置，不是分区前的 hi
3. **递归边界**: `if (lo < hi)` 防止单元素/空数组递归，否则栈溢出
4. **Lomuto vs Hoare 分区**: Lomuto 只从左扫描，Hoare 从两端扫描。Hoare 交换次数更少但实现更容易出错
5. **重复元素过多**: Lomuto 方案对大量重复元素效率低（每次只分出一个 pivot），三路分区可解决
