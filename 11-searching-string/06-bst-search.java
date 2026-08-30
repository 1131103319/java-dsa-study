import java.util.ArrayList;
import java.util.List;

/**
 * 二叉搜索树查找 (BST Search)
 * 左子树 < 根 < 右子树。查找从根开始，比根小走左，比根大走右。
 * 平均 O(log n)，最坏 O(n)（退化为链表）。
 * 中序遍历得到有序序列。
 */
class BstSearch {

    static class Node {
        int val;
        Node left, right;
        Node(int v) { val = v; }
    }

    static Node insert(Node root, int val) {
        if (root == null) return new Node(val);
        if (val < root.val) root.left = insert(root.left, val);
        else if (val > root.val) root.right = insert(root.right, val);
        return root;
    }

    static boolean search(Node root, int key) {
        Node cur = root;
        List<String> path = new ArrayList<>();
        while (cur != null) {
            path.add(String.valueOf(cur.val));
            if (key == cur.val) {
                System.out.println("  路径: " + String.join(" -> ", path));
                return true;
            }
            cur = key < cur.val ? cur.left : cur.right;
        }
        System.out.println("  路径: " + String.join(" -> ", path) + " -> null");
        return false;
    }

    static void inorder(Node root, List<Integer> out) {
        if (root == null) return;
        inorder(root.left, out);
        out.add(root.val);
        inorder(root.right, out);
    }

    public static void main(String[] args) {
        int[] vals = {50, 30, 70, 20, 40, 60, 80};
        Node root = null;
        for (int v : vals) root = insert(root, v);

        List<Integer> sorted = new ArrayList<>();
        inorder(root, sorted);
        System.out.println("中序遍历(有序): " + sorted);

        System.out.println("查找 40:");
        System.out.println("  找到: " + search(root, 40));

        System.out.println("查找 45:");
        System.out.println("  找到: " + search(root, 45));
    }
}
// 预期输出:
// 中序遍历(有序): [20, 30, 40, 50, 60, 70, 80]
// 查找 40:
//   路径: 50 -> 30 -> 40
//   找到: true
// 查找 45:
//   路径: 50 -> 30 -> 40 -> null
//   找到: false
