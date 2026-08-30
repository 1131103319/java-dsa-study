import java.util.*;

/**
 * ch07-03: 二叉树经典问题 (深度/翻转/最近公共祖先/序列化)
 *
 * 手写实现最大深度、翻转二叉树、最近公共祖先(LCA)、序列化与反序列化。
 */
class ClassicTreeProblems {

    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int val) { this.val = val; }
    }

    static TreeNode buildTree(Integer[] arr) {
        if (arr == null || arr.length == 0 || arr[0] == null) return null;
        TreeNode root = new TreeNode(arr[0]);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        int i = 1;
        while (!queue.isEmpty() && i < arr.length) {
            TreeNode node = queue.poll();
            if (i < arr.length && arr[i] != null) {
                node.left = new TreeNode(arr[i]);
                queue.offer(node.left);
            }
            i++;
            if (i < arr.length && arr[i] != null) {
                node.right = new TreeNode(arr[i]);
                queue.offer(node.right);
            }
            i++;
        }
        return root;
    }

    static List<Integer> levelOrder(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>();
        q.offer(root);
        while (!q.isEmpty()) {
            TreeNode node = q.poll();
            res.add(node.val);
            if (node.left != null) q.offer(node.left);
            if (node.right != null) q.offer(node.right);
        }
        return res;
    }

    // ===== 1. 最大深度 (递归) =====
    static int maxDepth(TreeNode root) {
        if (root == null) return 0;
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    // ===== 1b. 最小深度 (递归) =====
    static int minDepth(TreeNode root) {
        if (root == null) return 0;
        if (root.left == null) return 1 + minDepth(root.right);
        if (root.right == null) return 1 + minDepth(root.left);
        return 1 + Math.min(minDepth(root.left), minDepth(root.right));
    }

    // ===== 2. 翻转二叉树 (递归) =====
    static TreeNode invertTree(TreeNode root) {
        if (root == null) return null;
        TreeNode tmp = root.left;
        root.left = root.right;
        root.right = tmp;
        invertTree(root.left);
        invertTree(root.right);
        return root;
    }

    // ===== 3. 最近公共祖先 LCA (递归) =====
    static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode left = lowestCommonAncestor(root.left, p, q);
        TreeNode right = lowestCommonAncestor(root.right, p, q);
        if (left != null && right != null) return root;  // p和q分别在两侧
        return left != null ? left : right;
    }

    // ===== 4. 序列化 (前序 + null标记) =====
    static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        serializeHelper(root, sb);
        return sb.toString();
    }

    static void serializeHelper(TreeNode node, StringBuilder sb) {
        if (node == null) {
            sb.append("#,");
            return;
        }
        sb.append(node.val).append(",");
        serializeHelper(node.left, sb);
        serializeHelper(node.right, sb);
    }

    // ===== 4b. 反序列化 (前序重建) =====
    static int deserIndex;
    static TreeNode deserialize(String data) {
        String[] parts = data.split(",");
        deserIndex = 0;
        return deserializeHelper(parts);
    }

    static TreeNode deserializeHelper(String[] parts) {
        if (deserIndex >= parts.length || parts[deserIndex].equals("#")) {
            deserIndex++;
            return null;
        }
        TreeNode node = new TreeNode(Integer.parseInt(parts[deserIndex]));
        deserIndex++;
        node.left = deserializeHelper(parts);
        node.right = deserializeHelper(parts);
        return node;
    }

    // ===== 辅助: 查找节点(按值) =====
    static TreeNode find(TreeNode root, int val) {
        if (root == null) return null;
        if (root.val == val) return root;
        TreeNode left = find(root.left, val);
        return left != null ? left : find(root.right, val);
    }

    // ===== 辅助: 前序遍历 =====
    static void preOrder(TreeNode root, List<Integer> res) {
        if (root == null) return;
        res.add(root.val);
        preOrder(root.left, res);
        preOrder(root.right, res);
    }

    public static void main(String[] args) {
        /*
         *         1
         *        / \
         *       2   3
         *      / \   \
         *     4   5   6
         *        /
         *       7
         */
        Integer[] arr = {1, 2, 3, 4, 5, null, 6, null, null, 7};
        TreeNode root = buildTree(arr);

        System.out.println("===== 1. 最大/最小深度 =====");
        System.out.println("最大深度: " + maxDepth(root));
        System.out.println("最小深度: " + minDepth(root));

        System.out.println("\n===== 2. 翻转二叉树 =====");
        System.out.println("翻转前层序: " + levelOrder(root));
        invertTree(root);
        /*
         * 翻转后:
         *         1
         *        / \
         *       3   2
         *      /   / \
         *     6   5   4
         *          \
         *           7
         */
        System.out.println("翻转后层序: " + levelOrder(root));
        // 翻转回来, 后续操作用原树
        invertTree(root);

        System.out.println("\n===== 3. 最近公共祖先 =====");
        TreeNode node4 = find(root, 4);
        TreeNode node7 = find(root, 7);
        TreeNode lca1 = lowestCommonAncestor(root, node4, node7);
        System.out.println("LCA(4, 7) = " + lca1.val);

        TreeNode node6 = find(root, 6);
        TreeNode lca2 = lowestCommonAncestor(root, node4, node6);
        System.out.println("LCA(4, 6) = " + lca2.val);

        TreeNode node5 = find(root, 5);
        TreeNode lca3 = lowestCommonAncestor(root, node5, node7);
        System.out.println("LCA(5, 7) = " + lca3.val);

        System.out.println("\n===== 4. 序列化与反序列化 =====");
        String serialized = serialize(root);
        System.out.println("序列化: " + serialized);

        TreeNode restored = deserialize(serialized);
        List<Integer> originalPre = new ArrayList<>();
        List<Integer> restoredPre = new ArrayList<>();
        preOrder(root, originalPre);
        preOrder(restored, restoredPre);
        System.out.println("原树前序: " + originalPre);
        System.out.println("重建前序: " + restoredPre);
        System.out.println("序列化/反序列化一致: " + originalPre.equals(restoredPre));
    }
}
// 预期输出:
// ===== 1. 最大/最小深度 =====
// 最大深度: 4
// 最小深度: 3
//
// ===== 2. 翻转二叉树 =====
// 翻转前层序: [1, 2, 3, 4, 5, 6, 7]
// 翻转后层序: [1, 3, 2, 6, 5, 4, 7]
//
// ===== 3. 最近公共祖先 =====
// LCA(4, 7) = 2
// LCA(4, 6) = 1
// LCA(5, 7) = 5
//
// ===== 4. 序列化与反序列化 =====
// 序列化: 1,2,4,#,#,5,7,#,#,#,3,#,6,#,#,
// 原树前序: [1, 2, 4, 5, 7, 3, 6]
// 重建前序: [1, 2, 4, 5, 7, 3, 6]
// 序列化/反序列化一致: true
