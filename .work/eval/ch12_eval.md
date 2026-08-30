# ch12 (12-graph-basics) 层2合并验证报告

## 验证范围

- 01-graph-representation-bfs (.md + .java)
- 02-dfs-connected-components-cycle (.md + .java)
- 03-topological-sort-dag (.md + .java)
- README.md

## 第一件：章内角色互验

### 01 图表示与 BFS

| 检查项 | 结果 |
|--------|------|
| 比喻（地铁网络/表格/清单/波纹）与定义表一致 | PASS |
| BFS 伪代码与 java bfs() 实现一致（dist=-1 初始化、入队时标记、FIFO 队列） | PASS |
| 逐字拆解的 BFS 6 轮执行过程与代码实际输出一致（dist=[0,1,1,2,2,3]，访问顺序 0 1 2 3 4 5） | PASS |
| 易错点 6 条均与代码行为吻合（入队标记、无向双向、sort 确定性、-1 初始化等） | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

### 02 DFS 与连通分量/环检测

| 检查项 | 结果 |
|--------|------|
| 比喻（走迷宫/朋友圈/绕圈路）与定义表一致 | PASS |
| DFS 递归伪代码与 dfsRecHelper() 一致 | PASS |
| DFS 迭代逆序压栈说明与 dfsIter() 实现（`for i = size-1; i >= 0; i--`）一致 | PASS |
| 连通分量伪代码与 connectedComponents() 一致 | PASS |
| 无向图环检测（v != parent）与 undirectedCycleDFS() 一致 | PASS |
| 有向图三色标记与 directedCycleDFS() 一致；环路径重建逻辑（backEdge 回溯 + reverse + 闭合）与输出 "1 -> 2 -> 3 -> 1" 一致 | PASS |
| 易错点 6 条均与代码行为吻合 | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

**修复 1 处：** 代码注释 `// 且 1-2 构成环` 表述不准确，实际环为 1→2→4→3→1（由边 1-2, 2-4, 4-3, 3-1 构成）。已修正为 `// 且 1-2-4-3-1 构成环`。

### 03 拓扑排序与 DAG

| 检查项 | 结果 |
|--------|------|
| 比喻（选课/剥洋葱/后序翻转）与定义表一致 | PASS |
| Kahn 伪代码与 kahn() 实现一致（入度计算、队列、删边减入度） | PASS |
| Kahn 逐字拆解 6 轮与代码输出一致（入度 [0,1,1,2,1,2]，拓扑序 0 1 2 3 4 5） | PASS |
| DFS 拓扑排序伪代码与 dfsTopoHelper() 一致（后序压栈） | PASS |
| DFS 逐字拆解栈过程与代码输出一致（拓扑序 [0,1,3,4,2,5]） | PASS |
| 逆后序=拓扑序的证明（边 u→v 先完成 v）表述正确 | PASS |
| DAG 判定用三色标记，isDAG() 实现 correct | PASS |
| 易错点 6 条均与代码行为吻合 | PASS |
| 预期输出注释与实际编译运行输出完全一致 | PASS |

## 第二件：层2两视角答题

### 子主题 1：图表示与 BFS

**Q1: 邻接矩阵和邻接表各自的空间复杂度？分别适合什么图？**
- 文档视角: 矩阵 O(V²) 查边 O(1) 适合稠密图；邻接表 O(V+E) 适合稀疏图。✓
- 代码视角: buildMatrix 创建 int[n][n]，buildAdjList 创建 List 嵌套，空间复杂度对应。✓
- 判定: PASS

**Q2: BFS 如何求无权图最短路径？关键不变量是什么？**
- 文档视角: dist[v] 记录最少边数，入队时标记；出队时 dist[u] 是最终值（队列单调非递减）。✓
- 代码视角: bfs() 用 dist 数组初始化 -1，入队时 dist[v]=dist[u]+1，返回 dist。✓
- 判定: PASS

### 子主题 2：DFS 与连通分量/环检测

**Q1: 无向图和有向图环检测方法有何区别？**
- 文档视角: 无向图用 visited+parent（v!=parent 排除来路）；有向图用三色标记（灰→灰=回边=环）。✓
- 代码视角: undirectedCycleDFS 检查 v!=p；directedCycleDFS 用 state 数组检查 state[v]==1。✓
- 判定: PASS

**Q2: DFS 迭代版为何逆序压栈？**
- 文档视角: 栈 LIFO，逆序压入使最小邻居先弹出，与递归行为一致。✓
- 代码视角: dfsIter() 中 `for (i = nbrs.size()-1; i >= 0; i--)` 逆序压栈。✓
- 判定: PASS

### 子主题 3：拓扑排序(Kahn/DFS)

**Q1: Kahn 和 DFS 拓扑排序的核心思想？如何检测环？**
- 文档视角: Kahn 反复删除入度 0 顶点，order.size()<V 则有环；DFS 用逆后序。✓
- 代码视角: kahn() 入度队列法；dfsTopo() 后序压栈弹出；isDAG() 三色标记。✓
- 判定: PASS

**Q2: 为什么 DFS 逆后序就是拓扑序？**
- 文档视角: 边 u→v，DFS 先完成 v 再完成 u，v 先压栈 u 后压栈，弹出时 u 在 v 前。✓
- 代码视角: dfsTopoHelper() 递归返回后 push(u)，dfsTopo() 从栈顶弹出。✓
- 判定: PASS

## 编译运行验证

全部 3 个 .java 文件在 Java 25 下编译通过，实际输出与代码注释中的预期输出逐行一致。

## 总结

- 修复数: 1（代码注释措辞修正）
- 一致性: 全部 PASS
- 两视角答题: 全部 PASS
- 结论: PASS
