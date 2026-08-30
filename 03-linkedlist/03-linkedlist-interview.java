// 链表面试题：反转 / 环检测 / 合并 / 中间节点
// 预期输出:
// == Reverse ==
// original: 1 -> 2 -> 3 -> 4 -> 5 -> null
// reversed: 5 -> 4 -> 3 -> 2 -> 1 -> null
// == Cycle Detection ==
// hasCycle (no loop): false
// hasCycle (with loop): true
// cycleStart: 3
// == Merge Two Sorted ==
// merged: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null
// == Middle Node ==
// middle of 1..5: 3
// middle of 1..6: 4
// INTERVIEW_OK

class LinkedListInterview {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // ---- 工具：数组转链表 ----
    static Node fromArray(int[] a) {
        Node dummy = new Node(0), cur = dummy;
        for (int v : a) { cur.next = new Node(v); cur = cur.next; }
        return dummy.next;
    }

    // ---- 工具：打印链表 ----
    static String print(Node head) {
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        while (cur != null) { sb.append(cur.val).append(" -> "); cur = cur.next; }
        return sb.append("null").toString();
    }

    // ==================== 1. 反转链表（迭代）====================
    static Node reverse(Node head) {
        Node prev = null, cur = head;
        while (cur != null) {
            Node next = cur.next;   // ① 暂存后继
            cur.next = prev;        // ② 当前指向前驱（反转方向）
            prev = cur;             // ③ 前驱前进
            cur = next;             // ④ 当前前进
        }
        return prev;                // prev 就是新头
    }

    // ==================== 2. 环检测（Floyd 快慢指针）====================
    static boolean hasCycle(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;          // 慢走1步
            fast = fast.next.next;     // 快走2步
            if (slow == fast) return true;   // 相遇则有环
        }
        return false;                  // fast 到 null，无环
    }

    // ---- 找环入口 ----
    static Node cycleStart(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {            // 相遇
                Node p = head;             // 从头出发
                while (p != slow) {        // 再走同样距离必在入口相遇
                    p = p.next;
                    slow = slow.next;
                }
                return p;
            }
        }
        return null;                       // 无环
    }

    // ==================== 3. 合并两个有序链表 ====================
    static Node mergeSorted(Node a, Node b) {
        Node dummy = new Node(0), cur = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { cur.next = a; a = a.next; }
            else                 { cur.next = b; b = b.next; }
            cur = cur.next;
        }
        cur.next = (a != null) ? a : b;    // 接上剩余
        return dummy.next;
    }

    // ==================== 4. 找中间节点（快慢指针）====================
    static Node middleNode(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;    // fast 到尾时 slow 在中间
    }

    public static void main(String[] args) {
        // ---- 1. 反转 ----
        System.out.println("== Reverse ==");
        Node list = fromArray(new int[]{1, 2, 3, 4, 5});
        System.out.println("original: " + print(list));
        Node rev = reverse(list);
        System.out.println("reversed: " + print(rev));

        // ---- 2. 环检测 ----
        System.out.println("== Cycle Detection ==");
        Node noCycle = fromArray(new int[]{1, 2, 3, 4, 5});
        System.out.println("hasCycle (no loop): " + hasCycle(noCycle));

        // 构造带环链表：1->2->3->4->5->3（5 指回 3）
        Node withCycle = fromArray(new int[]{1, 2, 3, 4, 5});
        Node n3 = withCycle.next.next;           // 值为 3 的节点
        Node n5 = n3.next.next;                  // 值为 5 的节点
        n5.next = n3;                             // 5 指回 3，形成环
        System.out.println("hasCycle (with loop): " + hasCycle(withCycle));
        Node start = cycleStart(withCycle);
        System.out.println("cycleStart: " + (start != null ? start.val : "null"));

        // ---- 3. 合并 ----
        System.out.println("== Merge Two Sorted ==");
        Node a = fromArray(new int[]{1, 3, 5});
        Node b = fromArray(new int[]{2, 4, 6});
        Node merged = mergeSorted(a, b);
        System.out.println("merged: " + print(merged));

        // ---- 4. 中间节点 ----
        System.out.println("== Middle Node ==");
        Node odd = fromArray(new int[]{1, 2, 3, 4, 5});
        System.out.println("middle of 1..5: " + middleNode(odd).val);     // 3
        Node even = fromArray(new int[]{1, 2, 3, 4, 5, 6});
        System.out.println("middle of 1..6: " + middleNode(even).val);    // 4（偏右）

        System.out.println("INTERVIEW_OK");
    }
}
