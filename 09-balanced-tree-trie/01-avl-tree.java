import java.util.*;

/**
 * ch09-01: AVL 树原理与实现
 *
 * 手写 AVL 自平衡二叉搜索树: LL/RR/LR/RL 四种旋转 + 插入 + 删除 + 高度/平衡因子追踪。
 */
class AvlTree {

    static class Node {
        int val;
        int height;
        Node left, right;
        Node(int val) { this.val = val; this.height = 1; }
    }

    Node root;

    // ===== 高度与平衡因子 =====
    int height(Node n) { return n == null ? 0 : n.height; }

    int balanceFactor(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // ===== 右旋 (处理 LL 型失衡) =====
    //       y              x
    //      / \            / \
    //     x   T3  →     T1   y
    //    / \                 / \
    //   T1  T2             T2  T3
    Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    // ===== 左旋 (处理 RR 型失衡) =====
    //     x                  y
    //    / \                / \
    //   T1  y      →       x   T3
    //      / \            / \
    //     T2  T3         T1  T2
    Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // ===== 插入 (递归 + 自底向上平衡) =====
    Node insert(Node node, int val) {
        if (node == null) return new Node(val);
        if (val < node.val) {
            node.left = insert(node.left, val);
        } else if (val > node.val) {
            node.right = insert(node.right, val);
        } else {
            return node; // 重复值不插入
        }

        updateHeight(node);
        int bf = balanceFactor(node);

        // LL: 左子树高, 且新值插入到左子树的左子树
        if (bf > 1 && val < node.left.val) return rotateRight(node);
        // RR: 右子树高, 且新值插入到右子树的右子树
        if (bf < -1 && val > node.right.val) return rotateLeft(node);
        // LR: 左子树高, 且新值插入到左子树的右子树 → 先左旋左子, 再右旋自身
        if (bf > 1 && val > node.left.val) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // RL: 右子树高, 且新值插入到右子树的左子树 → 先右旋右子, 再左旋自身
        if (bf < -1 && val < node.right.val) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    void insert(int val) { root = insert(root, val); }

    // ===== 删除 (递归 + 自底向上平衡) =====
    Node delete(Node node, int val) {
        if (node == null) return null;
        if (val < node.val) {
            node.left = delete(node.left, val);
        } else if (val > node.val) {
            node.right = delete(node.right, val);
        } else {
            // 找到目标节点
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            // 两个子节点: 用右子树最小值替换
            Node minNode = minValueNode(node.right);
            node.val = minNode.val;
            node.right = delete(node.right, minNode.val);
        }

        updateHeight(node);
        int bf = balanceFactor(node);

        // 重新平衡 (注意: 删除时用子树平衡因子判断方向)
        if (bf > 1 && balanceFactor(node.left) >= 0) return rotateRight(node);   // LL
        if (bf > 1 && balanceFactor(node.left) < 0) {                            // LR
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (bf < -1 && balanceFactor(node.right) <= 0) return rotateLeft(node);  // RR
        if (bf < -1 && balanceFactor(node.right) > 0) {                          // RL
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    void delete(int val) { root = delete(root, val); }

    Node minValueNode(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // ===== 中序遍历 =====
    void inOrderHelper(Node node, List<Integer> res) {
        if (node == null) return;
        inOrderHelper(node.left, res);
        res.add(node.val);
        inOrderHelper(node.right, res);
    }

    List<Integer> inOrder() {
        List<Integer> res = new ArrayList<>();
        inOrderHelper(root, res);
        return res;
    }

    // ===== 横向打印树 (含高度) =====
    void printTree(Node node, int depth, StringBuilder sb) {
        if (node == null) return;
        printTree(node.right, depth + 1, sb);
        for (int i = 0; i < depth; i++) sb.append("    ");
        sb.append(node.val).append("(h=").append(node.height).append(")\n");
        printTree(node.left, depth + 1, sb);
    }

    String treeString() {
        StringBuilder sb = new StringBuilder();
        printTree(root, 0, sb);
        return sb.toString();
    }

    // ===== 层序遍历 (带平衡因子) =====
    String levelOrderBF() {
        if (root == null) return "[]";
        StringBuilder sb = new StringBuilder();
        Queue<Node> q = new LinkedList<>();
        q.offer(root);
        while (!q.isEmpty()) {
            Node n = q.poll();
            sb.append(n.val).append("[bf=").append(balanceFactor(n)).append("] ");
            if (n.left != null) q.offer(n.left);
            if (n.right != null) q.offer(n.right);
        }
        return sb.toString().trim();
    }

    // ===== 验证 AVL 性质 (任意节点 |bf| <= 1) =====
    boolean isAVL(Node node) {
        if (node == null) return true;
        if (Math.abs(balanceFactor(node)) > 1) return false;
        return isAVL(node.left) && isAVL(node.right);
    }

    boolean isAVL() { return isAVL(root); }

    public static void main(String[] args) {
        System.out.println("===== 1. LL 旋转演示 (插入 30, 20, 10) =====");
        AvlTree t1 = new AvlTree();
        for (int v : new int[]{30, 20, 10}) t1.insert(v);
        System.out.println("中序: " + t1.inOrder());
        System.out.println("层序(含平衡因子): " + t1.levelOrderBF());
        System.out.println("是AVL: " + t1.isAVL());

        System.out.println("\n===== 2. RR 旋转演示 (插入 10, 20, 30) =====");
        AvlTree t2 = new AvlTree();
        for (int v : new int[]{10, 20, 30}) t2.insert(v);
        System.out.println("中序: " + t2.inOrder());
        System.out.println("层序(含平衡因子): " + t2.levelOrderBF());
        System.out.println("是AVL: " + t2.isAVL());

        System.out.println("\n===== 3. LR 旋转演示 (插入 30, 10, 20) =====");
        AvlTree t3 = new AvlTree();
        for (int v : new int[]{30, 10, 20}) t3.insert(v);
        System.out.println("中序: " + t3.inOrder());
        System.out.println("层序(含平衡因子): " + t3.levelOrderBF());
        System.out.println("是AVL: " + t3.isAVL());

        System.out.println("\n===== 4. RL 旋转演示 (插入 10, 30, 20) =====");
        AvlTree t4 = new AvlTree();
        for (int v : new int[]{10, 30, 20}) t4.insert(v);
        System.out.println("中序: " + t4.inOrder());
        System.out.println("层序(含平衡因子): " + t4.levelOrderBF());
        System.out.println("是AVL: " + t4.isAVL());

        System.out.println("\n===== 5. 顺序插入 1~7 (BST 会退化成链表, AVL 保持平衡) =====");
        AvlTree t5 = new AvlTree();
        for (int v = 1; v <= 7; v++) t5.insert(v);
        System.out.println("中序: " + t5.inOrder());
        System.out.println("树高: " + t5.height(t5.root) + " (完美平衡树高应为3)");
        System.out.println("层序(含平衡因子): " + t5.levelOrderBF());
        System.out.println("是AVL: " + t5.isAVL());
        System.out.println("树结构(横向):");
        System.out.print(t5.treeString());

        System.out.println("\n===== 6. 删除演示 (从 1~7 的树中删除根 4) =====");
        System.out.println("删除前中序: " + t5.inOrder());
        t5.delete(4);
        System.out.println("删除后中序: " + t5.inOrder());
        System.out.println("层序(含平衡因子): " + t5.levelOrderBF());
        System.out.println("是AVL: " + t5.isAVL());

        System.out.println("\n===== 7. 批量插入 + 删除后仍保持平衡 =====");
        AvlTree t6 = new AvlTree();
        int[] vals = {50, 25, 75, 12, 37, 62, 87, 6, 18, 31, 43, 56, 68, 81, 93};
        for (int v : vals) t6.insert(v);
        System.out.println("插入15个节点, 中序: " + t6.inOrder());
        System.out.println("是AVL: " + t6.isAVL() + ", 树高: " + t6.height(t6.root));
        for (int v : new int[]{50, 25, 75, 12, 37}) t6.delete(v);
        System.out.println("删除5个节点后, 中序: " + t6.inOrder());
        System.out.println("是AVL: " + t6.isAVL() + ", 树高: " + t6.height(t6.root));
    }
}
// 预期输出:
// ===== 1. LL 旋转演示 (插入 30, 20, 10) =====
// 中序: [10, 20, 30]
// 层序(含平衡因子): 20[bf=0] 10[bf=0] 30[bf=0]
// 是AVL: true
//
// ===== 2. RR 旋转演示 (插入 10, 20, 30) =====
// 中序: [10, 20, 30]
// 层序(含平衡因子): 20[bf=0] 10[bf=0] 30[bf=0]
// 是AVL: true
//
// ===== 3. LR 旋转演示 (插入 30, 10, 20) =====
// 中序: [10, 20, 30]
// 层序(含平衡因子): 20[bf=0] 10[bf=0] 30[bf=0]
// 是AVL: true
//
// ===== 4. RL 旋转演示 (插入 10, 30, 20) =====
// 中序: [10, 20, 30]
// 层序(含平衡因子): 20[bf=0] 10[bf=0] 30[bf=0]
// 是AVL: true
//
// ===== 5. 顺序插入 1~7 (BST 会退化成链表, AVL 保持平衡) =====
// 中序: [1, 2, 3, 4, 5, 6, 7]
// 树高: 3 (完美平衡树高应为3)
// 层序(含平衡因子): 4[bf=0] 2[bf=0] 6[bf=0] 1[bf=0] 3[bf=0] 5[bf=0] 7[bf=0]
// 是AVL: true
// 树结构(横向):
//         7(h=1)
//     6(h=2)
//         5(h=1)
// 4(h=3)
//         3(h=1)
//     2(h=2)
//         1(h=1)
//
// ===== 6. 删除演示 (从 1~7 的树中删除根 4) =====
// 删除前中序: [1, 2, 3, 4, 5, 6, 7]
// 删除后中序: [1, 2, 3, 5, 6, 7]
// 层序(含平衡因子): 5[bf=0] 2[bf=0] 6[bf=-1] 1[bf=0] 3[bf=0] 7[bf=0]
// 是AVL: true
//
// ===== 7. 批量插入 + 删除后仍保持平衡 =====
// 插入15个节点, 中序: [6, 12, 18, 25, 31, 37, 43, 50, 56, 62, 68, 75, 81, 87, 93]
// 是AVL: true, 树高: 4
// 删除5个节点后, 中序: [6, 18, 31, 43, 56, 62, 68, 81, 87, 93]
// 是AVL: true, 树高: 4
