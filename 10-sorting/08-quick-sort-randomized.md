# 08 随机化快速排序 (Randomized Quick Sort)

> 配对文件: `08-quick-sort-randomized.java`

## 比喻

老师上课随机点名当小助手。因为每次都随机选人，没有人能预测谁会被选中，所以不存在"总是选到最高/最矮"的极端情况。同理，随机选 pivot 让攻击者无法构造最坏输入。

## 定义

随机化快速排序在分区前从 `[lo, hi]` 中随机选一个元素与最右元素交换，再以最右为 pivot 进行标准 Lomuto 分区。随机化不改变算法的平均复杂度，但使最坏情况发生的概率极低（对随机输入，期望 O(n log n)）。

- **时间复杂度**: 期望 O(n log n)，最坏 O(n²)（概率极低）
- **空间复杂度**: O(log n) 递归栈
- **稳定性**: 不稳定

## 为什么需要

标准快速排序选固定位置（如最右）为 pivot，对已有序/逆序数组退化为 O(n²)。更严重的是，攻击者可以构造恶意输入使排序性能崩溃（如对在线服务的排序请求注入有序数据）。随机化 pivot 消除了这种可预测性，使快速排序在任何输入下都有期望 O(n log n) 的性能保证。

## 逐字拆解

```java
static void quickSort(int[] a, int lo, int hi) {
    if (lo < hi) {
        // 随机选 pivot：在 [lo, hi] 中随机取一个下标与 hi 交换
        int randIdx = lo + rng.nextInt(hi - lo + 1);
        swap(a, randIdx, hi);        // 随机元素放到 hi 位置

        int p = partition(a, lo, hi); // 标准 Lomuto 分区
        quickSort(a, lo, p - 1);
        quickSort(a, p + 1, hi);
    }
}
```

关键点拆解：
- `rng.nextInt(hi - lo + 1)` 生成 `[0, hi-lo]` 的随机数，加上 `lo` 得到 `[lo, hi]` 的随机下标
- 交换后 `a[hi]` 就是随机选中的 pivot，后续分区逻辑与标准快排完全一致
- 固定种子 `new Random(42)` 保证可复现性（教学/调试需要确定性输出）
- 随机化不改变 partition 的逻辑，只是在分区前做一次随机交换

## 易错点

1. **nextInt 的范围**: `rng.nextInt(hi - lo + 1)` 生成 `[0, hi-lo]`，不是 `[0, hi-lo+1]`。必须 +1 才能覆盖 hi
2. **种子的影响**: 生产环境不要固定种子，但教学/测试中固定种子保证输出确定性
3. **随机化不改变最坏复杂度**: 理论最坏仍是 O(n²)，只是概率极低。需要严格 O(n log n) 应用归并/堆排序
4. **与三数取中的对比**: 三数取中（median-of-three）是另一种避免最坏情况的方法，但随机化更通用、更难被攻击
5. **Random 的线程安全**: `java.util.Random` 线程安全但性能一般，高并发场景用 `ThreadLocalRandom`
