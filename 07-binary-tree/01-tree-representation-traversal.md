# 01 — 二叉树表示与前/中/后/层序遍历

## 比喻

把二叉树想象成一棵**倒挂的家谱**：最上面的祖先是根（root），每个人最多有两个孩子（左孩子、右孩子）。没有孩子的就是叶子（leaf），相当于家谱的最末代。

遍历二叉树，就是**按照某种顺序"点名"每个节点**：

- **前序遍历**：像老板巡视，到了自己先签到，再去看左部门，再看右部门（根→左→右）。
- **中序遍历**：像把书架上的书按位置取下来，先看左边的，再看自己，再看右边的（左→根→右）。
- **后序遍历**：像打扫卫生，先扫完左边房间，再扫完右边房间，最后关自己这间的灯（左→右→根）。
- **层序遍历**：像电梯一层层走，每层从左到右逐个点名（BFS 广度优先）。

## 定义

二叉树（Binary Tree）是每个节点最多有两个子节点（左、右）的树形结构。

### 节点表示

```java
static class TreeNode {
    int val;
    TreeNode left;   // 左子节点
    TreeNode right;  // 右子节点
    TreeNode(int val) { this.val = val; }
}
```

### 四种遍历

| 遍历方式 | 访问顺序 | 助记 | 用途 |
|---------|---------|------|------|
| **前序** | 根 → 左 → 右 | 根在前 | 拷贝树、序列化 |
| **中序** | 左 → 根 → 右 | 根在中 | BST 得到有序序列 |
| **后序** | 左 → 右 → 根 | 根在后 | 释放树、计算目录大小 |
| **层序** | 逐层从左到右 | BFS | 最短路径、按层处理 |

### 层序构建树

用 `null` 表示空节点，按层序数组构建二叉树。例如 `{1, 2, 3, 4, 5, null, 6}` 表示：

```
         1
        / \
       2   3
      / \   \
     4   5   6
```

## 为什么需要

1. **树是天然的层次结构**：文件系统、DOM 树、组织架构、语法树——现实世界大量数据是树形的。
2. **遍历是树操作的基础**：查找、插入、删除、序列化，几乎所有树操作都依赖遍历。
3. **中序遍历 + BST = 有序序列**：这是二叉搜索树（BST）高效查找的基础。
4. **层序遍历 = BFS**：用于最短路径、最小深度、按层聚合等问题。

## 逐字拆解

### 1. 递归遍历三连

```java
// 前序: 先自己, 再左, 再右
static void preOrder(TreeNode root, List<Integer> result) {
    if (root == null) return;       // base case: 空节点返回
    result.add(root.val);           // ① 根
    preOrder(root.left, result);    // ② 左
    preOrder(root.right, result);   // ③ 右
}

// 中序: 先左, 再自己, 再右
static void inOrder(TreeNode root, List<Integer> result) {
    if (root == null) return;
    inOrder(root.left, result);     // ① 左
    result.add(root.val);           // ② 根
    inOrder(root.right, result);    // ③ 右
}

// 后序: 先左, 再右, 再自己
static void postOrder(TreeNode root, List<Integer> result) {
    if (root == null) return;
    postOrder(root.left, result);   // ① 左
    postOrder(root.right, result);  // ② 右
    result.add(root.val);           // ③ 根
}
```

三种遍历的递归结构完全相同，唯一区别是 `result.add(root.val)` 的位置——在前、在中、在后。这决定了"根"被访问的时机。

### 2. 示例树与遍历结果

```
         1
        / \
       2   3
      / \   \
     4   5   6
        /
       7
```

| 遍历 | 结果 | 推导 |
|------|------|------|
| 前序 | `[1, 2, 4, 5, 7, 3, 6]` | 1→(2→4→5→7)→(3→6) |
| 中序 | `[4, 2, 7, 5, 1, 3, 6]` | (4→2→7→5)→1→(3→6) |
| 后序 | `[4, 7, 5, 2, 6, 3, 1]` | (4→7→5→2)→(6→3)→1 |
| 层序 | `[1, 2, 3, 4, 5, 6, 7]` | 第1层→第2层→第3层→第4层 |

**关键洞察**：前序的第一个元素是根，后序的最后一个元素是根，中序中根的左边是左子树、右边是右子树。这就是"前序+中序"或"后序+中序"重建二叉树的原理。

### 3. 层序遍历（BFS 队列）

```java
static List<Integer> levelOrder(TreeNode root) {
    List<Integer> result = new ArrayList<>();
    if (root == null) return result;
    Queue<TreeNode> queue = new LinkedList<>();
    queue.offer(root);                    // 根入队
    while (!queue.isEmpty()) {
        TreeNode node = queue.poll();     // 出队即访问
        result.add(node.val);
        if (node.left != null) queue.offer(node.left);   // 左孩子入队
        if (node.right != null) queue.offer(node.right); // 右孩子入队
    }
    return result;
}
```

层序遍历的核心是**队列**：先进先出保证同一层的节点按从左到右顺序处理。

### 4. 层序遍历按层分组

```java
static List<List<Integer>> levelOrderGrouped(TreeNode root) {
    List<List<Integer>> result = new ArrayList<>();
    Queue<TreeNode> queue = new LinkedList<>();
    queue.offer(root);
    while (!queue.isEmpty()) {
        int size = queue.size();          // 关键: 记录当前层节点数
        List<Integer> level = new ArrayList<>();
        for (int i = 0; i < size; i++) {  // 只处理当前层
            TreeNode node = queue.poll();
            level.add(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
```

`int size = queue.size()` 这行是关键：在内层循环开始前快照当前层的节点数，确保只弹出当前层的节点，新加入的下一层节点不会在本轮处理。

## 易错点

1. **混淆前/中/后序的"前中后"指的是根的位置**：不是"第一个访问的节点"。前序=根在前，中序=根在中，后序=根在后。
2. **层序遍历忘记分层**：简单层序用一个队列即可；按层分组必须在循环开始前记录 `queue.size()`，否则下一层节点混入当前层。
3. **空树判断遗漏**：`if (root == null) return` 是所有递归遍历的 base case，漏掉会 NullPointerException。
4. **构建树时 null 处理**：层序数组中 `null` 代表空节点，构建时要跳过其子节点入队，否则索引错乱。
5. **左右子树顺序**：前/中/后序都是先左后右，层序也是先左后右入队。如果题目要求反序，需显式调整。
6. **中序遍历 BST 才有序**：普通二叉树中序遍历不一定有序，只有 BST 的中序才是升序序列。
