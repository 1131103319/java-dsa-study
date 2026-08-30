# 第 13 章: 图算法

本章覆盖最短路径(Dijkstra/Bellman-Ford/Floyd-Warshall)、最小生成树(Prim/Kruskal)与并查集、强连通分量(Tarjan/Kosaraju)与二分图判定/匹配。

## 知识点目录

| 序号 | 主题 | 代码文件 | 讲解文件 |
|------|------|---------|---------|
| 01 | 最短路径(Dijkstra/Bellman-Ford/Floyd) | `01-shortest-path.java` | `01-shortest-path.md` |
| 02 | 最小生成树(Prim/Kruskal)与并查集 | `02-mst-union-find.java` | `02-mst-union-find.md` |
| 03 | 强连通分量(Tarjan/Kosaraju)与二分图 | `03-scc-bipartite-matching.java` | `03-scc-bipartite-matching.md` |

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-shortest-path.java && java -cp /tmp/jchk ShortestPath
javac -d /tmp/jchk 02-mst-union-find.java && java -cp /tmp/jchk MstUnionFind
javac -d /tmp/jchk 03-scc-bipartite-matching.java && java -cp /tmp/jchk SccBipartiteMatching
```

## 学习路径

1. **最短路径** — 三种算法递进：Dijkstra(非负权, 优先队列) → Bellman-Ford(负权, V-1轮松弛) → Floyd-Warshall(全源, 三重循环)。掌握松弛操作这一核心原语。
2. **MST + 并查集** — 先学并查集(路径压缩+按秩合并)，再用它理解 Kruskal 的连通判定；Prim 从单点扩展，对比两者适用场景。
3. **SCC + 二分图** — Tarjan(单次DFS, index/low)与 Kosaraju(双次DFS, 转置图)对比；二分图BFS染色与匈牙利增广路径匹配。

## 核心概念速查

| 概念 | 要点 |
|------|------|
| Dijkstra | 非负权单源最短路径, O((V+E)logV), 过期条目跳过 |
| Bellman-Ford | 可含负权, O(VE), 第V轮检测负环 |
| Floyd-Warshall | 全源, O(V³), k循环在最外层, next数组记路径 |
| 并查集 | 路径压缩+按秩合并, 均摊O(α(V))≈O(1) |
| Prim | 从单点扩展, 每次选最小割边, 适合稠密图 |
| Kruskal | 全局排序边, 并查集判环, 适合稀疏图 |
| Cut性质 | 跨割最小边必在某棵MST中 (Prim正确性) |
| Tarjan SCC | low[u]==idx[u]时弹出, 回边用idx[v]不是low[v] |
| Kosaraju SCC | 原图后序→转置图逆后序DFS |
| 二分图判定 | BFS交替染色, 冲突则非二分图, ⟺无奇环 |
| 匈牙利匹配 | 增广路径, used每轮重置, O(VE) |
