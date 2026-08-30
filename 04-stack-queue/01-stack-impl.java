// 栈手写实现(数组/链表)与应用
// 预期输出:
// === ArrayStack 演示 ===
// push: 10 20 30
// peek: 30
// pop: 30
// pop: 20
// size: 1
// isEmpty: false
// pop: 10
// isEmpty: true
// === LinkedStack 演示 ===
// push: 10 20 30
// peek: 30
// pop: 30
// pop: 20
// size: 1
// isEmpty: false
// pop: 10
// isEmpty: true
// === 括号匹配 ===
// "{[()()]}" -> true
// "{[(])}" -> false
// "((()))" -> true
// "(()" -> false
// "" -> true
// "}" -> false
// === 后缀表达式求值 ===
// "3 4 +" = 7
// "3 4 + 5 *" = 35
// "10 2 3 + *" = 50
// "5 1 2 + 4 * + 3 -" = 14
// === 函数调用模拟 ===
// call main()
//   call foo(3)
//     n=3, calling bar
//     call bar(3)
//       n=3, returning 6
//     back from bar, result=6
//     n=3 done, returning 6
//   back from foo, result=6
// main() done, result=6

import java.util.NoSuchElementException;

/** 栈接口 */
interface MyStack<E> {
    void push(E e);
    E pop();
    E peek();
    int size();
    boolean isEmpty();
}

/** 数组实现：top 指向下一个空位（同时是元素个数），动态扩容 */
class ArrayStack<E> implements MyStack<E> {
    private Object[] data;
    private int top;
    private static final int DEFAULT_CAP = 8;

    ArrayStack() { this(DEFAULT_CAP); }
    ArrayStack(int cap) {
        if (cap <= 0) throw new IllegalArgumentException("cap must > 0");
        data = new Object[cap];
        top = 0;
    }

    public void push(E e) {
        if (top == data.length) resize(data.length * 2);
        data[top++] = e;
    }

    @SuppressWarnings("unchecked")
    public E pop() {
        if (top == 0) throw new NoSuchElementException("stack is empty");
        E val = (E) data[--top];
        data[top] = null; // help GC
        return val;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (top == 0) throw new NoSuchElementException("stack is empty");
        return (E) data[top - 1];
    }

    public int size() { return top; }
    public boolean isEmpty() { return top == 0; }

    private void resize(int newCap) {
        Object[] nd = new Object[newCap];
        System.arraycopy(data, 0, nd, 0, top);
        data = nd;
    }
}

/** 链表实现：栈顶在链表头，push/pop 都是 O(1) */
class LinkedStack<E> implements MyStack<E> {
    private static class Node<E> {
        E val;
        Node<E> next;
        Node(E v, Node<E> n) { val = v; next = n; }
    }
    private Node<E> head;
    private int size;

    public void push(E e) {
        head = new Node<>(e, head);
        size++;
    }
    public E pop() {
        if (head == null) throw new NoSuchElementException("stack is empty");
        E v = head.val;
        head = head.next;
        size--;
        return v;
    }
    public E peek() {
        if (head == null) throw new NoSuchElementException("stack is empty");
        return head.val;
    }
    public int size() { return size; }
    public boolean isEmpty() { return head == null; }
}

/** 演示主类 */
class StackImpl {
    public static void main(String[] args) {
        System.out.println("=== ArrayStack 演示 ===");
        demoStack(new ArrayStack<>());

        System.out.println("=== LinkedStack 演示 ===");
        demoStack(new LinkedStack<>());

        System.out.println("=== 括号匹配 ===");
        String[] brackets = {"{[()()]}", "{[(])}", "((()))", "(()", "", "}"};
        for (String s : brackets) {
            System.out.println("\"" + s + "\" -> " + bracketMatch(s));
        }

        System.out.println("=== 后缀表达式求值 ===");
        String[] exprs = {
            "3 4 +",
            "3 4 + 5 *",
            "10 2 3 + *",
            "5 1 2 + 4 * + 3 -"
        };
        for (String expr : exprs) {
            System.out.println("\"" + expr + "\" = " + evalPostfix(expr));
        }

        System.out.println("=== 函数调用模拟 ===");
        simulateCallStack();
    }

    static void demoStack(MyStack<Integer> s) {
        s.push(10); s.push(20); s.push(30);
        System.out.println("push: 10 20 30");
        System.out.println("peek: " + s.peek());
        System.out.println("pop: " + s.pop());
        System.out.println("pop: " + s.pop());
        System.out.println("size: " + s.size());
        System.out.println("isEmpty: " + s.isEmpty());
        System.out.println("pop: " + s.pop());
        System.out.println("isEmpty: " + s.isEmpty());
    }

    /** 括号匹配：遇到左括号入栈，右括号出栈比对 */
    static boolean bracketMatch(String s) {
        ArrayStack<Character> st = new ArrayStack<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                st.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (st.isEmpty()) return false;
                char top = st.pop();
                if (!match(top, c)) return false;
            }
        }
        return st.isEmpty();
    }

    static boolean match(char open, char close) {
        return (open == '(' && close == ')')
            || (open == '[' && close == ']')
            || (open == '{' && close == '}');
    }

    /** 后缀表达式（逆波兰）求值：数字入栈，运算符弹两个算完入栈 */
    static int evalPostfix(String expr) {
        ArrayStack<Integer> st = new ArrayStack<>();
        String[] toks = expr.trim().split("\\s+");
        for (String t : toks) {
            if (t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/")) {
                int b = st.pop();
                int a = st.pop();
                st.push(switch (t) {
                    case "+" -> a + b;
                    case "-" -> a - b;
                    case "*" -> a * b;
                    case "/" -> a / b;
                    default -> throw new IllegalStateException(t);
                });
            } else {
                st.push(Integer.parseInt(t));
            }
        }
        return st.pop();
    }

    /** 用栈模拟函数调用过程：call 入栈，return 出栈 */
    static void simulateCallStack() {
        ArrayStack<String> callStack = new ArrayStack<>();
        callStack.push("main()");
        System.out.println("call main()");

        callStack.push("foo(3)");
        System.out.println("  call foo(3)");

        System.out.println("    n=3, calling bar");
        callStack.push("bar(3)");
        System.out.println("    call bar(3)");

        System.out.println("      n=3, returning 6");
        callStack.pop();
        System.out.println("    back from bar, result=6");

        System.out.println("    n=3 done, returning 6");
        callStack.pop();
        System.out.println("  back from foo, result=6");

        callStack.pop();
        System.out.println("main() done, result=6");
    }
}
