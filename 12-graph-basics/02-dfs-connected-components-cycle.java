import java.util.*;

// DFS 深度优先搜索 + 连通分量 + 环检测（无向图/有向图）
// 预期输出:
// === DFS 递归 (从顶点0开始) ===
// 访问顺序: [0, 1, 2, 4, 3, 5]
// === DFS 迭代 (从顶点0开始) ===
// 访问顺序: [0, 1, 2, 4, 3, 5]
// === 连通分量 ===
// 顶点 0 -> 分量 0: [0, 1, 2, 4, 3, 5]
// 顶点 6 -> 分量 1: [6, 7]
// 共 2 个连通分量
// === 无向图环检测 ===
// 无向图含环: true (环边: 3 -- 1)
// === 有向图环检测 ===
// 有向图含环: true (环路径: 1 -> 2 -> 3 -> 1)
class DfsConnectedComponentsCycle {

    static List<List<Integer>> buildUndirected(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        for (List<Integer> l : adj) Collections.sort(l);
        return adj;
    }

    static List<List<Integer>> buildDirected(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(e[1]);
        for (List<Integer> l : adj) Collections.sort(l);
        return adj;
    }

    // ---- DFS 递归 ----
    static void dfsRec(List<List<Integer>> adj, int start) {
        int n = adj.size();
        boolean[] visited = new boolean[n];
        List<Integer> order = new ArrayList<>();
        dfsRecHelper(adj, start, visited, order);
        System.out.println("访问顺序: " + listFmt(order));
    }

    static void dfsRecHelper(List<List<Integer>> adj, int u, boolean[] visited, List<Integer> order) {
        visited[u] = true;
        order.add(u);
        for (int v : adj.get(u)) {
            if (!visited[v]) dfsRecHelper(adj, v, visited, order);
        }
    }

    // ---- DFS 迭代（用栈模拟，逆序压栈保证升序访问）----
    static void dfsIter(List<List<Integer>> adj, int start) {
        int n = adj.size();
        boolean[] visited = new boolean[n];
        List<Integer> order = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (visited[u]) continue;
            visited[u] = true;
            order.add(u);
            // 逆序压入，使最小邻居先弹出
            List<Integer> nbrs = adj.get(u);
            for (int i = nbrs.size() - 1; i >= 0; i--) {
                int v = nbrs.get(i);
                if (!visited[v]) stack.push(v);
            }
        }
        System.out.println("访问顺序: " + listFmt(order));
    }

    // ---- 连通分量（无向图）----
    static void connectedComponents(List<List<Integer>> adj) {
        int n = adj.size();
        boolean[] visited = new boolean[n];
        int count = 0;
        List<List<Integer>> comps = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                List<Integer> comp = new ArrayList<>();
                dfsCollect(adj, i, visited, comp);
                comps.add(comp);
                System.out.println("顶点 " + i + " -> 分量 " + count + ": " + listFmt(comp));
                count++;
            }
        }
        System.out.println("共 " + count + " 个连通分量");
    }

    static void dfsCollect(List<List<Integer>> adj, int u, boolean[] visited, List<Integer> comp) {
        visited[u] = true;
        comp.add(u);
        for (int v : adj.get(u)) {
            if (!visited[v]) dfsCollect(adj, v, visited, comp);
        }
    }

    // ---- 无向图环检测 ----
    static void undirectedCycle(List<List<Integer>> adj) {
        int n = adj.size();
        boolean[] visited = new boolean[n];
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        int[] cycleEdge = {-1, -1};
        for (int i = 0; i < n && cycleEdge[0] == -1; i++) {
            if (!visited[i]) {
                if (undirectedCycleDFS(adj, i, -1, visited, parent, cycleEdge)) break;
            }
        }
        if (cycleEdge[0] != -1) {
            System.out.println("无向图含环: true (环边: " + cycleEdge[0] + " -- " + cycleEdge[1] + ")");
        } else {
            System.out.println("无向图含环: false");
        }
    }

    static boolean undirectedCycleDFS(List<List<Integer>> adj, int u, int p,
            boolean[] visited, int[] parent, int[] cycleEdge) {
        visited[u] = true;
        parent[u] = p;
        for (int v : adj.get(u)) {
            if (!visited[v]) {
                if (undirectedCycleDFS(adj, v, u, visited, parent, cycleEdge)) return true;
            } else if (v != p) {
                // 找到回边 -> 环
                cycleEdge[0] = u;
                cycleEdge[1] = v;
                return true;
            }
        }
        return false;
    }

    // ---- 有向图环检测（三色标记法）----
    // backEdge[0]=u(回边起点), backEdge[1]=v(回边终点，已在栈中)
    static void directedCycle(List<List<Integer>> adj) {
        int n = adj.size();
        int[] state = new int[n]; // 0=白, 1=灰(栈中), 2=黑(完成)
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        int[] backEdge = {-1, -1};
        for (int i = 0; i < n && backEdge[0] == -1; i++) {
            if (state[i] == 0) {
                directedCycleDFS(adj, i, state, parent, backEdge);
            }
        }
        if (backEdge[0] != -1) {
            // 回边: backEdge[0] -> backEdge[1]
            // 环路径: backEdge[1] -> ... -> backEdge[0] -> backEdge[1]
            // 从 backEdge[0] 沿 parent 回溯到 backEdge[1]
            int u = backEdge[0], v = backEdge[1];
            List<Integer> path = new ArrayList<>();
            int cur = u;
            while (cur != v) {
                path.add(cur);
                cur = parent[cur];
            }
            path.add(v);
            Collections.reverse(path);
            path.add(v); // 闭合环
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) sb.append(" -> ");
                sb.append(path.get(i));
            }
            System.out.println("有向图含环: true (环路径: " + sb + ")");
        } else {
            System.out.println("有向图含环: false");
        }
    }

    static void directedCycleDFS(List<List<Integer>> adj, int u,
            int[] state, int[] parent, int[] backEdge) {
        state[u] = 1; // 灰
        for (int v : adj.get(u)) {
            if (state[v] == 0) {
                parent[v] = u;
                directedCycleDFS(adj, v, state, parent, backEdge);
                if (backEdge[0] != -1) return;
            } else if (state[v] == 1) {
                // 回边到栈中节点 -> 环
                backEdge[0] = u;
                backEdge[1] = v;
                return;
            }
        }
        state[u] = 2; // 黑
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
        // 无向图: 0-1-2-4-3-5 连通, 6-7 连通, 且 1-2-4-3-1 构成环
        int n = 8;
        int[][] edges = {{0,1},{1,2},{2,4},{4,3},{3,5},{1,3},{6,7}};
        List<List<Integer>> adj = buildUndirected(n, edges);

        System.out.println("=== DFS 递归 (从顶点0开始) ===");
        dfsRec(adj, 0);

        System.out.println("=== DFS 迭代 (从顶点0开始) ===");
        dfsIter(adj, 0);

        System.out.println("=== 连通分量 ===");
        connectedComponents(adj);

        System.out.println("=== 无向图环检测 ===");
        undirectedCycle(adj);

        // 有向图: 0->1->2->3->1 含环
        System.out.println("=== 有向图环检测 ===");
        int nd = 5;
        int[][] dEdges = {{0,1},{1,2},{2,3},{3,1},{0,4}};
        List<List<Integer>> dadj = buildDirected(nd, dEdges);
        directedCycle(dadj);
    }
}
