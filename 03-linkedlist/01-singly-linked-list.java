// 单向链表手写实现：增删改查 + 遍历
// 不使用 java.util.LinkedList，从零用 Node 实现。
// 预期输出:
// after addLast 1..4: 1 -> 2 -> 3 -> 4 -> null
// after addFirst 0: 0 -> 1 -> 2 -> 3 -> 4 -> null
// size: 5
// get(2): 2
// indexOf 3: 3
// contains 5: false
// after set(2, 99): 0 -> 1 -> 99 -> 3 -> 4 -> null
// after removeFirst: 1 -> 99 -> 3 -> 4 -> null
// after removeValue 99: 1 -> 3 -> 4 -> null
// after insert at 1: 1 -> 77 -> 3 -> 4 -> null
// after removeLast: 1 -> 77 -> 3 -> null
// size: 3
// SINGLY_LL_OK

class SinglyLinkedList {

    // ---- 节点定义 ----
    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    private Node head;   // 头指针
    private int size;

    int size() { return size; }

    // ---- 头插 O(1) ----
    void addFirst(int v) {
        Node n = new Node(v);
        n.next = head;
        head = n;
        size++;
    }

    // ---- 尾插 O(n) ----
    void addLast(int v) {
        Node n = new Node(v);
        if (head == null) { head = n; }
        else {
            Node cur = head;
            while (cur.next != null) cur = cur.next;   // 走到最后
            cur.next = n;
        }
        size++;
    }

    // ---- 任意位置插入 O(n) ----
    void add(int idx, int v) {
        if (idx < 0 || idx > size) throw new IndexOutOfBoundsException(idx);
        if (idx == 0) { addFirst(v); return; }
        Node prev = head;
        for (int i = 0; i < idx - 1; i++) prev = prev.next;  // 找到前驱
        Node n = new Node(v);
        n.next = prev.next;     // 新节点先接后段
        prev.next = n;          // 前驱再接新节点
        size++;
    }

    // ---- 查 ----
    int get(int idx) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException(idx);
        Node cur = head;
        for (int i = 0; i < idx; i++) cur = cur.next;
        return cur.val;
    }

    int indexOf(int v) {
        Node cur = head;
        int i = 0;
        while (cur != null) {
            if (cur.val == v) return i;
            cur = cur.next;
            i++;
        }
        return -1;
    }

    boolean contains(int v) { return indexOf(v) >= 0; }

    // ---- 改 ----
    void set(int idx, int v) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException(idx);
        Node cur = head;
        for (int i = 0; i < idx; i++) cur = cur.next;
        cur.val = v;
    }

    // ---- 删头 O(1) ----
    int removeFirst() {
        if (head == null) throw new IllegalStateException("empty");
        int v = head.val;
        head = head.next;     // 头指针跳过第一个
        size--;
        return v;
    }

    // ---- 删尾 O(n) ----
    int removeLast() {
        if (head == null) throw new IllegalStateException("empty");
        if (head.next == null) { int v = head.val; head = null; size--; return v; }
        Node prev = head;
        while (prev.next.next != null) prev = prev.next;  // 找到倒数第二个
        int v = prev.next.val;
        prev.next = null;
        size--;
        return v;
    }

    // ---- 按值删（第一个匹配）----
    boolean removeValue(int v) {
        if (head == null) return false;
        if (head.val == v) { head = head.next; size--; return true; }
        Node prev = head;
        while (prev.next != null && prev.next.val != v) prev = prev.next;
        if (prev.next == null) return false;
        prev.next = prev.next.next;   // 跳过目标节点
        size--;
        return true;
    }

    // ---- 打印 ----
    String content() {
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        while (cur != null) {
            sb.append(cur.val).append(" -> ");
            cur = cur.next;
        }
        return sb.append("null").toString();
    }

    public static void main(String[] args) {
        SinglyLinkedList list = new SinglyLinkedList();
        for (int i = 1; i <= 4; i++) list.addLast(i);
        System.out.println("after addLast 1..4: " + list.content());

        list.addFirst(0);
        System.out.println("after addFirst 0: " + list.content());
        System.out.println("size: " + list.size());

        System.out.println("get(2): " + list.get(2));
        System.out.println("indexOf 3: " + list.indexOf(3));
        System.out.println("contains 5: " + list.contains(5));

        list.set(2, 99);
        System.out.println("after set(2, 99): " + list.content());

        list.removeFirst();
        System.out.println("after removeFirst: " + list.content());

        list.removeValue(99);
        System.out.println("after removeValue 99: " + list.content());

        list.add(1, 77);
        System.out.println("after insert at 1: " + list.content());

        list.removeLast();
        System.out.println("after removeLast: " + list.content());

        System.out.println("size: " + list.size());
        System.out.println("SINGLY_LL_OK");
    }
}
