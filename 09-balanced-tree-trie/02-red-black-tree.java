import java.util.*;

/**
 * ch09-02: 红黑树原理 (2-3-4树对应 / 旋转 / 染色) — 理论 + 骨架实现
 *
 * 手写红黑树插入 (左旋/右旋/三情况修复) + 性质验证 + 与 2-3-4 树的对应关系演示。
 * 删除逻辑复杂, 本文件聚焦插入修复骨架, 删除作为练习。
 */
class RedBlackTree {

    static final boolean RED = true;
    static final boolean BLACK = false;

    static class Node {
        int val;
        boolean color;
        Node left, right, parent;
        Node(int val) { this.val = val; this.color = RED; } // 新节点默认红色
    }

    Node root;
    final Node NIL; // 哨兵叶子节点 (黑色)

    RedBlackTree() {
        NIL = new Node(0);
        NIL.color = BLACK;
        NIL.left = NIL.right = NIL.parent = NIL;
        root = NIL;
    }

    // ===== 左旋 =====
    //    x                y
    //   / \     →       / \
    //  a   y           x   c
    //     / \         / \
    //    b   c       a   b
    void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == NIL) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    // ===== 右旋 =====
    //      y            x
    //     / \   →     / \
    //    x   c       a   y
    //   / \             / \
    //  a   b           b   c
    void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != NIL) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == NIL) root = x;
        else if (y == y.parent.left) y.parent.left = x;
        else y.parent.right = x;
        x.right = y;
        y.parent = x;
    }

    // ===== 插入 =====
    void insert(int val) {
        Node z = new Node(val);
        z.left = NIL;
        z.right = NIL;

        Node y = NIL;
        Node x = root;
        while (x != NIL) {
            y = x;
            if (z.val < x.val) x = x.left;
            else if (z.val > x.val) x = x.right;
            else return; // 重复值不插入
        }
        z.parent = y;
        if (y == NIL) root = z;
        else if (z.val < y.val) y.left = z;
        else y.right = z;

        insertFixup(z);
    }

    // ===== 插入修复 (三情况循环) =====
    void insertFixup(Node z) {
        // 当 z 的父节点是红色时, 违反"红节点不能有红孩子"性质, 需修复
        while (z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right; // 叔叔节点
                if (uncle.color == RED) {
                    // 情况1: 叔叔是红色 → 父和叔染黑, 祖父染红, z上移到祖父
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // 情况2: 叔叔黑色, z是右孩子 → 左旋父, 转成情况3
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // 情况3: 叔叔黑色, z是左孩子 → 父染黑, 祖父染红, 右旋祖父
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // 镜像 (父是右孩子)
                Node uncle = z.parent.parent.left;
                if (uncle.color == RED) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK; // 根永远黑色
    }

    // ===== 中序遍历 (带颜色标记) =====
    void inOrder(Node node, List<String> res) {
        if (node == NIL) return;
        inOrder(node.left, res);
        res.add(node.val + (node.color == RED ? "(R)" : "(B)"));
        inOrder(node.right, res);
    }

    List<String> inOrder() {
        List<String> res = new ArrayList<>();
        inOrder(root, res);
        return res;
    }

    // ===== 层序遍历 (带颜色) =====
    String levelOrder() {
        if (root == NIL) return "[]";
        StringBuilder sb = new StringBuilder();
        Queue<Node> q = new LinkedList<>();
        q.offer(root);
        while (!q.isEmpty()) {
            Node n = q.poll();
            sb.append(n.val).append(n.color == RED ? "(R) " : "(B) ");
            if (n.left != NIL) q.offer(n.left);
            if (n.right != NIL) q.offer(n.right);
        }
        return sb.toString().trim();
    }

    // ===== 计算黑高 (根到任一叶子路径上的黑色节点数, 不含根) =====
    int blackHeight() {
        int cnt = 0;
        Node node = root;
        while (node != NIL) {
            if (node.color == BLACK) cnt++;
            node = node.left;
        }
        return cnt; // 含 NIL 叶子的黑色, NIL 本身黑色
    }

    // ===== 验证红黑性质 =====
    int verify(Node node) {
        if (node == NIL) return 1; // NIL 是黑色, 黑高贡献1
        // 性质4: 红节点的孩子必须黑色
        if (node.color == RED) {
            if (node.left.color == RED || node.right.color == RED) {
                System.out.println("  违反性质4: 红节点 " + node.val + " 有红孩子");
                return -1;
            }
        }
        int lh = verify(node.left);
        int rh = verify(node.right);
        if (lh == -1 || rh == -1) return -1;
        // 性质5: 左右黑高相等
        if (lh != rh) {
            System.out.println("  违反性质5: 节点 " + node.val + " 左黑高=" + lh + " 右黑高=" + rh);
            return -1;
        }
        return lh + (node.color == BLACK ? 1 : 0);
    }

    boolean isValid() {
        if (root == NIL) return true;
        // 性质2: 根是黑色
        if (root.color != BLACK) {
            System.out.println("  违反性质2: 根不是黑色");
            return false;
        }
        return verify(root) != -1;
    }

    // ===== 横向打印 (带颜色) =====
    void printTree(Node node, int depth, StringBuilder sb) {
        if (node == NIL) return;
        printTree(node.right, depth + 1, sb);
        for (int i = 0; i < depth; i++) sb.append("        ");
        sb.append(node.val).append(node.color == RED ? "(R)" : "(B)").append("\n");
        printTree(node.left, depth + 1, sb);
    }

    String treeString() {
        StringBuilder sb = new StringBuilder();
        printTree(root, 0, sb);
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("===== 1. 红黑树插入演示 (顺序插入 10,20,30,15,25,5,1) =====");
        RedBlackTree rbt = new RedBlackTree();
        int[] vals = {10, 20, 30, 15, 25, 5, 1};
        for (int v : vals) {
            rbt.insert(v);
            System.out.println("插入 " + v + " → 中序: " + rbt.inOrder());
        }
        System.out.println("\n最终层序: " + rbt.levelOrder());
        System.out.println("黑高: " + rbt.blackHeight());
        System.out.println("验证红黑性质: " + (rbt.isValid() ? "PASS" : "FAIL"));
        System.out.println("树结构(横向, R=红 B=黑):");
        System.out.print(rbt.treeString());

        System.out.println("\n===== 2. 顺序插入 1~15 (BST 退化, 红黑树保持平衡) =====");
        RedBlackTree rbt2 = new RedBlackTree();
        for (int v = 1; v <= 15; v++) rbt2.insert(v);
        System.out.println("中序: " + rbt2.inOrder());
        System.out.println("层序: " + rbt2.levelOrder());
        System.out.println("黑高: " + rbt2.blackHeight());
        // 红黑树高度 <= 2*log2(n+1), 15个节点高度应 <= 8, 实际通常 4~5
        int h = treeHeight(rbt2.root, rbt2.NIL);
        System.out.println("树高: " + h + " (BST退化为15, 红黑树远小于此)");
        System.out.println("验证红黑性质: " + (rbt2.isValid() ? "PASS" : "FAIL"));

        System.out.println("\n===== 3. 红黑树与 2-3-4 树对应关系 =====");
        System.out.println("2-3-4树节点 → 红黑树表示:");
        System.out.println("  2节点(单key)  → 1个黑节点");
        System.out.println("  3节点(双key)  → 1黑 + 1红 (红在孩子方向)");
        System.out.println("  4节点(三key)  → 1黑 + 2红 (黑根+两红孩子)");
        System.out.println();
        System.out.println("插入修复三情况 = 2-3-4 树的裂变:");
        System.out.println("  情况1(叔红): 4节点溢出 → 中间key上提, 父叔变黑祖父变红 = 裂变");
        System.out.println("  情况2(叔黑,内侧): 旋转变为情况3的形态");
        System.out.println("  情况3(叔黑,外侧): 染色+旋转 = 等价于2-3-4树中调整方向");
        System.out.println();
        System.out.println("示例: 上面的1~7树, 黑节点构成2-3-4树骨架:");
        System.out.println("  层序中所有(B)节点即2-3-4树的有效节点");
        System.out.println("  (R)节点是附属在父黑节点上的, 表示3/4节点的额外key");
    }

    static int treeHeight(Node node, Node NIL) {
        if (node == NIL) return 0;
        return 1 + Math.max(treeHeight(node.left, NIL), treeHeight(node.right, NIL));
    }
}
// 预期输出:
// ===== 1. 红黑树插入演示 (顺序插入 10,20,30,15,25,5,1) =====
// 插入 10 → 中序: [10(B)]
// 插入 20 → 中序: [10(B), 20(R)]
// 插入 30 → 中序: [10(R), 20(B), 30(R)]
// 插入 15 → 中序: [10(B), 15(R), 20(B), 30(B)]
// 插入 25 → 中序: [10(B), 15(R), 20(B), 25(R), 30(B)]
// 插入 5 → 中序: [5(R), 10(B), 15(R), 20(B), 25(R), 30(B)]
// 插入 1 → 中序: [1(R), 5(B), 10(R), 15(B), 20(B), 25(R), 30(B)]
//
// 最终层序: 20(B) 10(R) 30(B) 5(B) 15(B) 25(R) 1(R)
// 黑高: 2
// 验证红黑性质: PASS
// 树结构(横向, R=红 B=黑):
//         30(B)
//                 25(R)
// 20(B)
//                 15(B)
//         10(R)
//                 5(B)
//                         1(R)
//
// ===== 2. 顺序插入 1~15 (BST 退化, 红黑树保持平衡) =====
// 中序: [1(B), 2(B), 3(B), 4(B), 5(B), 6(B), 7(B), 8(R), 9(B), 10(B), 11(B), 12(R), 13(R), 14(B), 15(R)]
// 层序: 4(B) 2(B) 8(R) 1(B) 3(B) 6(B) 10(B) 5(B) 7(B) 9(B) 12(R) 11(B) 14(B) 13(R) 15(R)
// 黑高: 3
// 树高: 6 (BST退化为15, 红黑树远小于此)
// 验证红黑性质: PASS
//
// ===== 3. 红黑树与 2-3-4 树对应关系 =====
// 2-3-4树节点 → 红黑树表示:
//   2节点(单key)  → 1个黑节点
//   3节点(双key)  → 1黑 + 1红 (红在孩子方向)
//   4节点(三key)  → 1黑 + 2红 (黑根+两红孩子)
//
// 插入修复三情况 = 2-3-4 树的裂变:
//   情况1(叔红): 4节点溢出 → 中间key上提, 父叔变黑祖父变红 = 裂变
//   情况2(叔黑,内侧): 旋转变为情况3的形态
//   情况3(叔黑,外侧): 染色+旋转 = 等价于2-3-4树中调整方向
//
// 示例: 上面的1~7树, 黑节点构成2-3-4树骨架:
//   层序中所有(B)节点即2-3-4树的有效节点
//   (R)节点是附属在父黑节点上的, 表示3/4节点的额外key
