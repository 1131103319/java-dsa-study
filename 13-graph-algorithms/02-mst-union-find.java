import java.util.*;

// 最小生成树: Prim + Kruskal; 并查集 Union-Find
// 预期输出:
// === 图结构(无向带权) ===
// 边集: (0,1,1) (0,2,5) (0,3,5) (1,2,2) (1,3,2) (2,3,3) (2,4,6) (3,4,4)
// === Union-Find 演示 ===
// find(3)=0, find(4)=4
// union(3,4): 合并成功
// find(3)=0, find(4)=0
// union(3,4): 已在同一集合, 跳过
// 路径压缩后 parent: [0, 0, 0, 0, 0]
// === Prim (从顶点0开始) ===
// 加入边: 0 -- 1 (w=1)
// 加入边: 1 -- 2 (w=2)
// 加入边: 1 -- 3 (w=2)
// 加入边: 3 -- 4 (w=4)
// MST 总权重: 9
// === Kruskal ===
// 加入边: 0 -- 1 (w=1)
// 加入边: 1 -- 2 (w=2)
// 加入边: 1 -- 3 (w=2)
// 加入边: 3 -- 4 (w=4)
// MST 总权重: 9
class MstUnionFind {

    // ---- 并查集 ----
    static int[] parent, rank_;

    static void ufInit(int n) {
        parent = new int[n];
        rank_ = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
    }

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]); // 路径压缩
        return parent[x];
    }

    static boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false; // 已在同一集合
        // 按秩合并
        if (rank_[ra] < rank_[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        if (rank_[ra] == rank_[rb]) rank_[ra]++;
        return true;
    }

    static void ufDemo(int n) {
        ufInit(n);
        // 手动 union(0,1), union(1,2), union(0,3) -> {0,1,2,3} 一组, {4} 独立
        union(0,1); union(1,2); union(0,3);
        System.out.println("find(3)=" + find(3) + ", find(4)=" + find(4));
        System.out.println("union(3,4): " + (union(3,4) ? "合并成功" : "已在同一集合"));
        System.out.println("find(3)=" + find(3) + ", find(4)=" + find(4));
        System.out.println("union(3,4): " + (union(3,4) ? "合并成功" : "已在同一集合, 跳过"));
        // 强制路径压缩
        for (int i = 0; i < n; i++) find(i);
        System.out.println("路径压缩后 parent: " + Arrays.toString(parent));
    }

    // ---- Prim ----
    static void prim(int n, int[][] weights) {
        boolean[] inMST = new boolean[n];
        int[] minEdge = new int[n]; // 连接到 MST 的最小边权
        int[] parent = new int[n];
        Arrays.fill(minEdge, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        minEdge[0] = 0;
        int totalWeight = 0;
        for (int i = 0; i < n; i++) {
            // 找最小权边对应的顶点
            int u = -1;
            for (int v = 0; v < n; v++) {
                if (!inMST[v] && (u == -1 || minEdge[v] < minEdge[u])) u = v;
            }
            inMST[u] = true;
            totalWeight += minEdge[u];
            if (parent[u] != -1) {
                System.out.println("加入边: " + parent[u] + " -- " + u + " (w=" + minEdge[u] + ")");
            }
            // 更新邻接边的最小权
            for (int v = 0; v < n; v++) {
                if (!inMST[v] && weights[u][v] > 0 && weights[u][v] < minEdge[v]) {
                    minEdge[v] = weights[u][v];
                    parent[v] = u;
                }
            }
        }
        System.out.println("MST 总权重: " + totalWeight);
    }

    // ---- Kruskal ----
    static void kruskal(int n, int[][] edges) {
        // 按权重排序
        int[][] sorted = edges.clone();
        Arrays.sort(sorted, (a, b) -> a[2] - b[2]);
        ufInit(n);
        int totalWeight = 0;
        int edgeCount = 0;
        for (int[] e : sorted) {
            if (union(e[0], e[1])) {
                System.out.println("加入边: " + e[0] + " -- " + e[1] + " (w=" + e[2] + ")");
                totalWeight += e[2];
                edgeCount++;
                if (edgeCount == n - 1) break;
            }
        }
        System.out.println("MST 总权重: " + totalWeight);
    }

    public static void main(String[] args) {
        int n = 5;
        int[][] edges = {{0,1,1},{0,2,5},{0,3,5},{1,2,2},{1,3,2},{2,3,3},{2,4,6},{3,4,4}};

        System.out.println("=== 图结构(无向带权) ===");
        StringBuilder sb = new StringBuilder("边集: ");
        for (int[] e : edges) sb.append("(").append(e[0]).append(",").append(e[1]).append(",").append(e[2]).append(") ");
        System.out.println(sb.toString().trim());

        System.out.println("=== Union-Find 演示 ===");
        ufDemo(n);

        // 构建权重矩阵
        int[][] weights = new int[n][n];
        for (int[] e : edges) {
            weights[e[0]][e[1]] = e[2];
            weights[e[1]][e[0]] = e[2];
        }

        System.out.println("=== Prim (从顶点0开始) ===");
        prim(n, weights);

        System.out.println("=== Kruskal ===");
        kruskal(n, edges);
    }
}
