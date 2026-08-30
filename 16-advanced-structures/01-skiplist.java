import java.util.Random;

/**
 * 跳表 SkipList —— 实现与复杂度分析
 *
 * 跳表通过多级索引链表实现 O(log n) 的查找/插入/删除，
 * 是平衡树的概率替代方案（Redis 有序集合 zset 的底层实现之一）。
 *
 * 核心思想：在有序链表之上叠加多级"快车道"。每个节点以概率 p 向上晋升一层。
 * 期望层高 O(log n)，查找时从最高层向右向下逼近目标。
 *
 * 预期输出:
 * 插入: [3, 1, 7, 5, 9, 2, 8, 4, 6, 10]
 * 跳表结构 (从高层到底层):
 * L3: 9 -> NIL
 * L2: 4 -> 7 -> 9 -> NIL
 * L1: 4 -> 6 -> 7 -> 8 -> 9 -> 10 -> NIL
 * L0: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 9 -> 10 -> NIL
 * 有序遍历: 1 2 3 4 5 6 7 8 9 10 
 *
 * 查找:
 *   search(5) = true
 *   search(11) = false
 *   search(1) = true
 *   search(10) = true
 *
 * 删除 5 和 10:
 * 跳表结构 (从高层到底层):
 * L3: 9 -> NIL
 * L2: 4 -> 7 -> 9 -> NIL
 * L1: 4 -> 6 -> 7 -> 8 -> 9 -> NIL
 * L0: 1 -> 2 -> 3 -> 4 -> 6 -> 7 -> 8 -> 9 -> NIL
 * 有序遍历: 1 2 3 4 6 7 8 9 
 */
class SkipList {

    static final double P = 0.5; // 晋升概率
    static final int MAX_LEVEL = 16;
    final Node head = new Node(Integer.MIN_VALUE, MAX_LEVEL);
    int level = 1; // 当前最高有效层
    final Random rand = new Random(42); // 固定种子，保证可复现

    static class Node {
        int val;
        Node[] forward; // forward[i] = 第 i 层的下一个节点
        Node(int val, int level) {
            this.val = val;
            this.forward = new Node[level];
        }
    }

    int randomLevel() {
        int lvl = 1;
        while (rand.nextDouble() < P && lvl < MAX_LEVEL) lvl++;
        return lvl;
    }

    boolean search(int target) {
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.forward[i] != null && cur.forward[i].val < target)
                cur = cur.forward[i];
        }
        cur = cur.forward[0];
        return cur != null && cur.val == target;
    }

    void insert(int val) {
        Node[] update = new Node[MAX_LEVEL];
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.forward[i] != null && cur.forward[i].val < val)
                cur = cur.forward[i];
            update[i] = cur;
        }
        int lvl = randomLevel();
        if (lvl > level) {
            for (int i = level; i < lvl; i++) update[i] = head;
            level = lvl;
        }
        Node node = new Node(val, lvl);
        for (int i = 0; i < lvl; i++) {
            node.forward[i] = update[i].forward[i];
            update[i].forward[i] = node;
        }
    }

    boolean delete(int val) {
        Node[] update = new Node[MAX_LEVEL];
        Node cur = head;
        for (int i = level - 1; i >= 0; i--) {
            while (cur.forward[i] != null && cur.forward[i].val < val)
                cur = cur.forward[i];
            update[i] = cur;
        }
        cur = cur.forward[0];
        if (cur == null || cur.val != val) return false;
        for (int i = 0; i < level; i++) {
            if (update[i].forward[i] != cur) break;
            update[i].forward[i] = cur.forward[i];
        }
        while (level > 1 && head.forward[level - 1] == null) level--;
        return true;
    }

    void printStructure() {
        System.out.println("跳表结构 (从高层到底层):");
        for (int i = level - 1; i >= 0; i--) {
            System.out.printf("L%d: ", i);
            Node cur = head.forward[i];
            while (cur != null) {
                System.out.print(cur.val + " -> ");
                cur = cur.forward[i];
            }
            System.out.println("NIL");
        }
    }

    void printSorted() {
        System.out.print("有序遍历: ");
        Node cur = head.forward[0];
        while (cur != null) {
            System.out.print(cur.val + " ");
            cur = cur.forward[0];
        }
        System.out.println();
    }

    public static void main(String[] args) {
        SkipList sl = new SkipList();
        int[] data = {3, 1, 7, 5, 9, 2, 8, 4, 6, 10};
        System.out.println("插入: " + java.util.Arrays.toString(data));
        for (int x : data) sl.insert(x);
        sl.printStructure();
        sl.printSorted();

        System.out.println("\n查找:");
        for (int x : new int[]{5, 11, 1, 10})
            System.out.println("  search(" + x + ") = " + sl.search(x));

        System.out.println("\n删除 5 和 10:");
        sl.delete(5);
        sl.delete(10);
        sl.printStructure();
        sl.printSorted();
    }
}
