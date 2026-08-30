# 03 — 双端队列 Deque 与单调栈/单调队列

## 比喻

**双端队列（Deque）** 是一根两端都开口的管子：你可以从左端或右端放入、取出。它既是栈（只用一端入出）又是队列（一端入另一端出），是两者的超集。想象一卷双向胶带——两头都能撕。

**单调栈** 是一根"有脾气的管子"：里面的元素从底到顶必须递减（或递增）。新元素进来时，会把所有"不如自己"的旧元素踢出去，直到管子里恢复了秩序。就像一个班级按身高排队，新来的高个子把矮于自己的同学全赶走，直到遇到比自己高的。

**单调队列** 是"有脾气的双端管子"：同样保持单调性，但可以从两端操作。用于滑动窗口问题——窗口滑动时，队首淘汰过期元素，队尾淘汰不够优的元素，队首永远是当前窗口的最值。

## 定义

### 双端队列 Deque

| 操作 | 说明 | 时间复杂度 |
|------|------|-----------|
| `addFirst(e)` | 头部插入 | O(1) |
| `addLast(e)` | 尾部插入 | O(1) |
| `removeFirst()` | 头部移除 | O(1) |
| `removeLast()` | 尾部移除 | O(1) |
| `peekFirst()` / `peekLast()` | 查看两端 | O(1) |

Deque 是栈和队列的统一：只用 `addLast` + `removeLast` 就是栈；用 `addLast` + `removeFirst` 就是队列。

### 单调栈

维护一个内部元素单调递增（或递减）的栈。当新元素入栈时，弹出所有破坏单调性的栈顶元素。

- **递减栈**（栈底到栈顶递减）：用于找"下一个更大元素"
- **递增栈**（栈底到栈顶递增）：用于找"下一个更小元素"、柱状图最大矩形

### 单调队列

维护一个内部元素单调的双端队列。用于滑动窗口极值问题。

- **递减队列**（队首到队尾递减）：队首是窗口最大值
- **递增队列**（队首到队尾递增）：队首是窗口最小值

## 为什么需要

### 为什么需要 Deque

普通栈只能一端操作，普通队列只能一端入一端出。有些场景需要两端都能操作：
- 滑动窗口的两端淘汰
- 工作窃取（work-stealing）调度：从自己的一端 LIFO，从别人的一端 FIFO
- 回文判断：两端同时取元素比较

### 为什么需要单调栈

"找每个元素右边第一个比它大的元素"——暴力法 O(n²)，单调栈 O(n)。

核心洞察：如果 `nums[i] < nums[j]`（i < j），那么对于 i 右边的任何元素来说，nums[i] 永远不可能成为"下一个更大"的答案（nums[j] 更大且更近）。所以 nums[i] 可以被安全丢弃。

### 为什么需要单调队列

"滑动窗口最大值"——暴力法 O(nk)，单调队列 O(n)。

核心洞察：窗口内如果有 `nums[i] < nums[j]`（i < j），当窗口滑动时 nums[i] 比 nums[j] 更早过期，且值更小——nums[i] 永远不可能成为任何窗口的最大值。提前淘汰它。

> 单调栈和单调队列的本质都是**提前淘汰不可能成为答案的元素**，把 O(n²) 暴力降为 O(n)。每个元素最多入栈/队一次，出栈/队一次，所以总操作数 ≤ 2n = O(n)。

## 逐字拆解

### 手写 ArrayDeque 核心代码

```java
class MyArrayDeque<E> {
    private Object[] data;
    private int head; // 队首下标
    private int tail; // 下一个写入位置
    private int count;

    void addFirst(E e) {
        ensureCap();
        head = (head - 1 + data.length) % data.length; // head 前移（绕回）
        data[head] = e;
        count++;
    }

    void addLast(E e) {
        ensureCap();
        data[tail] = e;
        tail = (tail + 1) % data.length; // tail 后移（绕回）
        count++;
    }
}
```

Deque 的数组实现本质是**循环数组**——和循环队列一样的取模绕回技巧。`addFirst` 让 head 前移（可能绕到数组末尾），`addLast` 让 tail 后移（可能绕到数组开头）。

`head = (head - 1 + data.length) % data.length`：为什么加 `data.length`？因为 Java 的 `%` 对负数返回负数（`-1 % 4 == -1`），加 `data.length` 再取模确保结果非负。

### 单调栈：下一个更大元素

```java
static int[] nextGreaterElement(int[] nums) {
    int[] result = new int[n];
    Deque<Integer> stack = new ArrayDeque<>(); // 栈存下标
    for (int i = 0; i < n; i++) {
        // 栈顶元素比 nums[i] 小？nums[i] 就是它的"下一个更大"
        while (!stack.isEmpty() && nums[stack.peek()] < nums[i]) {
            int idx = stack.pop();
            result[idx] = nums[i];
        }
        stack.push(i);
    }
    // 栈中剩余的没有更大元素
    while (!stack.isEmpty()) result[stack.pop()] = -1;
    return result;
}
```

执行过程 `nums = [2, 1, 2, 4, 3]`：

```
i=0 nums[0]=2: 栈空, push(0)           栈: [0]     (值: 2)
i=1 nums[1]=1: 栈顶值2 > 1, push(1)    栈: [0,1]   (值: 2,1)
i=2 nums[2]=2: 栈顶值1 < 2, pop(1)→result[1]=2
               栈顶值2 ≥ 2? 不<, push(2)  栈: [0,2]   (值: 2,2)
i=3 nums[3]=4: 栈顶值2 < 4, pop(2)→result[2]=4
               栈顶值2 < 4, pop(0)→result[0]=4
               栈空, push(3)            栈: [3]     (值: 4)
i=4 nums[4]=3: 栈顶值4 > 3, push(4)    栈: [3,4]   (值: 4,3)
结束: pop(4)→result[4]=-1, pop(3)→result[3]=-1

结果: [4, 2, 4, -1, -1]  ✓
```

**栈存下标而不是值**——因为要写回 result 数组的对应位置。这是单调栈题目的通用技巧。

### 单调栈：柱状图最大矩形

```java
static int largestRectangleArea(int[] heights) {
    // 哨兵技巧：两端加高度0的虚拟柱
    int[] h = new int[n + 2];
    System.arraycopy(heights, 0, h, 1, n);
    h[0] = 0; h[n+1] = 0;

    Deque<Integer> stack = new ArrayDeque<>(); // 递增栈
    int maxArea = 0;
    for (int i = 0; i < h.length; i++) {
        while (!stack.isEmpty() && h[stack.peek()] > h[i]) {
            int height = h[stack.pop()];
            int width = i - stack.peek() - 1; // 宽度 = 当前位置 - 新栈顶位置 - 1
            maxArea = Math.max(maxArea, height * width);
        }
        stack.push(i);
    }
    return maxArea;
}
```

原理：对于每根柱子，找到它左边第一个比它矮的柱子和右边第一个比它矮的柱子，中间的宽度就是以这根柱子高度为高的最大矩形宽度。单调递增栈在弹出时正好给出这两个边界。

**哨兵技巧**：两端加 0 高度的虚拟柱，保证所有真实柱子最终都被弹出处理，避免循环结束后栈中残留。

### 单调队列：滑动窗口最大值

```java
static int[] maxSlidingWindow(int[] nums, int k) {
    int[] result = new int[n - k + 1];
    Deque<Integer> dq = new ArrayDeque<>(); // 递减队列，存下标
    for (int i = 0; i < n; i++) {
        // 1. 队首过期：下标超出窗口范围 [i-k+1, i]
        while (!dq.isEmpty() && dq.peekFirst() <= i - k)
            dq.pollFirst();
        // 2. 队尾淘汰：比当前小的永远不可能成为最大值
        while (!dq.isEmpty() && nums[dq.peekLast()] <= nums[i])
            dq.pollLast();
        // 3. 当前入队
        dq.addLast(i);
        // 4. 窗口形成后，队首就是最大值
        if (i >= k - 1)
            result[i - k + 1] = nums[dq.peekFirst()];
    }
    return result;
}
```

执行过程 `nums = [1, 3, -1, -3, 5, 3, 6, 7], k = 3`：

```
i=0 nums[0]=1: 入队              dq: [0]     (值:1)
i=1 nums[1]=3: 1≤3 淘汰0, 入队   dq: [1]     (值:3)
i=2 nums[2]=-1: -1≤3 不淘汰,入队 dq: [1,2]   (值:3,-1)  窗口[0..2] max=3
i=3 nums[3]=-3: -3≤-1 淘汰2? 不,-1>-3,入队  dq: [1,2,3] (值:3,-1,-3)  窗口[1..3] max=3
   队首1 <= 3-3=0? 不,不过期
i=4 nums[4]=5: -3≤5 淘汰3, -1≤5 淘汰2, 3≤5 淘汰1, 入队 dq: [4] (值:5)
   窗口[2..4] max=5
i=5 nums[5]=3: 3≤5 不淘汰, 入队  dq: [4,5]   (值:5,3)  窗口[3..5] max=5
i=6 nums[6]=6: 3≤6 淘汰5, 5≤6 淘汰4, 入队  dq: [6]     (值:6)  窗口[4..6] max=6
i=7 nums[7]=7: 6≤7 淘汰6, 入队   dq: [7]     (值:7)  窗口[5..7] max=7

结果: [3, 3, 5, 5, 6, 7]  ✓
```

三步维护：(1) 过期队首 (2) 淘汰队尾 (3) 当前入队。每步都是 O(1) 均摊。

## 易错点

1. **单调栈存值还是存下标**：绝大多数题目存**下标**，因为要回写结果数组、计算宽度/距离。存值会丢失位置信息。

2. **单调栈递增还是递减搞反**：找"下一个更大"用**递减栈**（栈底大→栈顶小，新元素大时弹出小元素）；找"下一个更小"用**递增栈**。记法：**弹出方向就是你要找的方向**——递减栈弹的是比新元素小的，所以新元素是它们的"更大"答案。

3. **单调队列忘记清理过期队首**：窗口滑动后，队首下标可能已不在窗口内。必须 `while (dq.peekFirst() <= i - k)` 清理。不清理会返回窗口外的旧最大值。

4. **单调队列队尾淘汰用 < 还是 ≤**：`nums[dq.peekLast()] <= nums[i]` 用 `<=` 会淘汰相等的元素——这没问题，因为新的相等元素更晚过期，更优。如果用 `<` 则保留相等的旧元素，结果也对但队列更长。

5. **ArrayDeque 的 head 前移取模**：`(head - 1 + data.length) % data.length`，不能写 `head - 1`（可能为 -1 越界），也不能写 `(head - 1) % data.length`（Java 负数取模返回负数）。

6. **柱状图哨兵遗漏**：不加两端哨兵的话，循环结束后栈中可能还有元素未处理，需要额外 while 循环弹出计算。加哨兵（两端高度0）保证所有元素在循环内被弹出，代码更简洁不易错。

7. **时间复杂度误判**：单调栈/队列看起来有双重循环（for + while），但每个元素最多入一次出一次，总操作 ≤ 2n，所以是 **O(n)** 不是 O(n²)。这是均摊分析——while 的总执行次数不超过 n。
