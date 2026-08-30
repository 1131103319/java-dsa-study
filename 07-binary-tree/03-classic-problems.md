# 03 — 二叉树经典问题（深度/翻转/LCA/序列化）

## 比喻

- **最大深度**：像量一棵树有多高——从根到最远叶子的层数。
- **翻转二叉树**：像照镜子——所有节点的左右孩子互换，树变成镜像。
- **最近公共祖先（LCA）**：像族谱中找两个人的"最近共同长辈"——往上追溯到第一个共同的祖先。
- **序列化/反序列化**：像把一棵树"打包成字符串"快递出去，对方收到后再"拆包还原"。树是二维结构，字符串是一维的，序列化就是降维。

## 定义

### 1. 最大深度 / 最小深度

- **最大深度**：从根到**最远**叶子节点的路径上的节点数。
- **最小深度**：从根到**最近**叶子节点的路径上的节点数。

### 2. 翻转二叉树

交换每个节点的左右子树，整棵树变为镜像。

### 3. 最近公共祖先（Lowest Common Ancestor）

给定树中两个节点 p 和 q，LCA 是离 p、q 最近的共同祖先节点（即 p 和 q 都是该节点的后代，且该节点离根最远）。

### 4. 序列化与反序列化

- **序列化**：把树转成字符串（可存储/传输）。
- **反序列化**：从字符串重建出完全相同的树。

## 为什么需要

1. **深度计算**是树的基本度量——平衡性判断、路径问题的基础。
2. **翻转二叉树**考察递归思维——"把大问题分解为同结构子问题"的经典案例。
3. **LCA** 是图论/树论的基础算法——家谱系统、DOM 树查找、路由等场景。
4. **序列化**是树的持久化——网络传输、磁盘存储、深拷贝的基础。

## 逐字拆解

### 1. 最大深度（递归）

```java
static int maxDepth(TreeNode root) {
    if (root == null) return 0;                    // base case: 空树深度0
    return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    //      ^                            ^         ^
    //   当前层    左子树深度 vs 右子深度取大   加1
}
```

**递归语义**：`maxDepth(node)` = 以 node 为根的树的最大深度。当前深度 = 1（自身）+ max(左子树深度, 右子树深度)。

**最小深度陷阱**：

```java
static int minDepth(TreeNode root) {
    if (root == null) return 0;
    if (root.left == null) return 1 + minDepth(root.right);  // 只有右子树
    if (root.right == null) return 1 + minDepth(root.left);  // 只有左子树
    return 1 + Math.min(minDepth(root.left), minDepth(root.right));
}
```

不能直接 `1 + Math.min(左, 右)`——如果某节点只有右子树，左子树深度为 0，但该节点不是叶子，不能算深度 1。必须排除"只有单侧子树"的情况。

### 2. 翻转二叉树

```java
static TreeNode invertTree(TreeNode root) {
    if (root == null) return null;
    TreeNode tmp = root.left;     // 暂存左子树
    root.left = root.right;       // 左 ← 右
    root.right = tmp;             // 右 ← 原左
    invertTree(root.left);        // 递归翻转新左子树
    invertTree(root.right);       // 递归翻转新右子树
    return root;
}
```

翻转后层序从 `[1, 2, 3, 4, 5, 6, 7]` 变为 `[1, 3, 2, 6, 5, 4, 7]`——每个节点的左右子树都互换了。

### 3. 最近公共祖先 LCA

```java
static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
    if (root == null || root == p || root == q) return root;  // 找到p或q, 或空
    TreeNode left = lowestCommonAncestor(root.left, p, q);     // 左子树找
    TreeNode right = lowestCommonAncestor(root.right, p, q);   // 右子树找
    if (left != null && right != null) return root;  // p和q分别在两侧 → root是LCA
    return left != null ? left : right;              // 只在一侧找到 → 该侧结果
}
```

**三种情况**：
- `left != null && right != null`：p 和 q 分别在 root 的左右子树 → root 就是 LCA。
- `left != null`（right == null）：p 和 q 都在左子树 → LCA 在左子树。
- `right != null`（left == null）：p 和 q 都在右子树 → LCA 在右子树。

示例树中：
```
LCA(4, 7) = 2   → 4和7都在2的子树下
LCA(4, 6) = 1   → 4在左子树, 6在右子树, 1是分叉点
LCA(5, 7) = 5   → 7是5的子孙, 5自身就是LCA
```

### 4. 序列化（前序 + null 标记）

```java
static void serializeHelper(TreeNode node, StringBuilder sb) {
    if (node == null) {
        sb.append("#,");         // 空节点用 # 标记
        return;
    }
    sb.append(node.val).append(",");  // 先根
    serializeHelper(node.left, sb);   // 再左
    serializeHelper(node.right, sb);  // 再右
}
```

序列化结果：`1,2,4,#,#,5,7,#,#,#,3,#,6,#,#,`

**为什么需要 `#` 标记？** 因为仅靠前序序列无法确定树的结构——不知道哪些位置是空节点。用 `#` 显式标记空节点，反序列化时就能精确重建。

### 5. 反序列化（前序重建）

```java
static TreeNode deserializeHelper(String[] parts) {
    if (deserIndex >= parts.length || parts[deserIndex].equals("#")) {
        deserIndex++;  // 消费掉 #
        return null;
    }
    TreeNode node = new TreeNode(Integer.parseInt(parts[deserIndex]));
    deserIndex++;
    node.left = deserializeHelper(parts);   // 递归建左子树
    node.right = deserializeHelper(parts);  // 递归建右子树
    return node;
}
```

反序列化与序列化**用同样的前序顺序**消费字符串。全局索引 `deserIndex` 逐个消费 token，遇到 `#` 返回 null，否则创建节点并递归建左右子树。

## 易错点

1. **最小深度用 `Math.min` 不处理单侧子树**：节点只有右子树时，左返回 0，`1 + min(0, 右)` = 1，但该节点不是叶子，最小深度不是 1。必须特判单侧子树。
2. **LCA 的返回值含义**：`left != null` 不一定代表"找到了 LCA"，可能只是"找到了 p 或 q"。只有 `left != null && right != null` 才确定 root 是 LCA。
3. **序列化必须标记空节点**：没有 `#` 标记，前序序列 `1,2,3` 可以对应多种不同的树，无法唯一重建。
4. **反序列化的全局索引**：`deserIndex` 必须是全局/成员变量（或用数组包装），因为递归调用共享同一个索引。局部变量无法跨调用累加。
5. **翻转二叉树的递归顺序**：先交换当前节点的左右子树，再递归翻转。如果先递归再交换，也能工作但语义不同（翻转的是已经翻转过的子树）。
6. **LCA 中 p 或 q 自身是祖先**：当 p 是 q 的祖先时，LCA 就是 p 自身。代码中 `root == p` 的判断处理了这种情况。
