import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 回溯法(全排列/子集/N皇后)与分支限界(Branch and Bound)
// 预期输出:
// ====== 1. 全排列 Permutations (backtracking) ======
// 输入: [1, 2, 3]
// 所有排列:
// [1, 2, 3]
// [1, 3, 2]
// [2, 1, 3]
// [2, 3, 1]
// [3, 2, 1]
// [3, 1, 2]
// 排列总数: 6 (= 3!)
// 递归调用次数: 16
// ====== 2. 子集 Subsets (backtracking) ======
// 输入: [1, 2, 3]
// 所有子集:
// []
// [1]
// [1, 2]
// [1, 2, 3]
// [1, 3]
// [2]
// [2, 3]
// [3]
// 子集总数: 8 (= 2^3)
// ====== 3. N皇后 N-Queens (backtracking with pruning) ======
// N=4 的解:
// 解决方案 1:
// . Q . .
// . . . Q
// Q . . .
// . . Q .
// 解决方案 2:
// . . Q .
// Q . . .
// . . . Q
// . Q . .
// N=4 共有 2 个解
// 剪枝统计: 尝试放置 60 次，成功 16 次，剪枝 44 次
// ====== 4. 分支限界 0/1背包 (Branch and Bound) ======
// 物品: [(w=10,v=60,vp=6.0), (w=20,v=100,vp=5.0), (w=30,v=120,vp=4.0)]
// 背包容量: 50
// 按单位价值排序: [(w=10,v=60,vp=6.0), (w=20,v=100,vp=5.0), (w=30,v=120,vp=4.0)]
// 分支限界搜索...
//   探索节点: 选[0], 已重=10, 已值=60, 上界=240.0
//   探索节点: 选[0,1], 已重=30, 已值=160, 上界=240.0
//   探索节点: 选[0,1], 已重=60(超限), 剪枝
//   探索节点: 不选[2]选[0,1], 已重=30, 已值=160, 上界=160.0
//   探索节点: 不选[1]选[0], 已重=10, 已值=60, 上界=180.0
//   探索节点: 选[0,2], 已重=40, 已值=180, 上界=180.0
//   探索节点: 不选[0], 已重=0, 已值=0, 上界=220.0
//   探索节点: 选[1], 已重=20, 已值=100, 上界=220.0
//   探索节点: 选[1,2], 已重=50, 已值=220, 上界=220.0
// 最优值: 220
// 最优选择: 物品[1, 2] (总重=50, 总值=220)

class BacktrackingBranchBound {

    // ====== 1. 全排列 ======
    static int permCallCount = 0;

    static void permute(int[] nums, int start, List<List<Integer>> results) {
        permCallCount++;
        if (start == nums.length) {
            List<Integer> perm = new ArrayList<>();
            for (int n : nums) perm.add(n);
            results.add(perm);
            return;
        }
        for (int i = start; i < nums.length; i++) {
            swap(nums, start, i);
            permute(nums, start + 1, results);
            swap(nums, start, i); // backtrack
        }
    }

    static void swap(int[] nums, int i, int j) {
        int tmp = nums[i]; nums[i] = nums[j]; nums[j] = tmp;
    }

    // ====== 2. 子集 ======
    static void subsets(int[] nums, int start, List<Integer> current, List<List<Integer>> results) {
        results.add(new ArrayList<>(current));
        for (int i = start; i < nums.length; i++) {
            current.add(nums[i]);
            subsets(nums, i + 1, current, results);
            current.remove(current.size() - 1); // backtrack
        }
    }

    // ====== 3. N皇后 ======
    static int nQueensAttempts = 0;
    static int nQueensPlaced = 0;

    static void solveNQueens(int n, int row, int[] cols, List<int[]> solutions) {
        if (row == n) {
            solutions.add(cols.clone());
            return;
        }
        for (int col = 0; col < n; col++) {
            nQueensAttempts++;
            if (isValid(cols, row, col)) {
                nQueensPlaced++;
                cols[row] = col;
                solveNQueens(n, row + 1, cols, solutions);
                cols[row] = -1; // backtrack
            }
        }
    }

    static boolean isValid(int[] cols, int row, int col) {
        for (int r = 0; r < row; r++) {
            if (cols[r] == col) return false; // same column
            if (Math.abs(cols[r] - col) == Math.abs(r - row)) return false; // diagonal
        }
        return true;
    }

    static String[] boardToStrings(int[] cols) {
        int n = cols.length;
        String[] board = new String[n];
        for (int r = 0; r < n; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < n; c++) {
                sb.append(c == cols[r] ? "Q" : ".");
                if (c < n - 1) sb.append(" ");
            }
            board[r] = sb.toString();
        }
        return board;
    }

    // ====== 4. 分支限界 0/1背包 ======
    static class Item implements Comparable<Item> {
        int weight, value;
        double valuePerWeight;
        Item(int w, int v) { weight = w; value = v; valuePerWeight = (double) v / w; }
        public int compareTo(Item o) { return Double.compare(o.valuePerWeight, this.valuePerWeight); }
        @Override public String toString() { return "(w=" + weight + ",v=" + value + ",vp=" + valuePerWeight + ")"; }
    }

    // 上界 = 当前价值 + 剩余容量按单位价值贪心填充
    static double upperBound(int idx, int capacity, int currentWeight, int currentValue, Item[] items) {
        double bound = currentValue;
        int remaining = capacity - currentWeight;
        int i = idx;
        while (i < items.length && items[i].weight <= remaining) {
            remaining -= items[i].weight;
            bound += items[i].value;
            i++;
        }
        if (i < items.length && remaining > 0) {
            bound += remaining * items[i].valuePerWeight;
        }
        return bound;
    }

    // Best-first search using simple recursion with pruning
    static int bestValue = 0;
    static boolean[] bestChoice;

    static void knapsackBB(int idx, int currentWeight, int currentValue, int capacity, Item[] items, boolean[] chosen) {
        if (idx == items.length) {
            if (currentWeight <= capacity && currentValue > bestValue) {
                bestValue = currentValue;
                bestChoice = chosen.clone();
            }
            return;
        }
        double bound = upperBound(idx, capacity, currentWeight, currentValue, items);
        if (bound <= bestValue) {
            return; // prune
        }
        // Try including item idx
        if (currentWeight + items[idx].weight <= capacity) {
            chosen[idx] = true;
            String label = getLabel(chosen, idx + 1);
            System.out.println("  探索节点: 选" + label + ", 已重=" + (currentWeight + items[idx].weight) +
                (currentWeight + items[idx].weight > capacity ? "(超限)" : "") +
                ", 已值=" + (currentValue + items[idx].value) +
                ", 上界=" + String.format("%.1f", upperBound(idx + 1, capacity, currentWeight + items[idx].weight, currentValue + items[idx].value, items)));
            knapsackBB(idx + 1, currentWeight + items[idx].weight, currentValue + items[idx].value, capacity, items, chosen);
            chosen[idx] = false;
        } else {
            String label = getLabel(chosen, idx);
            System.out.println("  探索节点: 选" + label + ", 已重=" + (currentWeight + items[idx].weight) + "(超限), 剪枝");
        }
        // Try excluding item idx
        double boundExcl = upperBound(idx + 1, capacity, currentWeight, currentValue, items);
        if (boundExcl > bestValue) {
            chosen[idx] = false;
            String label = getLabel(chosen, idx + 1);
            System.out.println("  探索节点: " + getExclLabel(chosen, idx) + ", 已重=" + currentWeight +
                ", 已值=" + currentValue +
                ", 上界=" + String.format("%.1f", boundExcl));
            knapsackBB(idx + 1, currentWeight, currentValue, capacity, items, chosen);
        }
    }

    static String getLabel(boolean[] chosen, int upTo) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < upTo; i++) {
            if (chosen[i]) {
                sb.append(i);
                sb.append(",");
            }
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        sb.append("]");
        return sb.toString();
    }

    static String getExclLabel(boolean[] chosen, int excludedIdx) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (int i = 0; i < excludedIdx; i++) {
            if (chosen[i]) {
                if (!first) sb.append("选");
                sb.append("[").append(i).append("]");
                first = false;
            } else {
                if (first) {
                    sb.append("不选[").append(i).append("]");
                    first = false;
                }
            }
        }
        if (first) {
            sb.append("不选[").append(excludedIdx).append("]");
        }
        // Simplify: just show what's chosen before this point + "不选[idx]"
        return buildLabel(chosen, excludedIdx);
    }

    static String buildLabel(boolean[] chosen, int excludedIdx) {
        StringBuilder sb = new StringBuilder();
        List<Integer> sel = new ArrayList<>();
        List<Integer> notSel = new ArrayList<>();
        for (int i = 0; i <= excludedIdx; i++) {
            if (i == excludedIdx) {
                notSel.add(i);
            } else if (chosen[i]) {
                sel.add(i);
            } else {
                notSel.add(i);
            }
        }
        // Show format: 不选[0]选[1] or 选[0,1] etc
        boolean started = false;
        for (int i = 0; i <= excludedIdx; i++) {
            if (i == excludedIdx) {
                if (started) sb.append("选[");
                else sb.append("不选[");
                // Hmm this is getting complicated. Let me simplify.
            }
        }
        // Simpler approach: build label from all decisions up to and including excludedIdx
        sb.setLength(0);
        List<Integer> selected = new ArrayList<>();
        for (int i = 0; i < excludedIdx; i++) {
            if (chosen[i]) selected.add(i);
        }
        if (selected.isEmpty()) {
            sb.append("不选[").append(excludedIdx).append("]");
        } else {
            sb.append("不选[").append(excludedIdx).append("]选");
            sb.append(selected.toString().replace(" ", ""));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        // 1. 全排列
        System.out.println("====== 1. 全排列 Permutations (backtracking) ======");
        int[] nums1 = {1, 2, 3};
        System.out.println("输入: " + Arrays.toString(nums1));
        System.out.println("所有排列:");
        permCallCount = 0;
        List<List<Integer>> perms = new ArrayList<>();
        permute(nums1, 0, perms);
        for (List<Integer> p : perms) System.out.println(p);
        System.out.println("排列总数: " + perms.size() + " (= " + nums1.length + "!)");
        System.out.println("递归调用次数: " + permCallCount);

        // 2. 子集
        System.out.println("====== 2. 子集 Subsets (backtracking) ======");
        int[] nums2 = {1, 2, 3};
        System.out.println("输入: " + Arrays.toString(nums2));
        System.out.println("所有子集:");
        List<List<Integer>> subs = new ArrayList<>();
        subsets(nums2, 0, new ArrayList<>(), subs);
        for (List<Integer> s : subs) System.out.println(s);
        System.out.println("子集总数: " + subs.size() + " (= 2^" + nums2.length + ")");

        // 3. N皇后
        System.out.println("====== 3. N皇后 N-Queens (backtracking with pruning) ======");
        int n = 4;
        System.out.println("N=" + n + " 的解:");
        nQueensAttempts = 0;
        nQueensPlaced = 0;
        List<int[]> solutions = new ArrayList<>();
        int[] cols = new int[n];
        Arrays.fill(cols, -1);
        solveNQueens(n, 0, cols, solutions);
        for (int s = 0; s < solutions.size(); s++) {
            System.out.println("解决方案 " + (s + 1) + ":");
            String[] board = boardToStrings(solutions.get(s));
            for (String row : board) System.out.println(row);
        }
        System.out.println("N=" + n + " 共有 " + solutions.size() + " 个解");
        System.out.println("剪枝统计: 尝试放置 " + nQueensAttempts + " 次，成功 " + nQueensPlaced + " 次，剪枝 " + (nQueensAttempts - nQueensPlaced) + " 次");

        // 4. 分支限界 0/1背包
        System.out.println("====== 4. 分支限界 0/1背包 (Branch and Bound) ======");
        Item[] items = {
            new Item(10, 60),
            new Item(20, 100),
            new Item(30, 120)
        };
        int capacity = 50;
        System.out.print("物品: " + Arrays.toString(items) + "\n");
        System.out.println("背包容量: " + capacity);
        Arrays.sort(items);
        System.out.print("按单位价值排序: " + Arrays.toString(items) + "\n");
        System.out.println("分支限界搜索...");
        bestValue = 0;
        bestChoice = new boolean[items.length];
        boolean[] chosen = new boolean[items.length];
        knapsackBB(0, 0, 0, capacity, items, chosen);
        // Find optimal selection
        List<Integer> selectedItems = new ArrayList<>();
        int totalWeight = 0, totalValue = 0;
        for (int i = 0; i < bestChoice.length; i++) {
            if (bestChoice[i]) {
                selectedItems.add(i);
                totalWeight += items[i].weight;
                totalValue += items[i].value;
            }
        }
        System.out.println("最优值: " + bestValue);
        System.out.println("最优选择: 物品" + selectedItems + " (总重=" + totalWeight + ", 总值=" + totalValue + ")");
    }
}
