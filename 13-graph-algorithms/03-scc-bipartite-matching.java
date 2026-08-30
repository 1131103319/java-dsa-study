import java.util.*;

// 强连通分量(Tarjan + Kosaraju) + 二分图判定 + 匈牙利匹配
// 预期输出:
// === 有向图结构 ===
// 0 -> 1 2
// 1 -> 2
// 2 -> 0
// 3 -> 2
// 4 -> 3 5
// 5 -> 4
// === Tarjan SCC ===
// SCC 0: [2, 1, 0]
// SCC 1: [3]
// SCC 2: [5, 4]
// 共 3 个 SCC
// === Kosaraju SCC ===
// SCC 0: [4, 5]
// SCC 1: [3]
// SCC 2: [0, 2, 1]
// 共 3 个 SCC
// === 二分图判定 ===
// 偶环图(6顶点): 是二分图, 着色=[0, 1, 0, 1, 0, 1]
// 奇环图(3顶点): 不是二分图
// === 匈牙利算法(二分图最大匹配) ===
// 匹配结果:
//   右0 <- 左1
//   右1 <- 左0
//   右2 <- 左3
//   右3 <- 左2
// 最大匹配数: 4
class SccBipartiteMatching {

    static List<List<Integer>> buildDirected(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(e[1]);
        for (List<Integer> l : adj) Collections.sort(l);
        return adj;
    }

    static void printGraph(List<List<Integer>> adj) {
        for (int i = 0; i < adj.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (int v : adj.get(i)) sb.append(v).append(" ");
            System.out.println(i + " -> " + sb.toString().trim());
        }
    }

    static String listFmt(List<Integer> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i));
        }
        return sb.append("]").toString();
    }

    // ============ Tarjan SCC ============
    static int[] tarjanIdx, tarjanLow;
    static boolean[] tarjanOnStack;
    static Deque<Integer> tarjanStack;
    static int tarjanTimer;
    static List<List<Integer>> tarjanSCCs;

    static void tarjan(List<List<Integer>> adj) {
        int n = adj.size();
        tarjanIdx = new int[n];
        tarjanLow = new int[n];
        tarjanOnStack = new boolean[n];
        tarjanStack = new ArrayDeque<>();
        tarjanTimer = 0;
        tarjanSCCs = new ArrayList<>();
        Arrays.fill(tarjanIdx, -1);
        for (int i = 0; i < n; i++) {
            if (tarjanIdx[i] == -1) tarjanDFS(adj, i);
        }
        int count = tarjanSCCs.size();
        for (int i = 0; i < count; i++) {
            System.out.println("SCC " + i + ": " + listFmt(tarjanSCCs.get(i)));
        }
        System.out.println("共 " + count + " 个 SCC");
    }

    static void tarjanDFS(List<List<Integer>> adj, int u) {
        tarjanIdx[u] = tarjanLow[u] = tarjanTimer++;
        tarjanStack.push(u);
        tarjanOnStack[u] = true;
        for (int v : adj.get(u)) {
            if (tarjanIdx[v] == -1) {
                tarjanDFS(adj, v);
                tarjanLow[u] = Math.min(tarjanLow[u], tarjanLow[v]);
            } else if (tarjanOnStack[v]) {
                tarjanLow[u] = Math.min(tarjanLow[u], tarjanIdx[v]);
            }
        }
        if (tarjanLow[u] == tarjanIdx[u]) {
            List<Integer> scc = new ArrayList<>();
            int v;
            do {
                v = tarjanStack.pop();
                tarjanOnStack[v] = false;
                scc.add(v);
            } while (v != u);
            tarjanSCCs.add(scc);
        }
    }

    // ============ Kosaraju SCC ============
    static void kosaraju(List<List<Integer>> adj) {
        int n = adj.size();
        // 第一遍 DFS: 记录完成顺序
        boolean[] visited = new boolean[n];
        Deque<Integer> finishStack = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (!visited[i]) kosarajuDFS1(adj, i, visited, finishStack);
        }
        // 构建转置图
        List<List<Integer>> radj = new ArrayList<>();
        for (int i = 0; i < n; i++) radj.add(new ArrayList<>());
        for (int u = 0; u < n; u++)
            for (int v : adj.get(u)) radj.get(v).add(u);
        for (List<Integer> l : radj) Collections.sort(l);

        // 第二遍 DFS: 按完成逆序在转置图上收集 SCC
        Arrays.fill(visited, false);
        List<List<Integer>> sccs = new ArrayList<>();
        while (!finishStack.isEmpty()) {
            int u = finishStack.pop();
            if (!visited[u]) {
                List<Integer> scc = new ArrayList<>();
                kosarajuDFS2(radj, u, visited, scc);
                sccs.add(scc);
            }
        }
        int count = sccs.size();
        for (int i = 0; i < count; i++) {
            System.out.println("SCC " + i + ": " + listFmt(sccs.get(i)));
        }
        System.out.println("共 " + count + " 个 SCC");
    }

    static void kosarajuDFS1(List<List<Integer>> adj, int u, boolean[] visited, Deque<Integer> finishStack) {
        visited[u] = true;
        for (int v : adj.get(u)) {
            if (!visited[v]) kosarajuDFS1(adj, v, visited, finishStack);
        }
        finishStack.push(u);
    }

    static void kosarajuDFS2(List<List<Integer>> radj, int u, boolean[] visited, List<Integer> scc) {
        visited[u] = true;
        scc.add(u);
        for (int v : radj.get(u)) {
            if (!visited[v]) kosarajuDFS2(radj, v, visited, scc);
        }
    }

    // ============ 二分图判定（BFS 染色）============
    static void bipartiteCheck(int n, int[][] edges, String label) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        for (List<Integer> l : adj) Collections.sort(l);

        int[] color = new int[n];
        Arrays.fill(color, -1);
        boolean isBipartite = true;
        for (int i = 0; i < n && isBipartite; i++) {
            if (color[i] == -1) {
                Queue<Integer> q = new ArrayDeque<>();
                color[i] = 0;
                q.offer(i);
                while (!q.isEmpty() && isBipartite) {
                    int u = q.poll();
                    for (int v : adj.get(u)) {
                        if (color[v] == -1) {
                            color[v] = 1 - color[u];
                            q.offer(v);
                        } else if (color[v] == color[u]) {
                            isBipartite = false;
                            break;
                        }
                    }
                }
            }
        }
        if (isBipartite) {
            System.out.println(label + ": 是二分图, 着色=" + Arrays.toString(color));
        } else {
            System.out.println(label + ": 不是二分图");
        }
    }

    // ============ 匈牙利算法（二分图最大匹配）============
    static int[] match; // match[r] = 左侧匹配的顶点, -1 表示未匹配
    static boolean[] used;

    static void hungarian(int leftN, int rightN, int[][] adjLists) {
        match = new int[rightN];
        Arrays.fill(match, -1);
        int result = 0;
        for (int u = 0; u < leftN; u++) {
            used = new boolean[rightN];
            if (hungarianDFS(u, adjLists)) result++;
        }
        System.out.println("匹配结果:");
        for (int r = 0; r < rightN; r++) {
            if (match[r] != -1) {
                System.out.println("  右" + r + " <- 左" + match[r]);
            }
        }
        System.out.println("最大匹配数: " + result);
    }

    static boolean hungarianDFS(int u, int[][] adjLists) {
        for (int v : adjLists[u]) {
            if (!used[v]) {
                used[v] = true;
                if (match[v] == -1 || hungarianDFS(match[v], adjLists)) {
                    match[v] = u;
                    return true;
                }
            }
        }
        return false;
    }

    public static void main(String[] args) {
        // 有向图: 0->1, 0->2, 1->2, 2->0, 3->2, 4->3, 4->5, 5->4
        int n = 6;
        int[][] dEdges = {{0,1},{0,2},{1,2},{2,0},{3,2},{4,3},{4,5},{5,4}};
        List<List<Integer>> adj = buildDirected(n, dEdges);

        System.out.println("=== 有向图结构 ===");
        printGraph(adj);

        System.out.println("=== Tarjan SCC ===");
        tarjan(adj);

        System.out.println("=== Kosaraju SCC ===");
        kosaraju(adj);

        System.out.println("=== 二分图判定 ===");
        // 偶环: 0-1-2-3-4-5-0 (6个顶点, 偶环)
        bipartiteCheck(6, new int[][]{{0,1},{1,2},{2,3},{3,4},{4,5},{5,0}}, "偶环图(6顶点)");
        // 奇环: 0-1-2-0 (3个顶点, 奇环)
        bipartiteCheck(3, new int[][]{{0,1},{1,2},{2,0}}, "奇环图(3顶点)");

        System.out.println("=== 匈牙利算法(二分图最大匹配) ===");
        // 左 4 个, 右 4 个
        // 左0 -> 右0, 右1
        // 左1 -> 右0
        // 左2 -> 右2, 右3
        // 左3 -> 右2
        int[][] adjLists = {{0,1},{0},{2,3},{2}};
        hungarian(4, 4, adjLists);
    }
}
