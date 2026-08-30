# 02 — 递归与非递归遍历（栈模拟）

## 比喻

递归遍历像**自动扶梯**：你站上去，扶梯自动把你送到每一层，到了底自动送回来。你不需要操心"怎么回来"，系统帮你管。

非递归遍历像**爬楼梯**：你得自己记住"爬到哪了""还要去哪"。栈就是你的备忘录——每爬一层就记一笔，回来时翻备忘录就知道下一步。

本质上，**递归就是隐式地用了系统调用栈**。非递归遍历只是把这个隐式栈变成显式栈，自己手动管理。两者等价，但非递归省去了函数调用的开销，也不会栈溢出。

## 定义

| 方式 | 机制 | 空间 | 优势 | 劣势 |
|------|------|------|------|------|
| **递归** | 系统调用栈 | O(h) | 代码简洁 | 深度过大 StackOverflow |
| **非递归** | 显式栈 | O(h) | 无栈溢出风险 | 代码复杂，后序尤甚 |

> h = 树高。平衡树 h = O(log n)，退化链表 h = O(n)。

### 非递归遍历核心思路

- **前序**：栈中先压右再压左，出栈即访问。
- **中序**：一路向左压栈到底，弹出即访问，再转向右子树。
- **后序**：最复杂——需要标记"子树是否已处理"，或用双栈法取巧。

## 为什么需要

1. **避免栈溢出**：递归深度 = 树高，链表型树深度可达数万，递归必溢出。非递归用堆上的栈，无此限制。
2. **理解递归本质**：手写非递归遍历能深刻理解"递归 = 栈 + 状态"的本质。
3. **面试高频**：非递归中序、后序遍历是经典面试题，考察对栈的掌控。
4. **控制精细度**：非递归可以随时暂停、恢复、插入操作，递归做不到。

## 逐字拆解

### 1. 非递归前序遍历（最简单）

```java
static List<Integer> preOrderIter(TreeNode root) {
    List<Integer> res = new ArrayList<>();
    if (root == null) return res;
    Deque<TreeNode> stack = new ArrayDeque<>();
    stack.push(root);
    while (!stack.isEmpty()) {
        TreeNode node = stack.pop();   // 出栈即访问
        res.add(node.val);
        if (node.right != null) stack.push(node.right); // 先压右
        if (node.left != null) stack.push(node.left);   // 再压左
    }
    return res;
}
```

**为什么先压右再压左？** 因为栈是后进先出（LIFO）。我们希望左子树先被访问，所以左子树要后压（在栈顶），右子树先压（在栈底）。

### 2. 非递归中序遍历

```java
static List<Integer> inOrderIter(TreeNode root) {
    List<Integer> res = new ArrayList<>();
    Deque<TreeNode> stack = new ArrayDeque<>();
    TreeNode cur = root;
    while (cur != null || !stack.isEmpty()) {
        while (cur != null) {         // 一路向左压栈
            stack.push(cur);
            cur = cur.left;
        }
        cur = stack.pop();            // 弹出 = 访问
        res.add(cur.val);
        cur = cur.right;              // 转向右子树
    }
    return res;
}
```

**核心模式**：`while (cur != null || !stack.isEmpty())`。这个循环条件包含两种状态：
- `cur != null`：还有节点要向左压栈
- `!stack.isEmpty()`：栈中还有节点待弹出

弹出节点后 `cur = cur.right`——如果右子树为空，cur=null，下次循环直接弹栈（回到祖先）；如果非空，继续向左压栈。

### 3. 非递归后序遍历——标记法

```java
static List<Integer> postOrderIter(TreeNode root) {
    List<Integer> res = new ArrayList<>();
    Deque<Object[]> stack = new ArrayDeque<>();
    stack.push(new Object[]{root, false});  // {节点, 是否已访问子树}
    while (!stack.isEmpty()) {
        Object[] top = stack.pop();
        TreeNode node = (TreeNode) top[0];
        boolean visited = (Boolean) top[1];
        if (visited) {
            res.add(node.val);             // 子树已处理, 现在访问自己
        } else {
            stack.push(new Object[]{node, true});  // 重新入栈, 标记为已处理
            if (node.right != null) stack.push(new Object[]{node.right, false});
            if (node.left != null) stack.push(new Object[]{node.left, false});
        }
    }
    return res;
}
```

**为什么后序最复杂？** 前序和中序在弹出时就能访问，但后序需要在**子树全部处理完后**才访问自己。所以弹出后不能立即访问，需要先处理子树，处理完再回来访问。标记法用一个 `visited` 标记区分"第一次弹出（要处理子树）"和"第二次弹出（子树已处理，可访问）"。

### 4. 非递归后序遍历——双栈法（取巧）

```java
static List<Integer> postOrderIterDoubleStack(TreeNode root) {
    List<Integer> res = new ArrayList<>();
    Deque<TreeNode> stack = new ArrayDeque<>();
    stack.push(root);
    while (!stack.isEmpty()) {
        TreeNode node = stack.pop();
        res.add(node.val);
        if (node.left != null) stack.push(node.left);   // 先压左
        if (node.right != null) stack.push(node.right);  // 再压右
    }
    Collections.reverse(res);  // 反转
    return res;
}
```

**原理**：后序 = 左→右→根。如果我们做"根→右→左"（修改版前序），再反转结果，就得到"左→右→根"。这比标记法简洁得多，但多了一次 O(n) 反转。

### 5. 递归 vs 非递归对比结果

对同一棵树，所有方法结果完全一致：

```
前序-递归:     [1, 2, 4, 5, 7, 3, 6]
前序-非递归:   [1, 2, 4, 5, 7, 3, 6]
前序一致: true

中序-递归:     [4, 2, 7, 5, 1, 3, 6]
中序-非递归:   [4, 2, 7, 5, 1, 3, 6]
中序一致: true

后序-递归:       [4, 7, 5, 2, 6, 3, 1]
后序-非递归(标记法): [4, 7, 5, 2, 6, 3, 1]
后序-非递归(双栈法): [4, 7, 5, 2, 6, 3, 1]
后序一致: true
```

## 易错点

1. **前序非递归压栈顺序**：必须先压右、再压左（LIFO 特性），写反了就变成"根→右→左"。
2. **中序非递归的循环条件**：`cur != null || !stack.isEmpty()` 两个条件缺一不可。只有 `!stack.isEmpty()` 会在右子树非空时漏处理；只有 `cur != null` 会在左子树到底后卡住。
3. **后序标记法的入栈顺序**：自身（标记 true）→右→左，因为后序是左→右→根，栈的 LIFO 要求根最后出，所以根先入。
4. **双栈法忘记反转**：双栈法产生的是"根→右→左"，必须 `Collections.reverse()` 才是后序。
5. **ArrayDeque 不允许 push null**：与 LinkedList 不同，ArrayDeque 的 push/offer 不接受 null 元素，所以非递归遍历中要先判空再 push。
6. **混淆栈和队列**：前/中/后序非递归用**栈**（LIFO），层序遍历用**队列**（FIFO）。用反了遍历顺序完全错。
