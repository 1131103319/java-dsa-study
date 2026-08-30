# ch13 (13-graph-algorithms) 层2合并验证报告

## 验证范围

- 01-shortest-path (.md + .java)
- 02-mst-union-find (.md + .java)
- 03-scc-bipartite-matching (.md + .java)
- README.md

## 第一件：章内角色互验

### 01 最短路径: Dijkstra / Bellman-Ford / Floyd-Warshall

| 检查项 | 结果 |
|--------|------|
| 比喻（水蔓延/遍历道路/查路线表）与定义表一致 | PASS |
| 松弛操作伪代码与代码实现一致 | PASS |
| Dijkstra 伪代码与 dijkstra() 实现一致（PriorityQueue、过期条目跳过 `if d > dist[u] continue`） | PASS |
| Dijkstra 逐字拆解执行过程与代码实际输出一致（dist=[0,3,1,4,7]，路径 0→2→1→3→4） | PASS |
| Bellman-Ford 伪代码与 bellmanFord() 实现一致（V-1 轮、提前终止、第 V 轮检测负环） | PASS |
| Floyd-Warshall 伪代码与 floyd() 实现一致（k 循环最外层、next 数组路径还原） | PASS |
| 易错点 7 条均与代码行为吻合 | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

**修复 2 处（Bellman-Ford 逐字拆解 + Floyd-Warshall 逐字拆解）：**

1. **Bellman-Ford 执行过程**：原 .md 的逐字拆解描述与代码的顺序松弛行为不一致。
   - 原文称第 1 轮 `1→3(1): dist[3]=∞`、`2→3(5): dist[3]=min(∞,1+5=6)=6`、`3→4(3): dist[4]=∞`——实际代码顺序处理时 dist[1] 在本轮已更新为 4，所以 1→3 立刻得 dist[3]=5，2→3 不更新（6>5），3→4 得 dist[4]=8。
   - 原文称"第4轮: 无更新, 提前终止"——实际代码只运行 3 轮（第 3 轮无更新即 break，iterations=3）。
   - 已重写为与代码完全一致的逐边追踪。

2. **Floyd-Warshall 执行过程**：原 .md 的逐字拆解有 4 处中间值错误。
   - k=1 漏列 `dist[2][3]=3`（经 2→1→3 更新）。
   - k=2 称 `0→2→3: 1+5=6 > 5, 不更新`——实际 dist[2][3] 已在 k=1 更新为 3，所以 1+3=4 < 5，dist[0][3] 确实更新为 4。
   - k=3 称 `0→3→4: 5+3=8`——实际 dist[0][3] 已在 k=2 更新为 4，所以 4+3=7。
   - 原"但等等"段落将 dist[0][3]=4 归因于 k=3 的 0→1→3 路径——实际发生在 k=2 的 0→2→3 路径。该段落机制描述错误，已删除并替换为正确追踪。
   - 漏列 k=3 的 `dist[2][4]=6`，已补上。

### 02 MST(Prim/Kruskal)与并查集

| 检查项 | 结果 |
|--------|------|
| 比喻（滚雪球/挑便宜/连通判定器）与定义表一致 | PASS |
| 并查集伪代码（路径压缩+按秩合并）与 find()/union() 实现一致 | PASS |
| 并查集演示与 ufDemo() 输出一致（find(3)=0, find(4)=4 → 合并 → 均为 0 → 跳过） | PASS |
| Prim 伪代码与 prim() 实现一致（minEdge 线性扫描、parent 记录） | PASS |
| Prim 逐字拆解 5 步与代码输出一致（MST 边 0-1(1),1-2(2),1-3(2),3-4(4)，总权 9） | PASS |
| Kruskal 伪代码与 kruskal() 实现一致（排序+并查集+V-1 终止） | PASS |
| Kruskal 逐字拆解与代码输出一致（同一 MST，总权 9） | PASS |
| Cut 性质与 Cycle 性质表述正确 | PASS |
| 易错点 7 条均与代码行为吻合 | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

### 03 强连通分量与二分图匹配

| 检查项 | 结果 |
|--------|------|
| 比喻（互通区块/边走边标记/正反两遍扫/敌我染色/相亲调整）与定义表一致 | PASS |
| Tarjan 核心不变量（low[u]==idx[u] 时弹出）表述与 tarjanDFS() 实现一致 | PASS |
| Tarjan low 更新规则：树边用 low[v]、回边用 idx[v]——.md 易错点 #1 与代码两处 Math.min 调用一致 | PASS |
| Tarjan 逐字拆解与代码输出一致（SCC {2,1,0}, {3}, {5,4}） | PASS |
| Kosaraju 核心思想（原图后序→转置图逆后序）与 kosaraju() 实现一致 | PASS |
| Kosaraju 逐字拆解与代码输出一致（SCC {4,5}, {3}, {0,2,1}） | PASS |
| 二分图 BFS 染色伪代码与 bipartiteCheck() 一致 | PASS |
| 偶环/奇环判定结果与代码输出一致 | PASS |
| 匈牙利算法伪代码与 hungarianDFS() 一致（used 每轮重置、match[v] 语义） | PASS |
| 匈牙利逐字拆解与代码输出一致（最大匹配数 4） | PASS |
| 易错点 8 条均与代码行为吻合 | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

## 第二件：层2两视角答题

### 子主题 1：最短路径(Dijkstra/Bellman-Ford/Floyd)

**Q1: 三种算法的时间复杂度和适用场景？**
- 文档视角: Dijkstra O((V+E)logV) 非负权；Bellman-Ford O(VE) 可负权可检测负环；Floyd O(V³) 全源。✓
- 代码视角: dijkstra 用 PriorityQueue；bellmanFord 用 V-1 轮遍历所有边；floyd 三重循环 k-i-j。✓
- 判定: PASS

**Q2: Bellman-Ford 为何 V-1 轮？如何检测负环？**
- 文档视角(修复后): 最短路径最多 V-1 条边，每轮推进 1；第 V 轮仍能松弛则有负环。✓
- 代码视角: `for (i=0; i<n-1; i++)` 循环，之后额外遍历所有边检测 `dist[e[0]]+e[2] < dist[e[1]]`。✓
- 判定: PASS

**Q3: Floyd 中 k 循环为何在最外层？**
- 文档视角(修复后): k 代表"允许经过 0..k 中转"，是阶段变量必须最外层；每阶段更新影响后续阶段。✓
- 代码视角: `for (k) for (i) for (j)`，k 在最外层。✓
- 判定: PASS

### 子主题 2：MST(Prim/Kruskal)与并查集

**Q1: 路径压缩和按秩合并的作用？结合后复杂度？**
- 文档视角: 路径压缩使树扁平，按秩合并避免树变深，结合后均摊 O(α(V))≈O(1)。✓
- 代码视角: find() 递归时 parent[x]=find(parent[x])；union() 按 rank_ 比较，矮挂高。✓
- 判定: PASS

**Q2: Prim 和 Kruskal 适合什么图？正确性基础？**
- 文档视角: Prim 适合稠密图 O(V²)，基于 Cut 性质；Kruskal 适合稀疏图 O(E logE)，基于 Cycle 性质。✓
- 代码视角: prim() 用邻接矩阵 O(V²) 扫描；kruskal() 排序边+并查集。✓
- 判定: PASS

### 子主题 3：强连通分量与二分图匹配

**Q1: Tarjan 中 low[u] 更新规则？何时判定 SCC？**
- 文档视角: 树边 low[u]=min(low[u],low[v])，回边 low[u]=min(low[u],idx[v])；low[u]==idx[u] 时弹出。✓
- 代码视角: 未访问邻居用 tarjanLow[v] 更新，在栈邻居用 tarjanIdx[v] 更新；条件 tarjanLow[u]==tarjanIdx[u]。✓
- 判定: PASS

**Q2: Kosaraju 为何在转置图上按逆完成序 DFS？**
- 文档视角: SCC 间边构成 DAG，完成序保证拓扑靠后的先处理；转置后从某 SCC 出发只能到达同 SCC 内节点。✓
- 代码视角: kosaraju() 第一遍后序压栈，建 radj 转置图，按栈弹出顺序 DFS。✓
- 判定: PASS

**Q3: 匈牙利算法 used 为何每轮重置？增广路径本质？**
- 文档视角: used 标记"本轮已尝试"，防止死循环；增广路径是交替路径，翻转后匹配数+1。✓
- 代码视角: `used = new boolean[rightN]` 在每个 u 循环内重置；hungarianDFS 递归找替代。✓
- 判定: PASS

## 编译运行验证

全部 3 个 .java 文件在 Java 25 下编译通过，实际输出与代码注释中的预期输出逐行一致。修复后重新编译运行确认无变化。

## 总结

- 修复数: 2（Bellman-Ford 逐字拆解重写 + Floyd-Warshall 逐字拆解重写，均在 01-shortest-path.md）
- 一致性: 修复后全部 PASS
- 两视角答题: 全部 PASS
- 结论: PASS
