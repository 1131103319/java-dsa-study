# 第九章：平衡树与 Trie

本章从 BST 退化的动机出发，介绍 AVL 树的严格平衡、红黑树的工程优化与 2-3-4 树对应，最后到 Trie 前缀树的前缀查询应用。

## 目录

| 序号 | 主题 | 文件 | 核心内容 |
|------|------|------|---------|
| 01 | AVL 树原理与实现 | `01-avl-tree.java` + `.md` | 四种旋转(LL/RR/LR/RL)、插入+删除平衡、平衡因子追踪、性质验证 |
| 02 | 红黑树原理(2-3-4树/旋转/染色) | `02-red-black-tree.java` + `.md` | 五条性质、插入修复三情况、2-3-4树对应、性质验证(理论+骨架) |
| 03 | Trie 前缀树实现与应用 | `03-trie.java` + `.md` | insert/search/startsWith/countPrefix/autoComplete/delete、词频统计 |

## 知识脉络

```
平衡树与 Trie
  ├── AVL 树 (严格平衡)
  │     ├── 动机: BST 顺序插入退化链表 O(n)
  │     ├── 平衡因子: |左高 - 右高| ≤ 1
  │     ├── 四种旋转: LL(右旋) / RR(左旋) / LR(左+右) / RL(右+左)
  │     ├── 插入: 自底向上检查 + 旋转
  │     └── 删除: 同BST删除 + 自底向上旋转(可能多次)
  │
  ├── 红黑树 (工程最优, 增删频繁场景)
  │     ├── 五条性质: 根黑 / NIL黑 / 不连续红 / 黑高一致
  │     ├── 2-3-4树对应: 2节点→1黑, 3节点→1黑1红, 4节点→1黑2红
  │     ├── 插入修复三情况: 叔红(裂变) / 叔黑内侧(转形态) / 叔黑外侧(染色+旋)
  │     ├── 优势: 插入最多2次旋转, 删除最多3次 (AVL可能O(log n)次)
  │     └── 应用: Java TreeMap/HashMap, C++ map, Linux CFS
  │
  └── Trie 前缀树 (字符串前缀查询)
        ├── 结构: 每层一个字符, 路径拼成前缀
        ├── 核心: insert/search/startsWith/countPrefix/autoComplete
        ├── 优势: O(L) 查找, 与词库大小无关; 天然前缀查询
        ├── 应用: 搜索补全 / 输入法联想 / IP路由 / 词频统计
        └── 劣势: 空间开销大 (26叉指针), 可用HashMap优化
```

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-avl-tree.java && java -cp /tmp/jchk AvlTree
javac -d /tmp/jchk 02-red-black-tree.java && java -cp /tmp/jchk RedBlackTree
javac -d /tmp/jchk 03-trie.java && java -cp /tmp/jchk Trie
```

## 核心要点

1. **BST 退化是平衡树的动机**：顺序插入让 BST 变链表 O(n)，AVL/红黑树通过旋转保证 O(log n)。
2. **AVL 四种旋转**：LL→右旋，RR→左旋，LR→先左旋左子再右旋自身，RL→先右旋右子再左旋自身。判断依据是平衡因子 + 插入位置。
3. **红黑树用颜色代替高度**：不追求严格平衡（高度差可 >1），但黑高一致保证最长路径 ≤ 2×最短路径。增删旋转次数少，工程首选。
4. **红黑树 = 2-3-4 树的二叉编码**：红节点是 2-3-4 树多 key 节点的"附属 key"。情况1（叔红）= 4 节点裂变。
5. **Trie 查找 O(L) 与词库无关**：前缀查询是 BST/HashMap 做不到的。空间换时间，适合前缀密集型场景。
6. **AVL vs 红黑树选择**：查找密集选 AVL（树更矮），增删频繁选红黑树（旋转少）。
