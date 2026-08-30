import java.util.*;

// 图的两种表示方式 + BFS 广度优先搜索
// 预期输出:
// === 邻接矩阵 ===
//   0 1 1 0 0 0
//   1 0 1 1 0 0
//   1 1 0 0 1 0
//   0 1 0 0 1 1
//   0 0 1 1 0 0
//   0 0 0 1 0 0
// === 邻接表 ===
// 0 -> 1 2
// 1 -> 0 2 3
// 2 -> 0 1 4
// 3 -> 1 4 5
// 4 -> 2 3
// 5 -> 3
// === BFS (从顶点0开始) ===
// 访问顺序: 0 1 2 3 4 5
// 距离数组: [0, 1, 1, 2, 2, 3]
class GraphRepresentationBFS {

    // ---- 邻接矩阵 ----
    static int[][] buildMatrix(int n, int[][] edges) {
        int[][] m = new int[n][n];
        for (int[] e : edges) {
            m[e[0]][e[1]] = 1;
            m[e[1]][e[0]] = 1; // 无向图
        }
        return m;
    }

    static void printMatrix(int[][] m) {
        for (int[] row : m) {
            StringBuilder sb = new StringBuilder("  ");
            for (int j = 0; j < row.length; j++) {
                sb.append(row[j]);
                if (j < row.length - 1) sb.append(" ");
            }
            System.out.println(sb);
        }
    }

    // ---- 邻接表 ----
    static List<List<Integer>> buildAdjList(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]); // 无向图
        }
        // 保证邻居有序，从而 BFS/DFS 顺序确定
        for (List<Integer> list : adj) Collections.sort(list);
        return adj;
    }

    static void printAdjList(List<List<Integer>> adj) {
        for (int i = 0; i < adj.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (int v : adj.get(i)) sb.append(v).append(" ");
            System.out.println(i + " -> " + sb.toString().trim());
        }
    }

    // ---- BFS ----
    static int[] bfs(List<List<Integer>> adj, int start) {
        int n = adj.size();
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        Queue<Integer> q = new ArrayDeque<>();
        dist[start] = 0;
        q.offer(start);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : adj.get(u)) {
                if (dist[v] == -1) {
                    dist[v] = dist[u] + 1;
                    q.offer(v);
                }
            }
        }
        System.out.println("访问顺序: " + order.toString().replace("[", "").replace("]", "").replace(",", ""));
        System.out.println("距离数组: " + Arrays.toString(dist));
        return dist;
    }

    public static void main(String[] args) {
        int n = 6;
        int[][] edges = {{0,1},{0,2},{1,2},{1,3},{2,4},{3,4},{3,5}};

        int[][] matrix = buildMatrix(n, edges);
        System.out.println("=== 邻接矩阵 ===");
        printMatrix(matrix);

        List<List<Integer>> adj = buildAdjList(n, edges);
        System.out.println("=== 邻接表 ===");
        printAdjList(adj);

        System.out.println("=== BFS (从顶点0开始) ===");
        bfs(adj, 0);
    }
}
