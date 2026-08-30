import java.util.*;

// 最短路径: Dijkstra(单源非负权) + Bellman-Ford(单源含负权) + Floyd-Warshall(全源)
// 预期输出:
// === 图结构 ===
// 0 -> (1,4) (2,1)
// 1 -> (3,1)
// 2 -> (1,2) (3,5)
// 3 -> (4,3)
// 4 ->
// === Dijkstra (源点 0) ===
// 距离: [0, 3, 1, 4, 7]
// 路径:
//   0: 0 (dist=0)
//   1: 0 -> 2 -> 1 (dist=3)
//   2: 0 -> 2 (dist=1)
//   3: 0 -> 2 -> 1 -> 3 (dist=4)
//   4: 0 -> 2 -> 1 -> 3 -> 4 (dist=7)
// === Bellman-Ford (源点 0) ===
// 距离: [0, 3, 1, 4, 7]
// 迭代次数: 3
// 无负环: true
// === Floyd-Warshall (全源) ===
// 距离矩阵:
//   0  3  1  4  7
//   ∞  0  ∞  1  4
//   ∞  2  0  3  6
//   ∞  ∞  ∞  0  3
//   ∞  ∞  ∞  ∞  0
// 路径 0 -> 4: 0 -> 2 -> 1 -> 3 -> 4 (dist=7)
class ShortestPath {

    static final int INF = Integer.MAX_VALUE / 2;

    // 邻接表（带权有向图）
    static List<List<int[]>> buildWeighted(int n, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(new int[]{e[1], e[2]});
        for (List<int[]> l : adj) l.sort((a, b) -> a[0] - b[0]);
        return adj;
    }

    static void printGraph(List<List<int[]>> adj) {
        for (int i = 0; i < adj.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (int[] e : adj.get(i)) sb.append("(").append(e[0]).append(",").append(e[1]).append(") ");
            System.out.println(i + " -> " + sb.toString().trim());
        }
    }

    // ---- Dijkstra ----
    static void dijkstra(List<List<int[]>> adj, int src) {
        int n = adj.size();
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;
        // PriorityQueue: [dist, node]
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.offer(new int[]{0, src});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int d = cur[0], u = cur[1];
            if (d > dist[u]) continue; // 过期条目
            for (int[] e : adj.get(u)) {
                int v = e[0], w = e[1];
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    pq.offer(new int[]{dist[v], v});
                }
            }
        }
        System.out.println("距离: " + distArr(dist));
        System.out.println("路径:");
        for (int i = 0; i < n; i++) {
            if (dist[i] == INF) {
                System.out.println("  " + i + ": 不可达");
            } else {
                List<Integer> path = new ArrayList<>();
                for (int x = i; x != -1; x = prev[x]) path.add(x);
                Collections.reverse(path);
                System.out.println("  " + i + ": " + pathStr(path) + " (dist=" + dist[i] + ")");
            }
        }
    }

    // ---- Bellman-Ford ----
    static void bellmanFord(int n, int[][] edges, int src) {
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;
        int iterations = 0;
        boolean updated;
        for (int i = 0; i < n - 1; i++) {
            updated = false;
            for (int[] e : edges) {
                if (dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    prev[e[1]] = e[0];
                    updated = true;
                }
            }
            iterations++;
            if (!updated) break;
        }
        // 检测负环
        boolean hasNegCycle = false;
        for (int[] e : edges) {
            if (dist[e[0]] + e[2] < dist[e[1]]) { hasNegCycle = true; break; }
        }
        System.out.println("距离: " + distArr(dist));
        System.out.println("迭代次数: " + iterations);
        System.out.println("无负环: " + !hasNegCycle);
    }

    // ---- Floyd-Warshall ----
    static void floyd(int n, int[][] weights) {
        int[][] dist = new int[n][n];
        int[][] next = new int[n][n]; // next[u][v] = 路径上 u 的下一跳
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = (i == j) ? 0 : (weights[i][j] > 0 ? weights[i][j] : INF);
                next[i][j] = (weights[i][j] > 0 || i == j) ? j : -1;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }
        System.out.println("距离矩阵:");
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder("  ");
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= INF) sb.append("∞");
                else sb.append(dist[i][j]);
                sb.append(spaces(dist[i][j]));
            }
            System.out.println(sb.toString().stripTrailing());
        }
        // 打印 0 -> 4 的路径
        System.out.print("路径 0 -> 4: ");
        List<Integer> path = new ArrayList<>();
        int cur = 0;
        while (cur != -1 && cur != 4) {
            path.add(cur);
            cur = next[cur][4];
        }
        if (cur == 4) {
            path.add(4);
            System.out.println(pathStr(path) + " (dist=" + dist[0][4] + ")");
        } else {
            System.out.println("不可达");
        }
    }

    // ---- 格式化辅助 ----
    static String distArr(int[] dist) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < dist.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(dist[i] >= INF ? "∞" : dist[i]);
        }
        return sb.append("]").toString();
    }

    static String pathStr(List<Integer> path) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(path.get(i));
        }
        return sb.toString();
    }

    static String spaces(int v) {
        if (v >= INF) return "  ";
        if (v < 10) return "  ";
        return " ";
    }

    public static void main(String[] args) {
        int n = 5;
        int[][] edges = {{0,1,4},{0,2,1},{1,3,1},{2,1,2},{2,3,5},{3,4,3}};
        List<List<int[]>> adj = buildWeighted(n, edges);

        System.out.println("=== 图结构 ===");
        printGraph(adj);

        System.out.println("=== Dijkstra (源点 0) ===");
        dijkstra(adj, 0);

        System.out.println("=== Bellman-Ford (源点 0) ===");
        bellmanFord(n, edges, 0);

        System.out.println("=== Floyd-Warshall (全源) ===");
        int[][] weights = new int[n][n];
        for (int[] e : edges) weights[e[0]][e[1]] = e[2];
        floyd(n, weights);
    }
}
