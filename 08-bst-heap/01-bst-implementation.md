# 01 — 二叉搜索树 BST 实现与增删查

## 比喻

把 BST 想象成一个**分诊台**：每个病人来了，护士比较体温——比当前阈值低走左边（轻症区），比阈值高走右边（重症区）。每个分诊台都遵循同一规则：**左边所有人的体温都比我低，右边所有人都比我高**。

这样设计的好处：找一个体温是否在登记册里，不用翻遍整本册子——每次比较直接排除一半，像二分查找一样高效。

但有个致命弱点：如果病人按体温从低到高依次来，每个人都走右边，分诊台就退化成一条长队——查找从 O(log n) 变成 O(n)。这就是 BST 不平衡时的灾难（后续 AVL/红黑树解决此问题）。

## 定义

二叉搜索树（Binary Search Tree）是一种二叉树，满足：

1. **左子树**所有节点值 **<** 根节点值
2. **右子树**所有节点值 **>** 根节点值
3. 左右子树也各自是 BST

### 核心性质

| 操作 | 平均（平衡） | 最坏（退化链表） |
|------|-------------|-----------------|
| 查找 | O(log n) | O(n) |
| 插入 | O(log n) | O(n) |
| 删除 | O(log n) | O(n) |
| 中序遍历 | O(n) → 有序序列 | O(n) → 有序序列 |

> **关键性质**：BST 的中序遍历一定得到升序序列。这是验证 BST 正确性的最简方法。

## 为什么需要

1. **有序动态集合**：既要保持有序（支持范围查询），又要支持动态增删——数组排序后增删 O(n)，BST 增删 O(log n)。
2. **范围查询天然支持**：利用 BST 的有序性，可以高效查找 `[low, high]` 区间内所有元素。
3. **是平衡树的基础**：AVL 树、红黑树都是 BST 的自平衡变体，理解 BST 才能理解平衡树的旋转。
4. **数据库索引的骨架**：B 树/B+ 树是 BST 的多路推广，数据库索引的核心结构。

## 逐字拆解

### 1. 插入

```java
Node insertHelper(Node node, int val) {
    if (node == null) return new Node(val);   // 空位 → 创建新节点
    if (val < node.val) {
        node.left = insertHelper(node.left, val);   // 比根小 → 左子树
    } else if (val > node.val) {
        node.right = insertHelper(node.right, val); // 比根大 → 右子树
    }
    // val == node.val → 不插入 (去重)
    return node;
}
```

**递归语义**：在以 `node` 为根的 BST 中插入 `val`，返回插入后的子树根。新节点总是成为叶子节点（插入到空位）。

插入 `{50, 30, 70, 20, 40, 60, 80, 10, 25, 35}` 后中序遍历：
```
[10, 20, 25, 30, 35, 40, 50, 60, 70, 80]  ← 升序!
```

### 2. 查找

```java
boolean searchHelper(Node node, int val) {
    if (node == null) return false;        // 走到空 → 不存在
    if (val == node.val) return true;      // 找到
    return val < node.val
        ? searchHelper(node.left, val)     // 比根小 → 左找
        : searchHelper(node.right, val);   // 比根大 → 右找
}
```

每次比较排除一棵子树，类似二分查找。

### 3. 删除（三种情况）—— 最复杂

```java
Node deleteHelper(Node node, int val) {
    if (node == null) return null;
    if (val < node.val) {
        node.left = deleteHelper(node.left, val);
    } else if (val > node.val) {
        node.right = deleteHelper(node.right, val);
    } else {
        // 找到目标节点
        // 情况1: 叶子节点 → 直接删除
        if (node.left == null && node.right == null) return null;
        // 情况2: 只有一个子节点 → 用子节点替换
        if (node.left == null) return node.right;
        if (node.right == null) return node.left;
        // 情况3: 有两个子节点 → 用右子树最小值替换
        Node minNode = findMin(node.right);
        node.val = minNode.val;                              // 值替换
        node.right = deleteHelper(node.right, minNode.val);  // 删右子树最小值
    }
    return node;
}
```

**三种情况详解**：

| 情况 | 条件 | 处理 | 示例 |
|------|------|------|------|
| 1 | 叶子（无子节点） | 直接删除，返回 null | 删 10 → `[20, 25, ...]` |
| 2 | 只有一个子节点 | 用子节点替换被删节点 | 删 20（只有右子25）→ 25 替上 |
| 3 | 有两个子节点 | 找右子树最小值替换值，再删右子树最小值 | 删 30 → 35 替上 |

**为什么情况3用右子树最小值？** 右子树最小值 > 左子树所有值，且 < 右子树其他值，替换后 BST 性质保持。也可用左子树最大值，效果相同。

**删除演示**：
```
删10(叶子):     [20, 25, 30, 35, 40, 50, 60, 70, 80]
删20(单子):     [25, 30, 35, 40, 50, 60, 70, 80]
删30(双子):     [25, 35, 40, 50, 60, 70, 80]      ← 35替换30
删50(根,双子):  [25, 35, 40, 60, 70, 80]          ← 60替换50
```

### 4. 范围查询

```java
void rangeHelper(Node node, int low, int high, List<Integer> res) {
    if (node == null) return;
    if (node.val > low) rangeHelper(node.left, low, high, res);    // 左子树可能满足
    if (node.val >= low && node.val <= high) res.add(node.val);    // 当前满足
    if (node.val < high) rangeHelper(node.right, low, high, res);  // 右子树可能满足
}
```

利用 BST 有序性剪枝：当前值 ≤ low 时不需要遍历左子树（左边更小，全不满足）；当前值 ≥ high 时不需要遍历右子树。

```
范围[25,60]: [25, 30, 35, 40, 50, 60]
```

## 易错点

1. **插入去重逻辑**：`val == node.val` 时不插入（直接 return node），否则会出现重复节点破坏 BST 性质。如需允许重复，可改为 `val <= node.val` 放左子树。
2. **删除情况3的值替换 vs 节点替换**：这里是值替换（`node.val = minNode.val`），不是节点替换。替换后再递归删除右子树中的最小值节点。
3. **删除后忘记 return node**：所有分支最终都要 `return node`（除了返回 null 的情况），否则树结构断裂。
4. **findMin 从右子树找**：情况3必须找**右子树**的最小值（或左子树最大值），不能找整棵树的最小值。
5. **BST 退化为链表**：顺序插入 1,2,3,...,n 会形成右斜链表，查找/插入/删除全变 O(n)。这是未平衡 BST 的最大弱点。
6. **范围查询的剪枝条件**：`node.val > low` 才查左子树（左子树可能 > low）；`node.val < high` 才查右子树。等号边界要仔细。
