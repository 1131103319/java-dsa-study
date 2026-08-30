import java.util.*;

/**
 * ch07-02: 递归与非递归遍历(栈模拟)
 *
 * 递归版前/中/后序 vs 非递归版(用显式栈模拟)。
 */
class RecursiveNonRecursiveTraversal {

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

    // ===== 递归版 =====
    static void preOrderRec(TreeNode root, List<Integer> res) {
        if (root == null) return;
        res.add(root.val);
        preOrderRec(root.left, res);
        preOrderRec(root.right, res);
    }

    static void inOrderRec(TreeNode root, List<Integer> res) {
        if (root == null) return;
        inOrderRec(root.left, res);
        res.add(root.val);
        inOrderRec(root.right, res);
    }

    static void postOrderRec(TreeNode root, List<Integer> res) {
        if (root == null) return;
        postOrderRec(root.left, res);
        postOrderRec(root.right, res);
        res.add(root.val);
    }

    // ===== 非递归版: 前序遍历 (栈) =====
    // 思路: 先压右子再压左子, 出栈即访问
    static List<Integer> preOrderIter(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            res.add(node.val);
            if (node.right != null) stack.push(node.right);
            if (node.left != null) stack.push(node.left);
        }
        return res;
    }

    // ===== 非递归版: 中序遍历 (栈) =====
    // 思路: 一路向左压栈, 到底后弹出访问, 再转向右子树
    static List<Integer> inOrderIter(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {
                stack.push(cur);
                cur = cur.left;
            }
            cur = stack.pop();
            res.add(cur.val);
            cur = cur.right;
        }
        return res;
    }

    // ===== 非递归版: 后序遍历 (栈, 双色标记法) =====
    // 用标记节点区分: 第一次入栈未访问子树, 第二次入栈子树已处理
    static List<Integer> postOrderIter(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[]{root, false});
        while (!stack.isEmpty()) {
            Object[] top = stack.pop();
            TreeNode node = (TreeNode) top[0];
            boolean visited = (Boolean) top[1];
            if (visited) {
                res.add(node.val);
            } else {
                stack.push(new Object[]{node, true});
                if (node.right != null) stack.push(new Object[]{node.right, false});
                if (node.left != null) stack.push(new Object[]{node.left, false});
            }
        }
        return res;
    }

    // ===== 非递归版: 后序遍历 (双栈法) =====
    // 前序(根左右) → 改为(根右左) → 反转结果 = 后序(左右根)
    static List<Integer> postOrderIterDoubleStack(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            res.add(node.val);
            if (node.left != null) stack.push(node.left);
            if (node.right != null) stack.push(node.right);
        }
        Collections.reverse(res);
        return res;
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

        System.out.println("===== 递归 vs 非递归 对比 =====\n");

        // 前序
        List<Integer> preRec = new ArrayList<>();
        preOrderRec(root, preRec);
        List<Integer> preIter = preOrderIter(root);
        System.out.println("前序-递归: " + preRec);
        System.out.println("前序-非递归: " + preIter);
        System.out.println("前序一致: " + preRec.equals(preIter));

        System.out.println();

        // 中序
        List<Integer> inRec = new ArrayList<>();
        inOrderRec(root, inRec);
        List<Integer> inIter = inOrderIter(root);
        System.out.println("中序-递归: " + inRec);
        System.out.println("中序-非递归: " + inIter);
        System.out.println("中序一致: " + inRec.equals(inIter));

        System.out.println();

        // 后序
        List<Integer> postRec = new ArrayList<>();
        postOrderRec(root, postRec);
        List<Integer> postIter = postOrderIter(root);
        List<Integer> postIter2 = postOrderIterDoubleStack(root);
        System.out.println("后序-递归: " + postRec);
        System.out.println("后序-非递归(标记法): " + postIter);
        System.out.println("后序-非递归(双栈法): " + postIter2);
        System.out.println("后序一致: " + (postRec.equals(postIter) && postRec.equals(postIter2)));
    }
}
// 预期输出:
// ===== 递归 vs 非递归 对比 =====
//
// 前序-递归: [1, 2, 4, 5, 7, 3, 6]
// 前序-非递归: [1, 2, 4, 5, 7, 3, 6]
// 前序一致: true
//
// 中序-递归: [4, 2, 7, 5, 1, 3, 6]
// 中序-非递归: [4, 2, 7, 5, 1, 3, 6]
// 中序一致: true
//
// 后序-递归: [4, 7, 5, 2, 6, 3, 1]
// 后序-非递归(标记法): [4, 7, 5, 2, 6, 3, 1]
// 后序-非递归(双栈法): [4, 7, 5, 2, 6, 3, 1]
// 后序一致: true
