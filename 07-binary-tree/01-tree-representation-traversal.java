import java.util.*;

/**
 * ch07-01: 二叉树表示与前/中/后/层序遍历
 *
 * 手写二叉树节点 + 四种递归遍历 + 层序遍历(队列)。
 */
class TreeRepresentationTraversal {

    // ===== 二叉树节点定义 =====
    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    // ===== 根据层序数组构建二叉树 (null 表示空节点) =====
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

    // ===== 前序遍历: 根 → 左 → 右 =====
    static void preOrder(TreeNode root, List<Integer> result) {
        if (root == null) return;
        result.add(root.val);
        preOrder(root.left, result);
        preOrder(root.right, result);
    }

    // ===== 中序遍历: 左 → 根 → 右 =====
    static void inOrder(TreeNode root, List<Integer> result) {
        if (root == null) return;
        inOrder(root.left, result);
        result.add(root.val);
        inOrder(root.right, result);
    }

    // ===== 后序遍历: 左 → 右 → 根 =====
    static void postOrder(TreeNode root, List<Integer> result) {
        if (root == null) return;
        postOrder(root.left, result);
        postOrder(root.right, result);
        result.add(root.val);
    }

    // ===== 层序遍历: 逐层从左到右 (BFS) =====
    static List<Integer> levelOrder(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();
            result.add(node.val);
            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }
        return result;
    }

    // ===== 层序遍历(按层分组) =====
    static List<List<Integer>> levelOrderGrouped(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) return result;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            int size = queue.size();
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                TreeNode node = queue.poll();
                level.add(node.val);
                if (node.left != null) queue.offer(node.left);
                if (node.right != null) queue.offer(node.right);
            }
            result.add(level);
        }
        return result;
    }

    // ===== 可视化打印二叉树(横向, 左子树在上方) =====
    static void printTree(TreeNode node, int depth, StringBuilder sb) {
        if (node == null) return;
        printTree(node.right, depth + 1, sb);
        for (int i = 0; i < depth; i++) sb.append("    ");
        sb.append(node.val).append("\n");
        printTree(node.left, depth + 1, sb);
    }

    public static void main(String[] args) {
        /*
         * 构建示例树:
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

        System.out.println("=== 二叉树结构(横向打印, 右上左下) ===");
        StringBuilder sb = new StringBuilder();
        printTree(root, 0, sb);
        System.out.print(sb);

        System.out.println("\n=== 前序遍历 (根→左→右) ===");
        List<Integer> pre = new ArrayList<>();
        preOrder(root, pre);
        System.out.println(pre);

        System.out.println("\n=== 中序遍历 (左→根→右) ===");
        List<Integer> in = new ArrayList<>();
        inOrder(root, in);
        System.out.println(in);

        System.out.println("\n=== 后序遍历 (左→右→根) ===");
        List<Integer> post = new ArrayList<>();
        postOrder(root, post);
        System.out.println(post);

        System.out.println("\n=== 层序遍历 ===");
        System.out.println(levelOrder(root));

        System.out.println("\n=== 层序遍历(按层分组) ===");
        List<List<Integer>> grouped = levelOrderGrouped(root);
        for (int i = 0; i < grouped.size(); i++) {
            System.out.println("第" + (i + 1) + "层: " + grouped.get(i));
        }
    }
}
// 预期输出:
// === 二叉树结构(横向打印, 右上左下) ===
//         6
//     3
// 1
//         5
//             7
//     2
//         4
//
// === 前序遍历 (根→左→右) ===
// [1, 2, 4, 5, 7, 3, 6]
//
// === 中序遍历 (左→根→右) ===
// [4, 2, 7, 5, 1, 3, 6]
//
// === 后序遍历 (左→右→根) ===
// [4, 7, 5, 2, 6, 3, 1]
//
// === 层序遍历 ===
// [1, 2, 3, 4, 5, 6, 7]
//
// === 层序遍历(按层分组) ===
// 第1层: [1]
// 第2层: [2, 3]
// 第3层: [4, 5, 6]
// 第4层: [7]
