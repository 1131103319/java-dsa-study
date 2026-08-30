# ch03 (03-linkedlist) 层2合并验证报告

## 验证范围

| 子文件 | 类型 | required_facts |
|--------|------|----------------|
| 01-singly-linked-list.md / .java | 文档+代码 | ① 单向链表 |
| 02-doubly-circular-list.md / .java | 文档+代码 | ② 双向/循环链表 |
| 03-linkedlist-interview.md / .java | 文档+代码 | ③ 链表面试题(反转/环/合并/中点) |

## 第一件·章内角色互验

### 编译运行结果（Java 25）

| 文件 | 编译 | 实际输出 vs 预期输出 |
|------|------|----------------------|
| 01-singly-linked-list.java | OK | 全部一致（12 行 + SINGLY_LL_OK） |
| 02-doubly-circular-list.java | OK | 全部一致 |
| 03-linkedlist-interview.java | OK | 全部一致 |

### 一致性校验

**01-singly-linked-list**
- 比喻(寻宝游戏/纸条线索)与定义(节点数据域+指针域/head/末节点 null)一致。
- 头插 O(1): n.next=head; head=n，与 .md 逐字拆解一致。
- 尾插 O(n): while(cur.next!=null) 遍历到末尾，与 .md「尾插 O(n)，维护 tail 可优化」一致。
- 任意位置插入: n.next=prev.next(先接后); prev.next=n(再接前)，与 .md 易错点「先接后再接前，否则断链」完全吻合。
- removeLast 特判单节点(head.next==null)，与 .md 易错点「单节点尾删 prev.next.next 会 NPE，要单独处理」一致。
- removeValue 先判 head.val==v 再找前驱，与 .md「删除要找前驱」一致。
- 数组对比表(随机访问 O(1) vs O(n)、头插 O(n) vs O(1) 等)与代码行为吻合。
- 无冲突。

**02-doubly-circular-list**
- 比喻(来回走的博物馆走廊/环形跑道)与定义(双向 prev+next/循环尾指回头)一致。
- 双向链表头插: n.next=head; head.prev=n; head=n，与 .md 三步一致。
- 双向链表尾插: cur.next=n; n.prev=cur，与 .md「两个方向都要接」一致。
- 双向删除: if(cur.prev!=null) cur.prev.next=cur.next; else head=cur.next; if(cur.next!=null) cur.next.prev=cur.prev，与 .md「不需要遍历找前驱，但特判删头」完全吻合。
- 循环链表 addLast: while(tail.next!=head) 找尾，n.next=head 指回，与 .md「终止条件 next==head」一致。
- 循环链表删头: size==1 时 head=null（单节点特判），否则找尾后 head=head.next; tail.next=head，与 .md 易错点「删头要更新尾 next 指向新头」「单节点删头 head 设 null」完全吻合。
- 实际输出: forward/backward 双向遍历正确，循环链表 traverse(8)="1 2 3 1 2 3 1 2"、removeValue(1) 后 "2 3 4 2 3 4"，均与预期一致。
- 无冲突。

**03-linkedlist-interview**
- 比喻(火车掉头/操场跑步/两队合并/两人走路)与定义(反转/环检测/合并/中点)一致。
- 反转迭代四步: next=cur.next(存后继)→cur.next=prev(转向)→prev=cur(前驱进)→cur=next(当前进)，与 .md「存后继→转向→前驱进→当前进」完全吻合。
- 环检测: while(fast!=null&&fast.next!=null), slow=slow.next, fast=fast.next.next, slow==fast 则有环，与 .md 易错点「fast 条件两个都要判」一致。
- 找环入口: 相遇后 p=head, while(p!=slow) 同步走，与 .md 数学证明(a=c+k·环长)一致。
  - 验算: 带环链表 1->2->3->4->5->3，cycleStart=3，实际输出 3 ✓
- 合并: dummy 哑节点，while(a!=null&&b!=null) 比较队首，最后 cur.next=(a!=null)?a:b 接剩余，与 .md「用 dummy 简化」「别忘接剩余」一致。
- 找中点: slow/fast 同 head，fast 走 2 步 slow 走 1 步。
  - 奇数 {1..5}: slow 停在 3（正中），实际输出 3 ✓
  - 偶数 {1..6}: slow 停在 4（偏右第 n/2+1 个），实际输出 4 ✓，与 .md「偶数偏右」一致。
- 易错点全部与代码行为吻合。
- 无冲突。

## 第二件·层2两视角答题

### ① 单向链表

**Q1: 头插和尾插的复杂度？为什么尾插 O(n)？**
- 文档视角: 头插 O(1)直接接 head；尾插 O(n)要遍历到末尾。维护 tail 指针可优化到 O(1)。(✓)
- 代码视角: addFirst `n.next=head;head=n` O(1)；addLast `while(cur.next!=null)` 遍历 O(n)。(✓)

**Q2: 任意位置插入时指针连接顺序为什么不能反？**
- 文档视角: 先 n.next=prev.next 再 prev.next=n。若先 prev.next=n 则后段链丢失。(✓)
- 代码视角: add 中 `n.next=prev.next; prev.next=n`，先接后再接前。(✓)

### ② 双向/循环链表

**Q1: 双向链表删已知节点为什么 O(1)？需特判什么？**
- 文档视角: cur.prev 就是前驱无需遍历。特判删头(prev==null)和删尾(next==null)，两个方向都要更新。(✓)
- 代码视角: removeValue `if(cur.prev!=null)cur.prev.next=cur.next;else head=cur.next; if(cur.next!=null)cur.next.prev=cur.prev`，无需遍历。(✓)

**Q2: 循环链表遍历终止条件？删头注意什么？**
- 文档视角: 终止 cur.next!=head 而非 cur!=null。删头要更新尾 next 指向新头，单节点删头 head 设 null。(✓)
- 代码视角: `while(tail.next!=head)` 找尾；删头 `head=head.next;tail.next=head`；size==1 时 `head=null`。(✓)

### ③ 链表面试题(反转/环/合并/中点)

**Q1: 反转链表迭代四步顺序？为什么先存 next？**
- 文档视角: 存后继→转向→前驱进→当前进。cur.next=prev 会断开后继，必须先暂存。(✓)
- 代码视角: reverse `next=cur.next;cur.next=prev;prev=cur;cur=next`。(✓)

**Q2: Floyd 环检测 fast 条件？找环入口原理？**
- 文档视角: while(fast!=null&&fast.next!=null)，fast 走 2 步。相遇后从头和相遇点各走一步再相遇即入口，a=c+k·环长。(✓)
- 代码视角: hasCycle `fast=fast.next.next`，条件 `fast!=null&&fast.next!=null`；cycleStart 相遇后 p=head 同步走。(✓)

**两视角结论: 全部 PASS，无返工。**

## 修复清单

| # | 文件 | 问题 | 修复 |
|---|------|------|------|
| — | — | 无冲突 | 无修复 |

## 最终编译状态

- 01-singly-linked-list.java: 编译通过，运行输出与预期完全一致。
- 02-doubly-circular-list.java: 编译通过，运行输出与预期完全一致。
- 03-linkedlist-interview.java: 编译通过，运行输出与预期完全一致。

**verdict: PASS**
