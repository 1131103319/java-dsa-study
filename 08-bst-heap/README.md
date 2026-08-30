# 第八章：二叉搜索树与堆

本章从 BST 的增删查出发，到二叉堆的数组实现与堆排序，再到优先队列与 Top-K 问题的流式处理。

## 目录

| 序号 | 主题 | 文件 | 核心内容 |
|------|------|------|---------|
| 01 | 二叉搜索树 BST 实现与增删查 | `01-bst-implementation.java` + `.md` | BST 插入/查找/删除(三情况)/范围查询、中序验证有序性 |
| 02 | 二叉堆实现与堆排序 | `02-binary-heap-heapsort.java` + `.md` | 最大堆(数组表示)、上浮/下沉、建堆O(n)、堆排序O(n log n)原地 |
| 03 | 优先队列与 Top-K 问题 | `03-priority-queue-topk.java` + `.md` | 最小堆优先队列、Top-K(找大用小堆)、Bottom-K、流式维护 |

## 知识脉络

```
BST 与堆
  ├── 二叉搜索树 (BST)
  │     ├── 性质: 左<根<右, 中序有序
  │     ├── 插入/查找: O(log n) 平均
  │     ├── 删除三情况: 叶子/单子/双子(右子树最小值替换)
  │     ├── 范围查询: 利用有序性剪枝
  │     └── 弱点: 顺序插入退化链表 O(n) → 需平衡树(下章)
  │
  ├── 二叉堆 (数组存储的完全二叉树)
  │     ├── 最大堆/最小堆
  │     ├── 上浮(siftUp): 插入时, O(log n)
  │     ├── 下沉(siftDown): 删除堆顶时, O(log n)
  │     ├── 建堆: 从 n/2-1 开始逐个下沉, O(n)
  │     └── 堆排序: 建堆 + 逐个提取最大值, O(n log n) 原地
  │
  └── 优先队列 & Top-K
        ├── 优先队列: 堆的封装, offer/poll/peek
        ├── Top-K: 找大用小堆(堆顶=门槛), O(n log K)
        ├── Bottom-K: 找小用大堆
        └── 流式处理: 实时维护大小K的堆
```

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-bst-implementation.java && java -cp /tmp/jchk BstImplementation
javac -d /tmp/jchk 02-binary-heap-heapsort.java && java -cp /tmp/jchk BinaryHeapHeapSort
javac -d /tmp/jchk 03-priority-queue-topk.java && java -cp /tmp/jchk PriorityQueueTopK
```

## 核心要点

1. **BST 中序有序**：中序遍历 BST 一定得到升序序列，这是验证 BST 正确性的最简方法。
2. **BST 删除三情况**：叶子直接删；单子用子替换；双子用右子树最小值替换值再删。
3. **堆用数组存储**：完全二叉树 + 数组 = 无指针、缓存友好，下标运算定位父子关系。
4. **建堆 O(n)**：从最后一个非叶子节点 `n/2-1` 开始逐个下沉，总代价 O(n)，不是 O(n log n)。
5. **堆排序稳定 O(n log n)**：无最坏退化（不像快排 O(n²)），但非稳定排序。
6. **Top-K 口诀**：找大用小堆，找小用大堆。堆顶是门槛，比门槛优才替换。时间 O(n log K)，空间 O(K)。
