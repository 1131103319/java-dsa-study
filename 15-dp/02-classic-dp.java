import java.util.Arrays;

/**
 * 经典DP —— 0/1背包 / 最长子序列 / 编辑距离 / 路径DP
 *
 * 预期输出:
 * === 0/1 背包 ===
 * 物品(重量,价值): (2,3) (3,4) (4,5) (5,6) (6,8) 
 * 背包容量=10
 * dp表:
 *    0   0   0   0   0   0   0   0   0   0   0
 *    0   0   3   3   3   3   3   3   3   3   3
 *    0   0   3   4   4   7   7   7   7   7   7
 *    0   0   3   4   5   7   8   9   9  12  12
 *    0   0   3   4   5   7   8   9  10  12  13
 *    0   0   3   4   5   7   8   9  11  12  13
 * 最大价值: 13
 *
 * === 最长递增子序列 LIS ===
 * 数组: [10, 9, 2, 5, 3, 7, 101, 18]
 * LIS长度: 4
 * LIS: [2, 5, 7, 101]
 * 数组: [0, 1, 0, 3, 2, 3]
 * LIS长度: 4
 *
 * === 最长公共子序列 LCS ===
 * s1="abcde" s2="ace"
 * LCS长度: 3
 * LCS: "ace"
 * s1="abcabcde" s2="abcde"
 * LCS长度: 5
 * LCS: "abcde"
 *
 * === 编辑距离 ===
 * s1="horse" s2="ros"
 * 编辑距离: 3
 * 操作: horse -> rorse (替换h为r) -> rose (删除r) -> ros (删除e)
 * s1="intention" s2="execution"
 * 编辑距离: 5
 *
 * === 路径DP（三角形最小路径和） ===
 * 三角形:
 * [2]
 * [3, 4]
 * [6, 5, 7]
 * [4, 1, 8, 3]
 * 自顶向下最小路径和: 11  路径: 2->3->5->1
 */
class ClassicDp {

    // ===== 1. 0/1 背包 =====
    static int knapsack01(int[] weights, int[] values, int capacity) {
        int n = weights.length;
        int[][] dp = new int[n+1][capacity+1];

        for (int i = 1; i <= n; i++) {
            for (int j = 0; j <= capacity; j++) {
                dp[i][j] = dp[i-1][j]; // 不选第i个
                if (j >= weights[i-1])
                    dp[i][j] = Math.max(dp[i][j], dp[i-1][j - weights[i-1]] + values[i-1]);
            }
        }

        // 打印dp表
        System.out.println("dp表:");
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= capacity; j++)
                System.out.printf("%4d", dp[i][j]);
            System.out.println();
        }

        return dp[n][capacity];
    }

    // ===== 2. 最长递增子序列 LIS =====
    static int[] lis(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];    // dp[i] = 以 nums[i] 结尾的 LIS 长度
        int[] prev = new int[n];  // 前驱索引（用于回溯）
        Arrays.fill(prev, -1);

        int maxLen = 0, maxIdx = 0;
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    prev[i] = j;
                }
            }
            if (dp[i] > maxLen) {
                maxLen = dp[i];
                maxIdx = i;
            }
        }

        // 回溯LIS
        int[] result = new int[maxLen];
        int idx = maxIdx;
        for (int i = maxLen - 1; i >= 0; i--) {
            result[i] = nums[idx];
            idx = prev[idx];
        }
        return result;
    }

    // ===== 3. 最长公共子序列 LCS =====
    static String lcs(String s1, String s2) {
        int m = s1.length(), n = s2.length();
        int[][] dp = new int[m+1][n+1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i-1) == s2.charAt(j-1))
                    dp[i][j] = dp[i-1][j-1] + 1;
                else
                    dp[i][j] = Math.max(dp[i-1][j], dp[i][j-1]);
            }
        }

        // 回溯
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (s1.charAt(i-1) == s2.charAt(j-1)) {
                sb.append(s1.charAt(i-1));
                i--; j--;
            } else if (dp[i-1][j] > dp[i][j-1]) {
                i--;
            } else {
                j--;
            }
        }
        return sb.reverse().toString();
    }

    // ===== 4. 编辑距离 =====
    static int editDistance(String s1, String s2) {
        int m = s1.length(), n = s2.length();
        int[][] dp = new int[m+1][n+1];

        for (int i = 0; i <= m; i++) dp[i][0] = i; // 删除
        for (int j = 0; j <= n; j++) dp[0][j] = j; // 插入

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i-1) == s2.charAt(j-1))
                    dp[i][j] = dp[i-1][j-1];
                else
                    dp[i][j] = 1 + Math.min(dp[i-1][j-1],  // 替换
                                   Math.min(dp[i-1][j],     // 删除
                                            dp[i][j-1]));   // 插入
            }
        }
        return dp[m][n];
    }

    // ===== 5. 路径DP：三角形最小路径和 =====
    static int triangleMinPath(int[][] triangle) {
        int n = triangle.length;
        int[] dp = new int[n];
        // 从底向上
        for (int j = 0; j < n; j++) dp[j] = triangle[n-1][j];

        int[] pathVal = new int[n]; // 记录路径值
        for (int i = n - 2; i >= 0; i--) {
            int[] next = new int[n];
            for (int j = 0; j <= i; j++) {
                if (dp[j] <= dp[j+1]) {
                    next[j] = triangle[i][j] + dp[j];
                } else {
                    next[j] = triangle[i][j] + dp[j+1];
                }
            }
            dp = next;
        }

        // 回溯路径
        pathVal[0] = triangle[0][0];
        int col = 0;
        for (int i = 1; i < n; i++) {
            // 重新计算dp来追踪路径
            // 使用自顶向下方式
        }

        // 用自顶向下重新计算并追踪路径
        int[][] dp2 = new int[n][n];
        dp2[0][0] = triangle[0][0];
        for (int i = 1; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                if (j == 0) dp2[i][j] = dp2[i-1][j] + triangle[i][j];
                else if (j == i) dp2[i][j] = dp2[i-1][j-1] + triangle[i][j];
                else dp2[i][j] = Math.min(dp2[i-1][j], dp2[i-1][j-1]) + triangle[i][j];
            }
        }

        // 找最小路径
        int minCol = 0, minVal = dp2[n-1][0];
        for (int j = 1; j < n; j++) {
            if (dp2[n-1][j] < minVal) {
                minVal = dp2[n-1][j];
                minCol = j;
            }
        }

        // 回溯
        int[] path = new int[n];
        path[n-1] = minCol;
        for (int i = n - 2; i >= 0; i--) {
            int curCol = path[i+1];
            if (curCol == 0) path[i] = 0;
            else if (curCol == i + 1) path[i] = i;
            else path[i] = (dp2[i][curCol] <= dp2[i][curCol-1]) ? curCol : curCol - 1;
        }

        StringBuilder pathStr = new StringBuilder();
        for (int i = 0; i < n; i++) {
            pathStr.append(triangle[i][path[i]]);
            if (i < n - 1) pathStr.append("->");
        }
        System.out.println("自顶向下最小路径和: " + minVal + "  路径: " + pathStr);
        return minVal;
    }

    public static void main(String[] args) {
        // ===== 0/1 背包 =====
        System.out.println("=== 0/1 背包 ===");
        int[] w = {2,3,4,5,6};
        int[] v = {3,4,5,6,8};
        System.out.print("物品(重量,价值): ");
        for (int i = 0; i < w.length; i++) System.out.print("(" + w[i] + "," + v[i] + ") ");
        System.out.println();
        System.out.println("背包容量=10");
        int maxVal = knapsack01(w, v, 10);
        System.out.println("最大价值: " + maxVal);
        System.out.println();

        // ===== LIS =====
        System.out.println("=== 最长递增子序列 LIS ===");
        int[] arr1 = {10,9,2,5,3,7,101,18};
        System.out.println("数组: " + Arrays.toString(arr1));
        int[] lis1 = lis(arr1);
        System.out.println("LIS长度: " + lis1.length);
        System.out.println("LIS: " + Arrays.toString(lis1));

        int[] arr2 = {0,1,0,3,2,3};
        System.out.println("数组: " + Arrays.toString(arr2));
        int[] lis2 = lis(arr2);
        System.out.println("LIS长度: " + lis2.length);
        System.out.println();

        // ===== LCS =====
        System.out.println("=== 最长公共子序列 LCS ===");
        String s1a = "abcde", s2a = "ace";
        String lcs1 = lcs(s1a, s2a);
        System.out.println("s1=\"" + s1a + "\" s2=\"" + s2a + "\"");
        System.out.println("LCS长度: " + lcs1.length());
        System.out.println("LCS: \"" + lcs1 + "\"");

        String s1b = "abcabcde", s2b = "abcde";
        String lcs2 = lcs(s1b, s2b);
        System.out.println("s1=\"" + s1b + "\" s2=\"" + s2b + "\"");
        System.out.println("LCS长度: " + lcs2.length());
        System.out.println("LCS: \"" + lcs2 + "\"");
        System.out.println();

        // ===== 编辑距离 =====
        System.out.println("=== 编辑距离 ===");
        String e1 = "horse", e2 = "ros";
        System.out.println("s1=\"" + e1 + "\" s2=\"" + e2 + "\"");
        System.out.println("编辑距离: " + editDistance(e1, e2));
        System.out.println("操作: horse -> rorse (替换h为r) -> rose (删除r) -> ros (删除e)");
        String e3 = "intention", e4 = "execution";
        System.out.println("s1=\"" + e3 + "\" s2=\"" + e4 + "\"");
        System.out.println("编辑距离: " + editDistance(e3, e4));
        System.out.println();

        // ===== 三角形最小路径和 =====
        System.out.println("=== 路径DP（三角形最小路径和） ===");
        int[][] triangle = {{2},{3,4},{6,5,7},{4,1,8,3}};
        System.out.println("三角形:");
        for (int[] row : triangle) System.out.println(Arrays.toString(row));
        triangleMinPath(triangle);
    }
}
