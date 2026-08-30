# ch04 (04-stack-queue) 层2合并验证评估报告

验证人：Java 层2合并验证 agent（隔离）
日期：2026-08-29
负责章：ch04 栈与队列

## 一、章内角色互验结论

逐文件对照 .md（比喻/定义/拆解/易错点）与 .java（实现/演示/预期输出），并编译硬验证。

### 01-stack-impl（栈实现与应用）
- 比喻（叠盘子 LIFO）与定义一致；数组/链表两种实现描述与代码吻合。
- 拆解中 `data[top++]`/`data[--top]` 语义与 ArrayStack 代码逐行一致；`data[top]=null` help GC 与易错点#3 吻合。
- 括号匹配演示、后缀表达式求值（`b=pop();a=pop(); a op b`）、函数调用模拟——预期输出注释与实际运行输出**完全一致**。
- 易错点#4 后缀表达式弹栈顺序 `a-b` 与 evalPostfix 代码 `case "-" -> a - b` 一致。
- 编译运行：通过，输出与预期注释逐行匹配。**无冲突。**

### 02-queue-impl（队列/循环队列）
- 循环队列取模绕回、计数器法 vs 浪费槽位法两种方案，.md 描述与 CircularQueue / CircularQueueSlot 代码一致。
- 链表队列 dequeue 后 `if(head==null) tail=null` 与易错点#2 吻合。
- 指针绕回过程演示（capacity=4，front/rear 变化）与 demoCircular 实际输出逐行一致。
- 浪费槽位法 `CircularQueueSlot(3)` 内部分配4、最多存3，与 .md 易错点#5 描述一致。
- 编译运行：通过，输出与预期注释逐行匹配。**无冲突。**

### 03-deque-monotonic（Deque/单调栈/单调队列）
- ArrayDeque 循环数组取模、`head=(head-1+data.length)%data.length` 绕回与 .md 拆解一致。
- 单调栈下一个更大元素（递减栈，存下标）、柱状图最大矩形（递增栈+哨兵）、单调队列滑动窗口最大值（递减队列三步维护）——.md 执行过程推演与代码行为及实际输出一致。
- 每日温度、滑动窗口最小值额外验证输出正确。
- 扩容测试：容量 4→8→16→32，输出"从4扩到32"正确。
- 编译运行：通过，输出与预期注释逐行匹配。**无冲突。**

### ch04 修复数：0

## 二、层2两视角答题验证

| 子主题 | 问题 | 文档视角(.md) | 代码视角(.java) | 判定 |
|--------|------|--------------|----------------|------|
| ①栈实现与应用 | top 语义？push/pop 如何用 top？ | "下一个空位=元素个数"，data[top++]/data[--top] | ArrayStack: data[top++]=e, (E)data[--top] | PASS |
| ①栈实现与应用 | 后缀 "5 3 -" 结果？为何？ | b=pop;a=pop;a-b=2 | evalPostfix: a-b=2 | PASS |
| ②队列(循环) | 循环队列如何区分空/满？ | 计数器法/浪费槽位法两种 | CircularQueue(count)/CircularQueueSlot((rear+1)%cap==front) | PASS |
| ②队列(循环) | 链队列删最后元素为何 tail=null？ | 防悬空，否则 enqueue NPE | LinkedQueue: if(head==null) tail=null | PASS |
| ③Deque/单调栈 | 找"下一个更大"用增还是减栈？ | 递减栈，新元素大时弹小 | nextGreaterElement: nums[peek()]<nums[i] 弹出 | PASS |
| ③Deque/单调栈 | 单调队列三步维护？ | 过期队首/淘汰队尾/当前入队 | maxSlidingWindow 三 while+addLast | PASS |

所有子主题两视角均能答出且与 required_facts 一致。**无返工。**

## 三、总判

- verdict: **PASS**
- fixes: 0
- 编译硬验证：3/3 文件通过，输出全部匹配预期注释。
- notes: ch04 三节文档与代码高度一致，比喻-定义-拆解-易错点-代码-输出六角色无矛盾。
