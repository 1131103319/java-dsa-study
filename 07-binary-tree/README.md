# 第七章：二叉树

本章从二叉树的表示与四种遍历出发，深入递归与非递归遍历的栈模拟原理，再到深度/翻转/LCA/序列化等经典问题。

## 目录

| 序号 | 主题 | 文件 | 核心内容 |
|------|------|------|---------|
| 01 | 二叉树表示与前/中/后/层序遍历 | `01-tree-representation-traversal.java` + `.md` | 节点定义、层序构建、前/中/后序递归遍历、层序遍历(队列)、按层分组 |
| 02 | 递归与非递归遍历(栈模拟) | `02-recursive-nonrecursive-traversal.java` + `.md` | 前序(栈)、中序(一路向左)、后序(标记法+双栈法)、递归与非递归对比验证 |
| 03 | 二叉树经典问题 | `03-classic-problems.java` + `.md` | 最大/最小深度、翻转二叉树、最近公共祖先LCA、序列化与反序列化 |

## 知识脉络

```
二叉树基础
  ├── 表示与遍历
  │     ├── 节点定义 (val + left + right)
  │     ├── 前序(根左右) / 中序(左根右) / 后序(左右根)
  │     └── 层序(BFS队列, 按层分组)
  │
  ├── 递归 → 非递归 (栈模拟)
  │     ├── 前序: 先压右再压左
  │     ├── 中序: 一路向左压栈, 弹出转右
  │     └── 后序: 标记法(visited) / 双栈法(根右左→反转)
  │
  └── 经典问题
        ├── 深度: maxDepth(取大) / minDepth(注意单侧子树)
        ├── 翻转: 交换左右子树(递归)
        ├── LCA: 左右子树分别搜索, 两侧都找到则当前为LCA
        └── 序列化: 前序 + null标记(#) → 字符串 → 反序列化重建
```

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-tree-representation-traversal.java && java -cp /tmp/jchk TreeRepresentationTraversal
javac -d /tmp/jchk 02-recursive-nonrecursive-traversal.java && java -cp /tmp/jchk RecursiveNonRecursiveTraversal
javac -d /tmp/jchk 03-classic-problems.java && java -cp /tmp/jchk ClassicTreeProblems
```

## 核心要点

1. **遍历顺序由根的位置决定**：前序根在前，中序根在中，后序根在后，左右子树顺序不变。
2. **层序遍历用队列**：FIFO 保证同层从左到右；按层分组需在循环前快照 `queue.size()`。
3. **非递归 = 显式栈**：递归用系统调用栈，非递归用自己维护的栈。后序最复杂（需标记子树是否处理）。
4. **最小深度陷阱**：单侧子树节点不能直接 `min(左, 右)`，要特判 `left==null` 或 `right==null`。
5. **LCA 递归逻辑**：p 和 q 分别在两侧 → 当前节点是 LCA；只在一侧 → LCA 在该侧。
6. **序列化必须标记空节点**：`#` 标记 null 才能唯一重建树结构，否则前序序列有歧义。
