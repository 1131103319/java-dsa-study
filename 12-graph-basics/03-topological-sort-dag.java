import java.util.*;

// 拓扑排序: Kahn 算法(基于入度) + DFS 后序逆序; DAG 判定
// 预期输出:
// === 原始 DAG ===
// 0 -> 1 3
// 1 -> 2 3
// 2 -> 5
// 3 -> 4
// 4 -> 5
// 5 ->
// === Kahn 拓扑排序 ===
// 入度: [0, 1, 1, 2, 1, 2]
// 出队顺序: 0 1 2 3 4 5
// 拓扑序: [0, 1, 2, 3, 4, 5]
// === DFS 拓扑排序 ===
// 拓扑序: [0, 1, 3, 4, 2, 5]
// === DAG 判定 ===
// 该有向图是 DAG: true
class TopologicalSortDag {

    static List<List<Integer>> buildDAG(int n, int[][] edges) {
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

    // ---- Kahn 算法 ----
    static List<Integer> kahn(List<List<Integer>> adj) {
        int n = adj.size();
        int[] inDeg = new int[n];
        for (int u = 0; u < n; u++)
            for (int v : adj.get(u)) inDeg[v]++;
        System.out.println("入度: " + Arrays.toString(inDeg));

        // 用普通队列; 同层按入度归零顺序入队
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            if (inDeg[i] == 0) q.offer(i);

        List<Integer> order = new ArrayList<>();
        StringBuilder dequeOrder = new StringBuilder("出队顺序: ");
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            dequeOrder.append(u).append(" ");
            for (int v : adj.get(u)) {
                inDeg[v]--;
                if (inDeg[v] == 0) q.offer(v);
            }
        }
        System.out.println(dequeOrder.toString().trim());
        return order;
    }

    // ---- DFS 后序逆序拓扑排序 ----
    static List<Integer> dfsTopo(List<List<Integer>> adj) {
        int n = adj.size();
        boolean[] visited = new boolean[n];
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (!visited[i]) dfsTopoHelper(adj, i, visited, stack);
        }
        List<Integer> order = new ArrayList<>();
        while (!stack.isEmpty()) order.add(stack.pop());
        return order;
    }

    static void dfsTopoHelper(List<List<Integer>> adj, int u, boolean[] visited, Deque<Integer> stack) {
        visited[u] = true;
        for (int v : adj.get(u)) {
            if (!visited[v]) dfsTopoHelper(adj, v, visited, stack);
        }
        stack.push(u); // 后序: 完成时压栈
    }

    // ---- DAG 判定（有向图环检测）----
    static boolean isDAG(List<List<Integer>> adj) {
        int n = adj.size();
        int[] state = new int[n]; // 0=白,1=灰,2=黑
        for (int i = 0; i < n; i++) {
            if (state[i] == 0) {
                if (hasCycleDFS(adj, i, state)) return false;
            }
        }
        return true;
    }

    static boolean hasCycleDFS(List<List<Integer>> adj, int u, int[] state) {
        state[u] = 1;
        for (int v : adj.get(u)) {
            if (state[v] == 1) return true; // 回边 -> 环
            if (state[v] == 0 && hasCycleDFS(adj, v, state)) return true;
        }
        state[u] = 2;
        return false;
    }

    static String listFmt(List<Integer> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i));
        }
        return sb.append("]").toString();
    }

    public static void main(String[] args) {
        int n = 6;
        int[][] edges = {{0,1},{0,3},{1,2},{1,3},{2,5},{3,4},{4,5}};
        List<List<Integer>> adj = buildDAG(n, edges);

        System.out.println("=== 原始 DAG ===");
        printGraph(adj);

        System.out.println("=== Kahn 拓扑排序 ===");
        List<Integer> kahnOrder = kahn(adj);
        System.out.println("拓扑序: " + listFmt(kahnOrder));

        System.out.println("=== DFS 拓扑排序 ===");
        List<Integer> dfsOrder = dfsTopo(adj);
        System.out.println("拓扑序: " + listFmt(dfsOrder));

        System.out.println("=== DAG 判定 ===");
        System.out.println("该有向图是 DAG: " + isDAG(adj));
    }
}
