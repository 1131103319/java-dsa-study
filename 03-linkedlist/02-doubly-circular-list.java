// 双向链表与循环链表手写实现
// 双向链表：每个节点有 prev 和 next，支持双向遍历。
// 循环链表：尾节点的 next 指回头节点，形成环。
// 预期输出:
// == DoublyLinkedList ==
// forward: 1 <-> 2 <-> 3 <-> null
// backward: 3 <-> 2 <-> 1 <-> null
// after addFirst 0: 0 <-> 1 <-> 2 <-> 3 <-> null
// after removeValue 2: 0 <-> 1 <-> 3 <-> null
// get(2): 3
// size: 3
// == CircularLinkedList ==
// forward 8 steps from head: 1 2 3 1 2 3 1 2
// size: 3
// after addLast 4: 1 2 3 4 1 2
// after removeValue 1: 2 3 4 2 3 4
// DOUBLY_CIRCULAR_OK

class DoublyCircularList {

    // ==================== 双向链表 ====================
    static class DNode {
        int val;
        DNode prev, next;
        DNode(int v) { val = v; }
    }

    static class DoublyLinkedList {
        DNode head;
        int size;

        void addFirst(int v) {
            DNode n = new DNode(v);
            if (head == null) { head = n; }
            else {
                n.next = head;       // 新节点接旧头
                head.prev = n;       // 旧头的 prev 指向新节点
                head = n;            // head 更新
            }
            size++;
        }

        void addLast(int v) {
            DNode n = new DNode(v);
            if (head == null) { head = n; }
            else {
                DNode cur = head;
                while (cur.next != null) cur = cur.next;
                cur.next = n;        // ① 旧尾的 next 指向新节点
                n.prev = cur;        // ② 新节点的 prev 指向旧尾
            }
            size++;
        }

        boolean removeValue(int v) {
            DNode cur = head;
            while (cur != null && cur.val != v) cur = cur.next;
            if (cur == null) return false;
            if (cur.prev != null) cur.prev.next = cur.next;  else head = cur.next;
            if (cur.next != null) cur.next.prev = cur.prev;
            size--;
            return true;
        }

        int get(int idx) {
            DNode cur = head;
            for (int i = 0; i < idx; i++) cur = cur.next;
            return cur.val;
        }

        String forward() {
            StringBuilder sb = new StringBuilder();
            DNode cur = head;
            while (cur != null) { sb.append(cur.val).append(" <-> "); cur = cur.next; }
            return sb.append("null").toString();
        }

        String backward() {
            StringBuilder sb = new StringBuilder();
            if (head == null) return "null";
            DNode cur = head;
            while (cur.next != null) cur = cur.next;   // 先到尾
            while (cur != null) { sb.append(cur.val).append(" <-> "); cur = cur.prev; }
            return sb.append("null").toString();
        }
    }

    // ==================== 单向循环链表 ====================
    static class CircularLinkedList {
        Node head;
        int size;

        void addLast(int v) {
            Node n = new Node(v);
            if (head == null) {
                head = n;
                n.next = head;   // 自己指向自己
            } else {
                Node tail = head;
                while (tail.next != head) tail = tail.next;  // 找尾（next==head）
                tail.next = n;
                n.next = head;   // 新尾指回头
            }
            size++;
        }

        boolean removeValue(int v) {
            if (head == null) return false;
            // 特殊处理：删头
            if (head.val == v) {
                if (size == 1) { head = null; size--; return true; }
                Node tail = head;
                while (tail.next != head) tail = tail.next;  // 找尾
                head = head.next;       // 头后移
                tail.next = head;       // 尾指向新头
                size--;
                return true;
            }
            Node prev = head;
            while (prev.next != head && prev.next.val != v) prev = prev.next;
            if (prev.next == head) return false;  // 没找到
            prev.next = prev.next.next;           // 跳过目标
            size--;
            return true;
        }

        // 从 head 开始走 steps 步，打印每个节点的值
        String traverse(int steps) {
            if (head == null) return "";
            StringBuilder sb = new StringBuilder();
            Node cur = head;
            for (int i = 0; i < steps; i++) {
                sb.append(cur.val).append(" ");
                cur = cur.next;
            }
            return sb.toString().trim();
        }
    }

    static class Node { int val; Node next; Node(int v){val=v;} }

    public static void main(String[] args) {
        // ---- 双向链表 ----
        System.out.println("== DoublyLinkedList ==");
        DoublyLinkedList dl = new DoublyLinkedList();
        dl.addLast(1); dl.addLast(2); dl.addLast(3);
        System.out.println("forward: " + dl.forward());
        System.out.println("backward: " + dl.backward());
        dl.addFirst(0);
        System.out.println("after addFirst 0: " + dl.forward());
        dl.removeValue(2);
        System.out.println("after removeValue 2: " + dl.forward());
        System.out.println("get(2): " + dl.get(2));
        System.out.println("size: " + dl.size);

        // ---- 循环链表 ----
        System.out.println("== CircularLinkedList ==");
        CircularLinkedList cl = new CircularLinkedList();
        cl.addLast(1); cl.addLast(2); cl.addLast(3);
        System.out.println("forward 8 steps from head: " + cl.traverse(8));
        System.out.println("size: " + cl.size);
        cl.addLast(4);
        System.out.println("after addLast 4: " + cl.traverse(6));
        cl.removeValue(1);
        System.out.println("after removeValue 1: " + cl.traverse(6));

        System.out.println("DOUBLY_CIRCULAR_OK");
    }
}
