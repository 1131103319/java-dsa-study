# 01 — 栈手写实现（数组/链表）与应用

## 比喻

想象一叠盘子：你只能从最上面放盘子（push）、拿盘子（pop）、看最上面是什么（peek）。底部的盘子被压着，拿不出来。这就是栈——**后进先出（LIFO, Last In First Out）**。

再想一个场景：你走进一家餐厅，服务员把菜一道道端上来摞在桌上。你只能吃最上面那道。最后端上来的最先被吃掉。

栈的本质就是一个"只露一个口"的容器：所有操作都只发生在**同一端**（栈顶）。

## 定义

栈是一种线性数据结构，满足：

| 操作 | 说明 | 时间复杂度 |
|------|------|-----------|
| `push(e)` | 元素入栈顶 | O(1) |
| `pop()` | 移除并返回栈顶 | O(1) |
| `peek()` | 查看栈顶（不移除） | O(1) |
| `size()` | 元素个数 | O(1) |
| `isEmpty()` | 是否为空 | O(1) |

约束：**只允许在栈顶操作**，不允许访问中间元素。

### 两种实现

- **数组实现**：用一个数组 + `top` 指针。`top` 既是下一个空位下标，又等于元素个数。满了就扩容（×2）。
- **链表实现**：用单链表，栈顶 = 链表头。push 是头插法，pop 是删头节点。天然无容量限制。

## 为什么需要

栈的 LIFO 特性天然匹配三类场景：

1. **撤销/回退**：编辑器 Ctrl+Z、浏览器后退按钮——最近的操作最先撤销。
2. **嵌套结构**：括号匹配、XML/HTML 标签匹配、函数调用栈——嵌套层次天然对应栈的层次。
3. **逆序处理**：后缀表达式求值、DFS 深度优先搜索——"走到尽头再退回来"就是栈。

> 函数调用本身就是栈：`main()` 调 `foo()`，`foo()` 调 `bar()`，`bar()` 返回后回到 `foo()`，`foo()` 返回后回到 `main()`。调用时入栈，返回时出栈。**递归的本质就是系统调用栈。**

## 逐字拆解

### 数组实现核心代码

```java
class ArrayStack<E> implements MyStack<E> {
    private Object[] data;
    private int top; // 指向下一个空位，同时等于元素个数

    public void push(E e) {
        if (top == data.length) resize(data.length * 2); // 满了翻倍
        data[top++] = e;  // 先写入 data[top]，再 top++
    }

    public E pop() {
        if (top == 0) throw new NoSuchElementException();
        E val = (E) data[--top]; // 先 --top，再读取
        data[top] = null;        // help GC，防止内存泄漏
        return val;
    }
}
```

逐行解析：
- `top == data.length`：数组满了，触发扩容。扩容是 O(n) 的 `System.arraycopy`，但均摊到每次 push 是 O(1)（均摊分析）。
- `data[top++] = e`：后自增——先用 `top` 的值做下标写入，再把 `top` 加 1。
- `data[--top]`：前自减——先把 `top` 减 1，再用新值做下标读取。这样 `top` 始终指向"下一个空位"。
- `data[top] = null`：出栈后置 null。如果不置 null，数组仍持有对象引用，GC 无法回收——这叫 **unintentional object retention**（无意对象保留）。

### 链表实现核心代码

```java
class LinkedStack<E> implements MyStack<E> {
    private static class Node<E> {
        E val;
        Node<E> next;
        Node(E v, Node<E> n) { val = v; next = n; }
    }
    private Node<E> head; // 栈顶 = 链表头

    public void push(E e) {
        head = new Node<>(e, head); // 新节点指向旧 head，新节点成为 head
    }

    public E pop() {
        E v = head.val;
        head = head.next; // 头节点后移，旧头被 GC
        return v;
    }
}
```

为什么栈顶放链表头部而不是尾部？因为链表头部插入/删除是 O(1)，尾部需要遍历到尾节点（O(n)），除非额外维护 tail 指针。放头部最简单。

### 应用一：括号匹配

```
输入: "{[()()]}"
扫描过程:
  { → push('{')   栈: {
  [ → push('[')   栈: {[
  ( → push('(')   栈: {[
  ) → pop '(' ✓   栈: {[
  ( → push('(')   栈: {[
  ) → pop '(' ✓   栈: {
  ] → pop '[' ✓   栈: {
  } → pop '{' ✓   栈: (空)
栈空 → 匹配成功
```

关键逻辑：左括号入栈，右括号弹出栈顶比对。最后检查栈是否为空（未闭合的左括号）。

### 应用二：后缀表达式求值

后缀表达式（逆波兰表示法）不需要括号，运算符在操作数后面。

```
"3 4 + 5 *" 等价于 (3+4)*5 = 35
扫描过程:
  3 → push(3)     栈: [3]
  4 → push(4)     栈: [3, 4]
  + → pop 4, pop 3, push(3+4=7)  栈: [7]
  5 → push(5)     栈: [7, 5]
  * → pop 5, pop 7, push(7*5=35) 栈: [35]
结果: 35
```

注意：弹出的顺序是 `b = pop()` 然后 `a = pop()`，运算为 `a op b`（不是 `b op a`），减法和除法顺序不能反。

### 应用三：函数调用模拟

```
main()          ← 栈底
  foo(3)
    bar(3)      ← 栈顶，最先返回
```

调用时 push，返回时 pop。栈顶永远在执行。这和 JVM 的方法栈（JVM Stack）完全一致——每个方法调用创建一个栈帧（Stack Frame），存储局部变量表、操作数栈、返回地址。

## 易错点

1. **数组栈 top 的语义混淆**：`top` 是"下一个空位"还是"当前栈顶"？代码中用"下一个空位"语义，所以 `push` 用 `data[top++]`，`pop` 用 `data[--top]`。如果搞反，会数组越界或漏元素。

2. **链表栈栈顶放尾部**：如果栈顶放链表尾部，push 需要遍历 O(n)，或维护 tail 指针。**放头部最简单 O(1)**。

3. **pop 后不置 null**：数组实现中 `data[top] = null` 不是可选的。不置 null 导致旧引用残留，对象无法被 GC 回收。这在长时间运行的系统（如服务器）中会造成缓慢的内存泄漏。

4. **后缀表达式弹栈顺序**：`b = pop(); a = pop();` 运算 `a - b` 不是 `b - a`。`5 3 -` 应该是 `5 - 3 = 2`，不是 `3 - 5 = -2`。

5. **括号匹配忘记检查栈空**：扫描完字符串后必须检查栈是否为空。`"(()"` 扫描完栈中还剩一个 `(`，但如果不检查就会错误返回 true。

6. **扩容时忘记复制元素**：`resize` 必须 `System.arraycopy` 旧数据到新数组。只 `new` 不复制会丢失所有元素。

7. **泛型数组创建**：Java 不允许 `new E[]`，必须用 `Object[]` 加 `@SuppressWarnings("unchecked")` 强转。这是类型擦除的限制。
