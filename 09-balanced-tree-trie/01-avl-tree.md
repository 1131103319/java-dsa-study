# 01 — AVL 树原理与实现

## 比喻

普通 BST 像**不限制体型的跷跷板**——如果一边的人越来越重（顺序插入），跷跷板就彻底倾斜，变成一条斜线，查找效率从 O(log n) 退化到 O(n)。

AVL 树像**自带平衡器的跷跷板**：每次有人坐上去，系统立刻检测——如果两端高度差超过 1，就自动"旋转"调整，让跷跷板重新水平。这个自动调整就是**旋转操作**。

旋转像**提拔中层干部**：当左子树太高时，把左子树的根"提"上来当新根，原来的根降为右子树。一升一降，高度差消除，BST 性质不变。

## 定义

AVL 树是最早的自平衡二叉搜索树（1962 年，Adelson-Velsky 和 Landis），满足：

1. 本身是 BST（左 < 根 < 右）
2. **任意节点的左右子树高度差（平衡因子）的绝对值 ≤ 1**

### 平衡因子

```
balanceFactor(node) = height(node.left) - height(node.right)
```

| 平衡因子 | 含义 |
|---------|------|
| -1, 0, 1 | 平衡（合法） |
| > 1 | 左子树过高（需右旋） |
| < -1 | 右子树过高（需左旋） |

### 四种失衡情况

| 失衡类型 | 条件 | 修复 |
|---------|------|------|
| **LL** | 左子高 + 新值在左子的左子 | 一次右旋 |
| **RR** | 右子高 + 新值在右子的右子 | 一次左旋 |
| **LR** | 左子高 + 新值在左子的右子 | 先左旋左子，再右旋自身 |
| **RL** | 右子高 + 新值在右子的左子 | 先右旋右子，再左旋自身 |

### 复杂度

| 操作 | 时间 | 空间 |
|------|------|------|
| 查找 | O(log n) | O(1) |
| 插入 | O(log n) | O(1) |
| 删除 | O(log n) | O(1) |

AVL 树高度严格 ≤ 1.44 log₂(n+2)，保证所有操作 O(log n)。

## 为什么需要

1. **解决 BST 退化**：顺序插入 1,2,...,n 到普通 BST 变成链表 O(n)；AVL 树自动旋转保持平衡 O(log n)。
2. **严格平衡**：AVL 是平衡最严格的树（高度差 ≤ 1），查找性能最优，适合**查找密集型**场景。
3. **旋转是平衡树的通用工具**：理解 AVL 的旋转是理解红黑树、B 树等更复杂平衡结构的基础。
4. **数据库/索引**：虽然实际系统多用 B+ 树，但 AVL 的自平衡思想是一切平衡树的根基。

## 逐字拆解

### 1. 右旋（处理 LL）

```
       y              x
      / \            / \
     x   T3  →     T1   y
    / \                 / \
   T1  T2             T2  T3
```

```java
Node rotateRight(Node y) {
    Node x = y.left;
    Node T2 = x.right;
    x.right = y;      // x 升为新根
    y.left = T2;      // y 的左子变成 T2
    updateHeight(y);  // 先更新下层 y
    updateHeight(x);  // 再更新上层 x
    return x;
}
```

**关键**：T2（x 的原右子）变成 y 的左子。因为 T2 的值在 x 和 y 之间（x < T2 < y），挂到 y 的左侧保持 BST 性质。

### 2. 左旋（处理 RR）

```
     x                  y
    / \                / \
   T1  y      →       x   T3
      / \            / \
     T2  T3         T1  T2
```

```java
Node rotateLeft(Node x) {
    Node y = x.right;
    Node T2 = y.left;
    y.left = x;       // y 升为新根
    x.right = T2;     // x 的右子变成 T2
    updateHeight(x);
    updateHeight(y);
    return y;
}
```

左旋是右旋的镜像。

### 3. 插入 + 四种情况判断

```java
Node insert(Node node, int val) {
    if (node == null) return new Node(val);
    if (val < node.val) node.left = insert(node.left, val);
    else if (val > node.val) node.right = insert(node.right, val);
    else return node;

    updateHeight(node);           // 更新高度
    int bf = balanceFactor(node); // 计算平衡因子

    // LL: bf > 1 (左高) + val 插在左子的左子
    if (bf > 1 && val < node.left.val) return rotateRight(node);
    // RR: bf < -1 (右高) + val 插在右子的右子
    if (bf < -1 && val > node.right.val) return rotateLeft(node);
    // LR: bf > 1 (左高) + val 插在左子的右子
    if (bf > 1 && val > node.left.val) {
        node.left = rotateLeft(node.left);  // 先左旋左子
        return rotateRight(node);            // 再右旋自身
    }
    // RL: bf < -1 (右高) + val 插在右子的左子
    if (bf < -1 && val < node.right.val) {
        node.right = rotateRight(node.right); // 先右旋右子
        return rotateLeft(node);              // 再左旋自身
    }
    return node;
}
```

**判断 LL/LR 的关键**：`bf > 1` 说明左子树高，然后看 `val` 与 `node.left.val` 的关系——`val < node.left.val` 说明插入在左子的左子（LL），`val > node.left.val` 说明在左子的右子（LR）。

### 4. 四种旋转演示

插入三个节点，观察旋转：

| 插入顺序 | 失衡类型 | 旋转 | 结果根 | 层序(BF) |
|---------|---------|------|--------|---------|
| 30,20,10 | LL | 右旋 | 20 | 20[0] 10[0] 30[0] |
| 10,20,30 | RR | 左旋 | 20 | 20[0] 10[0] 30[0] |
| 30,10,20 | LR | 左旋+右旋 | 20 | 20[0] 10[0] 30[0] |
| 10,30,20 | RL | 右旋+左旋 | 20 | 20[0] 10[0] 30[0] |

四种情况最终都得到以 20 为根的平衡树——殊途同归。

### 5. 顺序插入 1~7

BST 会退化成右斜链表（高度 7），AVL 保持完美平衡：

```
AVL 结果 (高度3, 所有BF=0):
        4
       / \
      2   6
     / \ / \
    1  3 5  7
```

### 6. 删除 + 重新平衡

删除与 BST 删除相同（三情况），但删除后需要**自底向上**检查平衡因子并旋转。删除时的方向判断用子树的平衡因子（而非插入值），因为删除没有"新值"可参考。

```
删除根4后:
        5
       / \
      2   6
     / \   \
    1  3    7
层序(BF): 5[0] 2[0] 6[-1] 1[0] 3[0] 7[0]  ← 仍然平衡
```

## 易错点

1. **更新高度的顺序**：旋转后先更新下层节点（y/x 的子），再更新上层节点。顺序反了会用旧高度计算，导致 BF 错误。
2. **LR/RL 需要两次旋转**：LR 不是一次右旋能解决的——先左旋左子树把"折线"变成"直线"（变成 LL），再右旋自身。RL 同理。
3. **删除时方向判断不同**：插入时用 `val` 与 `node.left.val` 比较判断 LL/LR；删除时没有新值，必须用 `balanceFactor(node.left)` 的正负判断方向。
4. **平衡因子计算含 null**：`height(null) = 0`，叶子节点 BF = 0 - 0 = 0。忘记处理 null 会 NullPointerException 或计算错误。
5. **新节点高度初始化为 1**：`new Node(val)` 时 `height = 1`（不是 0），因为叶子节点高度定义为 1。
6. **AVL 删除可能触发多次旋转**：删除后可能一路向上都有失衡，需要循环修复（不像插入只需一次修复）。删除的最坏旋转次数 O(log n)。
