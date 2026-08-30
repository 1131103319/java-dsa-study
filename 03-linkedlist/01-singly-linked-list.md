# 01 — 单向链表手写实现

## 比喻

单向链表像"寻宝游戏"：每张纸条上写一个线索（值）和下一张纸条的位置（next），你只能一张一张往后找，不能往回走。头指针是第一张纸条，最后一张写着"没有了"（null）。

## 定义

**单向链表（Singly Linked List）**是一种线性数据结构，元素存储在独立的**节点（Node）**中，每个节点包含**数据域**（val）和**指针域**（next）。头指针 `head` 指向第一个节点，末节点的 `next` 为 `null`。

与数组的对比：
| 特性 | 数组 | 单向链表 |
|------|------|----------|
| 内存 | 连续 | 分散 |
| 随机访问 `get(i)` | O(1) | O(n) |
| 头插/头删 | O(n) | O(1) |
| 尾插 | 均摊 O(1) | O(n) |
| 已知节点后插/删 | O(n) | O(1) |

## 为什么需要

- 频繁在头部增删的场景（如栈、LRU 缓存），链表比数组高效。
- 大小不固定且无法预分配连续内存时，链表按需分配。
- 是双向链表、跳表、图邻接表等高级结构的基础。
- 面试核心考点：手写链表操作体现指针操控能力。

## 逐字拆解（对应 `01-singly-linked-list.java`）

### 节点定义
```java
static class Node {
    int val;
    Node next;
    Node(int v) { val = v; }
}
```

### 头插 O(1)
```java
void addFirst(int v) {
    Node n = new Node(v);
    n.next = head;   // 新节点指向原头
    head = n;        // head 更新为新节点
}
```

### 尾插 O(n)
```java
Node cur = head;
while (cur.next != null) cur = cur.next;   // 遍历到末尾
cur.next = n;                               // 末尾接上新节点
```

### 任意位置插入
```java
Node prev = head;
for (int i = 0; i < idx - 1; i++) prev = prev.next;  // 找前驱
n.next = prev.next;   // ① 新节点先接后段（顺序不能反！）
prev.next = n;        // ② 前驱再接新节点
```
> **先接后、再接前**。如果先 `prev.next = n`，则后段链丢失。

### 删头
```java
head = head.next;   // 头指针跳过第一个，旧节点自动被 GC
```

### 按值删
```java
while (prev.next != null && prev.next.val != v) prev = prev.next;  // 找到目标的前驱
prev.next = prev.next.next;   // 前驱跳过目标节点
```

## 易错点

- **插入顺序**：必须先 `n.next = prev.next` 再 `prev.next = n`，否则断链。
- **删除要找前驱**：单向链表删节点时无法回头，必须停在要删节点的前一个。
- **空链表/单节点边界**：尾删时若只有一个节点，`prev.next.next` 会 NPE，要单独处理。
- **`head == null` 判断**：所有操作前都要考虑空链表。
- **尾插 O(n)**：别误以为链表所有操作都 O(1)，尾插需要遍历。维护 `tail` 指针可优化到 O(1)。
