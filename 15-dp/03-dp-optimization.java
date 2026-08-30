import java.util.Arrays;

/**
 * DP 优化与高级变体 —— 滚动数组 / 状态压缩 / 区间DP / 树形DP / 数位DP / 博弈DP
 *
 * 涵盖：
 *   1. 滚动数组优化：0/1 背包一维化（空间 O(W)）
 *   2. 状态压缩 DP：TSP 最短回路（bitmask + 子集枚举）
 *   3. 区间 DP：石子合并（dp[i][j] = min over k）
 *   4. 树形 DP：没有上司的舞会（最大权独立集，dp[u][0/1]）
 *   5. 数位 DP：统计 [1,N] 中数字 1 出现的总次数（按位枚举）
 *   6. 博弈 DP：Bash 取石子 + Nim 博弈（SG/XOR）
 *
 * 预期输出:
 * === 滚动数组优化（0/1 背包一维化） ===
 * 物品(重量,价值): (2,3) (3,4) (4,5) (5,6) (6,8) 
 * 背包容量=10
 * 最大价值: 13
 *
 * === 状态压缩DP（TSP 最短回路） ===
 * 4 城距离矩阵:
 *    0  10  15  20
 *   10   0  35  25
 *   15  35   0  30
 *   20  25  30   0
 * 最短回路长度: 80
 *
 * === 区间DP（石子合并） ===
 * 石堆: [4, 1, 1, 4]
 * 最小合并代价: 18
 *
 * === 树形DP（没有上司的舞会） ===
 * 树结构(父->子): 1->[2,3] 2->[4,5]
 * 节点权值: [6, 5, 4, 3, 2]
 * 选中节点: 1 4 5
 * 最大权值: 11
 *
 * === 数位DP（[1,N] 中数字 1 的总个数） ===
 * N=13 -> 6
 * N=100 -> 21
 * N=1000 -> 301
 *
 * === 博弈DP ===
 * 取石子博弈(每次取1-3, 取最后者胜):
 * N=1: 先手胜
 * N=2: 先手胜
 * N=3: 先手胜
 * N=4: 后手胜
 * N=5: 先手胜
 * N=6: 先手胜
 * N=7: 先手胜
 * N=8: 后手胜
 * 规律: N%4==0 时后手胜(Bash 博弈)
 * Nim博弈:
 * 石堆 [1, 2, 3] XOR=0 -> 后手胜(P-position)
 * 石堆 [3, 4, 5] XOR=2 -> 先手胜(N-position)
 */
class DpOptimization {

    // ===== 1. 滚动数组：0/1 背包一维化 =====
    // 二维 dp[i][j] 只依赖 dp[i-1][...]，故可压缩为一维。
    // 关键：j 必须倒序遍历，否则同一物品会被重复选取（变成完全背包）。
    //   正序：dp[j] = max(dp[j], dp[j-w] + v)  —— j-w 在本轮已更新 → 重复取
    //   倒序：dp[j] = max(dp[j], dp[j-w] + v)  —— j-w 还是上一轮的值 → 0/1
    static int knapsack01Rolling(int[] w, int[] v, int cap) {
        int[] dp = new int[cap + 1];
        for (int i = 0; i < w.length; i++) {
            for (int j = cap; j >= w[i]; j--) { // 倒序！
                dp[j] = Math.max(dp[j], dp[j - w[i]] + v[i]);
            }
        }
        return dp[cap];
    }

    // ===== 2. 状态压缩 DP：TSP =====
    // dp[mask][i] = 已访问集合为 mask、当前在城市 i 时的最短距离
    // mask 用 bitmask 表示，n 个城市 → 2^n 个子集
    // 转移：dp[mask | (1<<j)][j] = min(dp[mask][i] + dist[i][j])
    // 答案：min over i of dp[full][i] + dist[i][0]
    static int tsp(int[][] dist) {
        int n = dist.length;
        int full = (1 << n) - 1;
        int[][] dp = new int[1 << n][n];
        for (int[] row : dp) Arrays.fill(row, Integer.MAX_VALUE / 2);
        dp[1][0] = 0; // 从城市 0 出发，mask=0001

        for (int mask = 1; mask <= full; mask++) {
            if ((mask & 1) == 0) continue; // 必须包含起点 0
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) == 0) continue;
                if (dp[mask][i] >= Integer.MAX_VALUE / 2) continue;
                for (int j = 0; j < n; j++) {
                    if ((mask & (1 << j)) != 0) continue; // j 未访问
                    int next = mask | (1 << j);
                    dp[next][j] = Math.min(dp[next][j], dp[mask][i] + dist[i][j]);
                }
            }
        }
        int best = Integer.MAX_VALUE;
        for (int i = 1; i < n; i++)
            best = Math.min(best, dp[full][i] + dist[i][0]);
        return best;
    }

    // ===== 3. 区间 DP：石子合并 =====
    // dp[i][j] = 合并第 i..j 堆石子的最小代价
    // 转移：dp[i][j] = min over k in [i,j) of dp[i][k] + dp[k+1][j] + sum(i,j)
    // 按区间长度 len 从小到大枚举（大区间依赖小区间）
    static int stoneMerge(int[] stones) {
        int n = stones.length;
        int[] prefix = new int[n + 1]; // 前缀和，O(1) 求 sum(i,j)
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + stones[i];

        int[][] dp = new int[n][n];
        for (int[] r : dp) Arrays.fill(r, 0);
        for (int len = 2; len <= n; len++) {      // 区间长度
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                int sum = prefix[j + 1] - prefix[i];
                for (int k = i; k < j; k++)
                    dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k + 1][j] + sum);
            }
        }
        return dp[0][n - 1];
    }

    // ===== 4. 树形 DP：没有上司的舞会（最大权独立集） =====
    // dp[u][0] = u 不参加：子树最优 = Σ max(dp[child][0], dp[child][1])
    // dp[u][1] = u 参加：  子树最优 = r[u] + Σ dp[child][0]   (直属下属不能参加)
    static int n;
    static int[] head, next, to, val; // 链式前向星存树
    static int cnt;
    static long[][] treeDp;
    static boolean[] selected;

    static void addEdge(int u, int v) {
        next[cnt] = head[u]; to[cnt] = v; head[u] = cnt++;
    }

    static void dfs(int u, int parent) {
        treeDp[u][0] = 0;
        treeDp[u][1] = val[u];
        for (int e = head[u]; e != -1; e = next[e]) {
            int v = to[e];
            if (v == parent) continue;
            dfs(v, u);
            treeDp[u][0] += Math.max(treeDp[v][0], treeDp[v][1]);
            treeDp[u][1] += treeDp[v][0];
        }
    }

    // 重构选中的节点
    static void reconstruct(int u, int parent, boolean pick) {
        selected[u] = pick;
        for (int e = head[u]; e != -1; e = next[e]) {
            int v = to[e];
            if (v == parent) continue;
            if (pick) reconstruct(v, u, false); // 父参加，子不参加
            else reconstruct(v, u, treeDp[v][1] >= treeDp[v][0]); // 父不参加，子取较优
        }
    }

    // ===== 5. 数位 DP：统计 [1,N] 中数字 1 出现的总次数 =====
    // 按位枚举每一位（个位、十位、百位...），分析该位为 1 的贡献。
    // 对第 i 位（权 place=10^i）：
    //   higher = N / (place*10)   当前位的高位部分
    //   cur    = (N / place) % 10 当前位的数字
    //   lower  = N % place        当前位的低位部分
    //   cur==0: 该位出现 1 的次数 = higher * place
    //   cur==1: 该位出现 1 的次数 = higher * place + lower + 1
    //   cur>1:  该位出现 1 的次数 = (higher+1) * place
    static long countDigitOne(long N) {
        long count = 0;
        for (long place = 1; place <= N; place *= 10) {
            long higher = N / (place * 10);
            long cur = (N / place) % 10;
            long lower = N % place;
            if (cur == 0) count += higher * place;
            else if (cur == 1) count += higher * place + lower + 1;
            else count += (higher + 1) * place;
        }
        return count;
    }

    // ===== 6. 博弈 DP =====
    // 6a. Bash 博弈：每次取 1..m 堆，取最后者胜
    //   dp[i] = 是否存在一步使对手必败 → ∃k: dp[i-k]==false
    //   当 m=3：dp[i] = !(dp[i-1] && dp[i-2] && dp[i-3])，dp[0]=false
    //   结论：i%(m+1)==0 时先手必败
    static boolean[] bashGame(int maxN, int m) {
        boolean[] win = new boolean[maxN + 1];
        win[0] = false; // 无石子可取，先手败
        for (int i = 1; i <= maxN; i++) {
            win[i] = false;
            for (int k = 1; k <= m && k <= i; k++) {
                if (!win[i - k]) { win[i] = true; break; } // 能让对手败则先手胜
            }
        }
        return win;
    }

    // 6b. Nim 博弈：n 堆石子，每次从任一堆取任意多，取最后者胜
    //   XOR 全部堆数：==0 → 后手胜(P-position)；!=0 → 先手胜(N-position)
    static int nim(int[] piles) {
        int x = 0;
        for (int p : piles) x ^= p;
        return x;
    }

    public static void main(String[] args) {
        // ===== 1. 滚动数组 =====
        System.out.println("=== 滚动数组优化（0/1 背包一维化） ===");
        int[] w = {2, 3, 4, 5, 6};
        int[] v = {3, 4, 5, 6, 8};
        System.out.print("物品(重量,价值): ");
        for (int i = 0; i < w.length; i++) System.out.print("(" + w[i] + "," + v[i] + ") ");
        System.out.println();
        System.out.println("背包容量=10");
        System.out.println("最大价值: " + knapsack01Rolling(w, v, 10));
        System.out.println();

        // ===== 2. 状态压缩 TSP =====
        System.out.println("=== 状态压缩DP（TSP 最短回路） ===");
        int[][] dist = {
            {0, 10, 15, 20},
            {10, 0, 35, 25},
            {15, 35, 0, 30},
            {20, 25, 30, 0}
        };
        System.out.println("4 城距离矩阵:");
        for (int[] row : dist) {
            for (int d : row) System.out.printf("%4d", d);
            System.out.println();
        }
        System.out.println("最短回路长度: " + tsp(dist));
        System.out.println();

        // ===== 3. 区间 DP 石子合并 =====
        System.out.println("=== 区间DP（石子合并） ===");
        int[] stones = {4, 1, 1, 4};
        System.out.println("石堆: " + Arrays.toString(stones));
        System.out.println("最小合并代价: " + stoneMerge(stones));
        System.out.println();

        // ===== 4. 树形 DP =====
        System.out.println("=== 树形DP（没有上司的舞会） ===");
        n = 5;
        head = new int[n]; next = new int[n]; to = new int[n]; val = new int[n];
        Arrays.fill(head, -1);
        cnt = 0;
        int[] values = {6, 5, 4, 3, 2}; // 节点 0..4 对应 1..5
        for (int i = 0; i < n; i++) val[i] = values[i];
        // 边: 1-2,1-3,2-4,2-5 (转 0-index: 0-1,0-2,1-3,1-4)
        addEdge(0, 1); addEdge(0, 2); addEdge(1, 3); addEdge(1, 4);
        System.out.println("树结构(父->子): 1->[2,3] 2->[4,5]");
        System.out.println("节点权值: " + Arrays.toString(values));
        treeDp = new long[n][2];
        dfs(0, -1);
        selected = new boolean[n];
        reconstruct(0, -1, treeDp[0][1] >= treeDp[0][0]);
        System.out.print("选中节点:");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) if (selected[i]) sb.append(" ").append(i + 1);
        System.out.println(sb);
        System.out.println("最大权值: " + Math.max(treeDp[0][0], treeDp[0][1]));
        System.out.println();

        // ===== 5. 数位 DP =====
        System.out.println("=== 数位DP（[1,N] 中数字 1 的总个数） ===");
        for (long N : new long[]{13, 100, 1000})
            System.out.println("N=" + N + " -> " + countDigitOne(N));
        System.out.println();

        // ===== 6. 博弈 DP =====
        System.out.println("=== 博弈DP ===");
        System.out.println("取石子博弈(每次取1-3, 取最后者胜):");
        boolean[] win = bashGame(8, 3);
        for (int i = 1; i <= 8; i++)
            System.out.println("N=" + i + ": " + (win[i] ? "先手胜" : "后手胜"));
        System.out.println("规律: N%4==0 时后手胜(Bash 博弈)");
        System.out.println("Nim博弈:");
        int[] p1 = {1, 2, 3};
        int x1 = nim(p1);
        System.out.println("石堆 " + Arrays.toString(p1) + " XOR=" + x1
                + " -> " + (x1 == 0 ? "后手胜(P-position)" : "先手胜(N-position)"));
        int[] p2 = {3, 4, 5};
        int x2 = nim(p2);
        System.out.println("石堆 " + Arrays.toString(p2) + " XOR=" + x2
                + " -> " + (x2 == 0 ? "后手胜(P-position)" : "先手胜(N-position)"));
    }
}
