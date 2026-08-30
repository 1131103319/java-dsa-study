import java.util.*;

/**
 * ch08-01: 二叉搜索树 BST 实现与增删查
 *
 * 手写 BST: insert / delete / search / 范围查询, 中序遍历验证有序性。
 */
class BstImplementation {

    static class BST {
        static class Node {
            int val;
            Node left, right;
            Node(int val) { this.val = val; }
        }

        Node root;

        // ===== 插入 =====
        void insert(int val) {
            root = insertHelper(root, val);
        }

        Node insertHelper(Node node, int val) {
            if (node == null) return new Node(val);
            if (val < node.val) {
                node.left = insertHelper(node.left, val);
            } else if (val > node.val) {
                node.right = insertHelper(node.right, val);
            }
            // val == node.val 则不插入(去重)
            return node;
        }

        // ===== 查找 =====
        boolean search(int val) {
            return searchHelper(root, val);
        }

        boolean searchHelper(Node node, int val) {
            if (node == null) return false;
            if (val == node.val) return true;
            return val < node.val
                ? searchHelper(node.left, val)
                : searchHelper(node.right, val);
        }

        // ===== 删除 (三种情况) =====
        void delete(int val) {
            root = deleteHelper(root, val);
        }

        Node deleteHelper(Node node, int val) {
            if (node == null) return null;
            if (val < node.val) {
                node.left = deleteHelper(node.left, val);
            } else if (val > node.val) {
                node.right = deleteHelper(node.right, val);
            } else {
                // 找到目标节点
                // 情况1: 叶子节点 → 直接删除
                if (node.left == null && node.right == null) return null;
                // 情况2: 只有一个子节点 → 用子节点替换
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                // 情况3: 有两个子节点 → 用右子树最小值替换, 再删除右子树的最小值
                Node minNode = findMin(node.right);
                node.val = minNode.val;
                node.right = deleteHelper(node.right, minNode.val);
            }
            return node;
        }

        // ===== 找最小值 =====
        Node findMin(Node node) {
            while (node.left != null) node = node.left;
            return node;
        }

        // ===== 找最大值 =====
        Node findMax(Node node) {
            while (node.right != null) node = node.right;
            return node;
        }

        // ===== 中序遍历 (结果有序) =====
        List<Integer> inOrder() {
            List<Integer> res = new ArrayList<>();
            inOrderHelper(root, res);
            return res;
        }

        void inOrderHelper(Node node, List<Integer> res) {
            if (node == null) return;
            inOrderHelper(node.left, res);
            res.add(node.val);
            inOrderHelper(node.right, res);
        }

        // ===== 范围查询 [low, high] =====
        List<Integer> rangeQuery(int low, int high) {
            List<Integer> res = new ArrayList<>();
            rangeHelper(root, low, high, res);
            return res;
        }

        void rangeHelper(Node node, int low, int high, List<Integer> res) {
            if (node == null) return;
            if (node.val > low) rangeHelper(node.left, low, high, res);
            if (node.val >= low && node.val <= high) res.add(node.val);
            if (node.val < high) rangeHelper(node.right, low, high, res);
        }
    }

    public static void main(String[] args) {
        BST bst = new BST();

        System.out.println("===== 1. 插入 & 中序遍历 =====");
        int[] insertVals = {50, 30, 70, 20, 40, 60, 80, 10, 25, 35};
        for (int v : insertVals) bst.insert(v);
        System.out.println("插入: " + Arrays.toString(insertVals));
        System.out.println("中序遍历(有序): " + bst.inOrder());

        System.out.println("\n===== 2. 查找 =====");
        for (int v : new int[]{40, 25, 100, 10, 90}) {
            System.out.println("search(" + v + ") = " + bst.search(v));
        }

        System.out.println("\n===== 3. 删除 - 情况1: 叶子节点(10) =====");
        bst.delete(10);
        System.out.println("删除后: " + bst.inOrder());

        System.out.println("\n===== 3. 删除 - 情况2: 只有一个子节点(20, 只有右子25) =====");
        bst.delete(20);
        System.out.println("删除后: " + bst.inOrder());

        System.out.println("\n===== 3. 删除 - 情况3: 两个子节点(30) =====");
        bst.delete(30);
        System.out.println("删除后: " + bst.inOrder());

        System.out.println("\n===== 3. 删除 - 根节点(50) =====");
        bst.delete(50);
        System.out.println("删除后: " + bst.inOrder());

        System.out.println("\n===== 4. 范围查询 [25, 60] =====");
        // 重新构建完整BST用于范围查询演示
        BST bst2 = new BST();
        for (int v : insertVals) bst2.insert(v);
        System.out.println("完整BST中序: " + bst2.inOrder());
        System.out.println("范围[25,60]: " + bst2.rangeQuery(25, 60));
    }
}
// 预期输出:
// ===== 1. 插入 & 中序遍历 =====
// 插入: [50, 30, 70, 20, 40, 60, 80, 10, 25, 35]
// 中序遍历(有序): [10, 20, 25, 30, 35, 40, 50, 60, 70, 80]
//
// ===== 2. 查找 =====
// search(40) = true
// search(25) = true
// search(100) = false
// search(10) = true
// search(90) = false
//
// ===== 3. 删除 - 情况1: 叶子节点(10) =====
// 删除后: [20, 25, 30, 35, 40, 50, 60, 70, 80]
//
// ===== 3. 删除 - 情况2: 只有一个子节点(20, 只有右子25) =====
// 删除后: [25, 30, 35, 40, 50, 60, 70, 80]
//
// ===== 3. 删除 - 情况3: 两个子节点(30) =====
// 删除后: [25, 35, 40, 50, 60, 70, 80]
//
// ===== 3. 删除 - 根节点(50) =====
// 删除后: [25, 35, 40, 60, 70, 80]
//
// ===== 4. 范围查询 [25, 60] =====
// 完整BST中序: [10, 20, 25, 30, 35, 40, 50, 60, 70, 80]
// 范围[25,60]: [25, 30, 35, 40, 50, 60]
