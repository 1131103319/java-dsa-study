# 第 12 章: 图的基础

本章覆盖图的两种基本表示方式、BFS/DFS 遍历、连通分量与环检测、以及拓扑排序与 DAG。

## 知识点目录

| 序号 | 主题 | 代码文件 | 讲解文件 |
|------|------|---------|---------|
| 01 | 图表示(邻接矩阵/邻接表)与 BFS | `01-graph-representation-bfs.java` | `01-graph-representation-bfs.md` |
| 02 | DFS 与连通分量/环检测 | `02-dfs-connected-components-cycle.java` | `02-dfs-connected-components-cycle.md` |
| 03 | 拓扑排序(Kahn/DFS)与 DAG | `03-topological-sort-dag.java` | `03-topological-sort-dag.md` |

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-graph-representation-bfs.java && java -cp /tmp/jchk GraphRepresentationBFS
javac -d /tmp/jchk 02-dfs-connected-components-cycle.java && java -cp /tmp/jchk DfsConnectedComponentsCycle
javac -d /tmp/jchk 03-topological-sort-dag.java && java -cp /tmp/jchk TopologicalSortDag
```

## 学习路径

1. **图表示 + BFS** — 理解邻接矩阵/邻接表的空间权衡，掌握 BFS 的队列层序模型和距离计算。
2. **DFS + 连通分量 + 环检测** — 对比递归/迭代 DFS，掌握无向图(parent 判环)和有向图(三色标记)的环检测差异。
3. **拓扑排序 + DAG** — Kahn(入度剥离)和 DFS(逆后序)两种方法，理解拓扑序不唯一但都合法。

## 核心概念速查

| 概念 | 要点 |
|------|------|
| 邻接矩阵 | O(V²) 空间, O(1) 查边, 适合稠密图 |
| 邻接表 | O(V+E) 空间, O(deg) 遍历, 适合稀疏图 |
| BFS | 队列 FIFO, 无权图最短路径, 入队时标记 visited |
| DFS | 栈/递归 LIFO, 连通性/环/拓扑, 迭代需逆序压栈 |
| 连通分量 | 每个未访问顶点启动一次 DFS, O(V+E) |
| 无向图环检测 | `v != parent` 排除来路 |
| 有向图环检测 | 三色标记: 灰→灰 = 回边 = 环 |
| 拓扑排序 | Kahn: 入度为0入队; DFS: 后序压栈弹出 |
| DAG | 有向无环图 ⟺ 存在拓扑排序 |
