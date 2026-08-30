/**
 * 动态规划基础 —— 一维DP / 二维DP / 状态转移方程设计
 *
 * 涵盖：
 *   1. 一维DP：爬楼梯（斐波那契型）
 *   2. 一维DP：打家劫舍（带约束的最优选择）
 *   3. 二维DP：不同路径数（网格计数）
 *   4. 二维DP：最小路径和（网格最优化）
 *   5. 状态转移方程设计方法论
 *
 * 预期输出:
 * === 一维DP：爬楼梯 ===
 * n=1 -> 1
 * n=2 -> 2
 * n=3 -> 3
 * n=5 -> 8
 * n=10 -> 89
 *
 * === 一维DP：打家劫舍 ===
 * 房屋金额: [2, 7, 9, 3, 1]
 * 最大金额: 12
 * 房屋金额: [1, 2, 3, 1]
 * 最大金额: 4
 *
 * === 二维DP：不同路径数 ===
 * 3x7 网格路径数: 28
 * 3x3 网格路径数: 6
 *
 * === 二维DP：最小路径和 ===
 * 网格:
 * 1 3 1 
 * 1 5 1 
 * 4 2 1 
 * 最小路径和: 7  路径: 1->3->1->1->1
 * 最小路径和: 7  路径(带坐标): (0,0)->(0,1)->(0,2)->(1,2)->(2,2)
 */
class DpBasics {

    // ===== 1. 一维DP：爬楼梯 =====
    // dp[i] = dp[i-1] + dp[i-2]  (到达第 i 阶的方法 = 从 i-1 阶跨一步 + 从 i-2 阶跨两步)
    static int climbStairs(int n) {
        if (n <= 2) return n;
        int prev2 = 1, prev1 = 2;
        for (int i = 3; i <= n; i++) {
            int cur = prev1 + prev2;
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    // ===== 2. 一维DP：打家劫舍 =====
    // dp[i] = max(dp[i-1], dp[i-2] + nums[i])
    //   不偷第i家 → 继承 dp[i-1]
    //   偷第i家   → dp[i-2] + nums[i]（不能偷相邻的 i-1）
    static int rob(int[] nums) {
        if (nums.length == 1) return nums[0];
        int prev2 = nums[0];
        int prev1 = Math.max(nums[0], nums[1]);
        for (int i = 2; i < nums.length; i++) {
            int cur = Math.max(prev1, prev2 + nums[i]);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    // ===== 3. 二维DP：不同路径数 =====
    // dp[i][j] = dp[i-1][j] + dp[i][j-1]  (只能向右或向下)
    static int uniquePaths(int m, int n) {
        int[][] dp = new int[m][n];
        for (int j = 0; j < n; j++) dp[0][j] = 1; // 第一行全1
        for (int i = 0; i < m; i++) dp[i][0] = 1;  // 第一列全1
        for (int i = 1; i < m; i++)
            for (int j = 1; j < n; j++)
                dp[i][j] = dp[i-1][j] + dp[i][j-1];
        return dp[m-1][n-1];
    }

    // ===== 4. 二维DP：最小路径和（含路径回溯） =====
    static int minPathSum(int[][] grid, boolean printPath) {
        int m = grid.length, n = grid[0].length;
        int[][] dp = new int[m][n];
        dp[0][0] = grid[0][0];
        for (int j = 1; j < n; j++) dp[0][j] = dp[0][j-1] + grid[0][j];
        for (int i = 1; i < m; i++) dp[i][0] = dp[i-1][0] + grid[i][0];
        for (int i = 1; i < m; i++)
            for (int j = 1; j < n; j++)
                dp[i][j] = Math.min(dp[i-1][j], dp[i][j-1]) + grid[i][j];

        if (printPath) {
            // 回溯路径：从 (m-1,n-1) 反向走
            java.util.ArrayList<int[]> path = new java.util.ArrayList<>();
            int i = m - 1, j = n - 1;
            path.add(0, new int[]{i, j});
            while (i > 0 || j > 0) {
                if (i == 0) j--;
                else if (j == 0) i--;
                else if (dp[i-1][j] < dp[i][j-1]) i--;
                else j--;
                path.add(0, new int[]{i, j});
            }
            StringBuilder sb = new StringBuilder();
            StringBuilder coords = new StringBuilder();
            for (int[] p : path) {
                sb.append(grid[p[0]][p[1]]).append("->");
                coords.append("(").append(p[0]).append(",").append(p[1]).append(")->");
            }
            String s = sb.toString();
            System.out.println("最小路径和: " + dp[m-1][n-1] + "  路径: " + s.substring(0, s.length()-2));
            String c = coords.toString();
            System.out.println("最小路径和: " + dp[m-1][n-1] + "  路径(带坐标): " + c.substring(0, c.length()-2));
        }

        return dp[m-1][n-1];
    }

    // 简化的 ArrayList（手写）

    public static void main(String[] args) {
        // ===== 爬楼梯 =====
        System.out.println("=== 一维DP：爬楼梯 ===");
        for (int n : new int[]{1, 2, 3, 5, 10})
            System.out.println("n=" + n + " -> " + climbStairs(n));
        System.out.println();

        // ===== 打家劫舍 =====
        System.out.println("=== 一维DP：打家劫舍 ===");
        int[] houses1 = {2, 7, 9, 3, 1};
        System.out.println("房屋金额: " + java.util.Arrays.toString(houses1));
        System.out.println("最大金额: " + rob(houses1));
        int[] houses2 = {1, 2, 3, 1};
        System.out.println("房屋金额: " + java.util.Arrays.toString(houses2));
        System.out.println("最大金额: " + rob(houses2));
        System.out.println();

        // ===== 不同路径数 =====
        System.out.println("=== 二维DP：不同路径数 ===");
        System.out.println("3x7 网格路径数: " + uniquePaths(3, 7));
        System.out.println("3x3 网格路径数: " + uniquePaths(3, 3));
        System.out.println();

        // ===== 最小路径和 =====
        System.out.println("=== 二维DP：最小路径和 ===");
        int[][] grid = {{1,3,1},{1,5,1},{4,2,1}};
        System.out.println("网格:");
        for (int[] row : grid) {
            for (int v : row) System.out.print(v + " ");
            System.out.println();
        }
        minPathSum(grid, true);
    }
}
