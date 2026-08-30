# 02 — 双向链表与循环链表

## 比喻

双向链表像"可以来回走的博物馆走廊"——每幅画（节点）既有下一幅的方向也有上一幅的方向。循环链表像"环形跑道"——跑到尽头不会撞墙，而是自动回到起点继续跑。

## 定义

**双向链表（Doubly Linked List）**：每个节点有 `prev` 和 `next` 两个指针，可以双向遍历。删除某节点时，无需找前驱（`node.prev` 就是），O(1) 删除已知节点。

**循环链表（Circular Linked List）**：尾节点的 `next` 不指向 `null`，而是指回 `head`，形成环。可以是单向循环或双向循环。

| 结构 | 头删 | 尾删 | 已知节点删 | 反向遍历 |
|------|------|------|-----------|----------|
| 单向链表 | O(1) | O(n) | O(n)（要找前驱） | 不支持 |
| 双向链表 | O(1) | O(1)（有 tail 或已知尾节点） | O(1) | 支持 |
| 循环链表 | O(1) | O(n)（单向）/ O(1)（双向+tail） | 取决于单向/双向 | 单向不支持 |

## 为什么需要

- **双向链表**：Java 的 `LinkedList`、浏览器前进/后退、LRU 缓存（需要快速删中间节点）都依赖双向指针。
- **循环链表**：约瑟夫环问题、轮转调度、循环缓冲区天然适合用环结构。
- 双向链表牺牲空间（多一个指针）换取删除的便利性和双向遍历能力——典型时空权衡。

## 逐字拆解（对应 `02-doubly-circular-list.java`）

### 双向链表节点
```java
static class DNode {
    int val;
    DNode prev, next;    // 比单向多一个 prev
}
```

### 双向链表头插
```java
n.next = head;       // ① 新节点指向旧头
head.prev = n;       // ② 旧头的 prev 回指新节点
head = n;            // ③ head 更新
```

### 双向链表尾插
```java
cur.next = n;        // ① 旧尾的 next 指向新节点
n.prev = cur;        // ② 新节点的 prev 回指旧尾
```
> 两个方向都要接，否则 `backward()` 会断。

### 双向链表删除（O(1) 已知节点）
```java
if (cur.prev != null) cur.prev.next = cur.next;  else head = cur.next; // 删头
if (cur.next != null) cur.next.prev = cur.prev;                       // 删尾也要更新后继的 prev
```
> 不需要遍历找前驱——`cur.prev` 就是。但要特判删头节点（`prev == null`）。

### 循环链表尾插
```java
Node tail = head;
while (tail.next != head) tail = tail.next;   // 终止条件是 next==head 而非 null
tail.next = n;
n.next = head;                                 // 新尾指回头
```

### 循环链表删头
```java
Node tail = head;
while (tail.next != head) tail = tail.next;   // 先找尾
head = head.next;                              // 头后移
tail.next = head;                              // 尾重新指向新头
```

## 易错点

- **双向链表删节点要改两个方向**：`prev.next` 和 `next.prev` 都要更新，漏一个就断链。
- **删头/删尾特判**：删头时 `cur.prev` 为 null，不能写 `cur.prev.next = ...`；删尾时 `cur.next` 为 null。
- **循环链表遍历终止条件**：不是 `cur != null` 而是 `cur.next != head`，否则死循环。
- **循环链表删头特殊**：要更新尾节点的 `next` 指向新头，否则尾还指着旧头（已被丢弃）。
- **单节点循环链表**：删头后 `head` 要设为 `null`，否则还指向已删节点。
- **双向链表空间开销**：每个节点多一个指针，内存翻倍，移动端/嵌入式要注意。
