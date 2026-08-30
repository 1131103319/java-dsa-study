# 02 — 队列手写实现（数组/链表/循环队列）

## 比喻

栈是叠盘子——只能从顶上拿。队列是**排队买票**——先来的先买，后来的排后面。这就是队列——**先进先出（FIFO, First In First Out）**。

想象超市收银台：顾客从队尾排入（enqueue），收银员从队首叫号服务（dequeue）。先排队的先被服务。

但如果是用数组实现的队列，有个问题：前面的顾客走了，数组前面的空间就空了。新顾客只能排到后面，前面的空位浪费了。**循环队列**就是让队尾绕回来，把数组首尾相连——像一张圆桌，没有"头"和"尾"的绝对位置。

## 定义

队列是一种线性数据结构，满足：

| 操作 | 说明 | 时间复杂度 |
|------|------|-----------|
| `enqueue(e)` | 元素入队尾 | O(1) |
| `dequeue()` | 移除并返回队首 | O(1)（循环队列）/ O(n)（朴素数组） |
| `front()` | 查看队首（不移除） | O(1) |
| `size()` / `isEmpty()` | 元素个数 / 是否为空 | O(1) |

约束：**队尾入，队首出**。

### 三种实现对比

| 实现 | 入队 | 出队 | 空间 | 特点 |
|------|------|------|------|------|
| ArrayQueue（朴素） | O(1) | O(n) 搬移 | 固定/动态 | 简单但有搬移开销 |
| LinkedQueue | O(1) | O(1) | 每节点额外指针 | 无容量限制 |
| CircularQueue | O(1) | O(1) | 固定 | 首尾相连，空间零浪费 |

## 为什么需要

1. **公平调度**：操作系统的进程调度（FCFS 先来先服务）、打印机任务队列——先提交的先处理。
2. **BFS 广度优先搜索**：树的层序遍历、图的最短路径——"一层一层扩展"天然是队列。
3. **缓冲区**：生产者-消费者模型、消息队列——生产者入队，消费者出队，解耦速度差异。
4. **循环队列的场景**：固定大小的环形缓冲区（音频流、网络包缓冲），空间复用不浪费。

> 朴素数组队列的致命缺陷：每次 dequeue 后头部空间浪费。如果不搬移，空间越用越少；如果搬移，每次 O(n)。循环队列用取模运算 `(index + 1) % capacity` 让指针绕回，完美解决。

## 逐字拆解

### 朴素数组队列

```java
class ArrayQueue<E> {
    private Object[] data;
    private int head; // 队首下标
    private int tail; // 下一个写入位置

    public void enqueue(E e) {
        if (tail == data.length) {
            if (head > 0) compact(); // 头部有空位，左移搬移
            else resize(data.length * 2); // 满了，扩容
        }
        data[tail++] = e;
    }
}
```

问题：dequeue 后 `head` 前移，`head` 之前的空间空闲。当 `tail` 到达数组末尾时，需要 `compact()`（把元素左移到数组开头）或 `resize()`（扩容）。`compact` 是 O(n) 的搬移。

### 链表队列

```java
class LinkedQueue<E> {
    private Node<E> head; // 队首
    private Node<E> tail; // 队尾

    public void enqueue(E e) {
        Node<E> n = new Node<>(e);
        if (tail == null) {
            head = tail = n; // 空队列：head 和 tail 都指向新节点
        } else {
            tail.next = n;   // 挂到尾部
            tail = n;        // tail 后移
        }
    }

    public E dequeue() {
        E v = head.val;
        head = head.next;
        if (head == null) tail = null; // 关键！队空时 tail 也要置 null
        return v;
    }
}
```

关键易错点：dequeue 后如果 `head` 变 null（队列空了），**必须同时把 `tail` 置 null**。否则 tail 成为悬空指针，指向已被删除的节点。下次 enqueue 时 `tail == null` 判断失败，走 `tail.next = n` 会 NPE。

### 循环队列（核心难点）

```java
class CircularQueue<E> {
    private Object[] data;
    private int front; // 队首下标
    private int rear;  // 下一个写入位置
    private int count; // 元素个数

    public void enqueue(E e) {
        if (count == capacity) throw new IllegalStateException("full");
        data[rear] = e;
        rear = (rear + 1) % capacity; // 取模绕回
        count++;
    }

    public E dequeue() {
        if (count == 0) throw new NoSuchElementException("empty");
        E v = (E) data[front];
        data[front] = null;
        front = (front + 1) % capacity; // 取模绕回
        count--;
        return v;
    }
}
```

**为什么需要取模？** 假设 capacity=4：
- 初始 front=0, rear=0
- enqueue 4 个：rear 走过 0→1→2→3→**0**（绕回！）
- dequeue 1 个：front 0→1
- enqueue 1 个：新元素写入 data[0]（之前的位置被复用）

取模让数组变成逻辑上的环。

### 判空与判满——两种方案

**方案一：计数器法（推荐）**
```
空: count == 0
满: count == capacity
```
简单明了，capacity 个槽位存 capacity 个元素，零浪费。

**方案二：浪费一个槽位**
```
空: front == rear
满: (rear + 1) % capacity == front
```
故意不用一个槽位，使得"空"和"满"的状态不同。如果不用这个技巧，`front == rear` 既可能是空也可能是满——无法区分。

代码中两种方案都实现了（`CircularQueue` 用计数器，`CircularQueueSlot` 用浪费槽位），对比：
- 浪费槽位法 capacity=4，实际最多存 3 个
- 计数器法 capacity=4，实际最多存 4 个

### 指针绕回过程演示

```
capacity=4, 初始 front=0, rear=0

enqueue(10): data[0]=10, rear=1     [10, _, _, _]  front=0 rear=1
enqueue(20): data[1]=20, rear=2     [10, 20, _, _]  front=0 rear=2
enqueue(30): data[2]=30, rear=3     [10, 20, 30, _]  front=0 rear=3
enqueue(40): data[3]=40, rear=0     [10, 20, 30, 40] front=0 rear=0 (满！rear绕回)
dequeue():   front=1                [_, 20, 30, 40]  front=1 rear=0
enqueue(50): data[0]=50, rear=1     [50, 20, 30, 40] front=1 rear=1 (50复用了位置0)
```

rear 绕回头部——这就是"循环"的精髓。

## 易错点

1. **循环队列 front==rear 的歧义**：不用计数器时，`front == rear` 无法区分"空"和"满"。必须用计数器法或浪费一个槽位法。这是循环队列最经典的陷阱。

2. **链表队列 dequeue 后不置 tail=null**：当最后一个元素出队，`head` 变 null 但 `tail` 仍指向旧节点。下次 enqueue 走 `tail.next = n` 分支 → NPE。**必须 `if (head == null) tail = null;`**。

3. **朴素数组队列不搬移导致假满**：不断 enqueue 到 tail==length，但 head 已经前移了很多，前面有大片空间。不 compact 会误判为满，频繁扩容浪费内存。

4. **取模运算用错**：`rear = (rear + 1) % capacity` 而不是 `rear++`。不用取模就不是循环队列。同样 `front = (front + 1) % capacity`。

5. **浪费槽位法的 capacity 语义**：声明"容量4"实际分配5个槽位（4+1），最多存4个。但如果理解为"分配4个槽位，最多存3个"，代码逻辑会不一致。代码中 `CircularQueueSlot(3)` 表示"用户想存3个"，内部分配4，最多存3。

6. **循环队列大小计算**：浪费槽位法中 `size = (rear - front + capacity) % capacity`，不能直接用 `rear - front`（可能为负）。计数器法直接返回 `count` 即可。

7. **ArrayQueue 的 compact 时机**：只在 `tail == data.length` 且 `head > 0` 时 compact。如果 `head == 0`（从头到尾全满），compact 没有意义，必须 resize。
