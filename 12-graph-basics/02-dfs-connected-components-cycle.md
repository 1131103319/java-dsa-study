# DFS 与连通分量 / 环检测

> 配对代码: `02-dfs-connected-components-cycle.java`

## 比喻

- **DFS（深度优先搜索）**像走迷宫时"一条路走到黑，走不通就退回来"：沿着一个方向尽可能深入，遇到死路就回溯到上一个岔口换路。
- **连通分量**好比社交网络里的"朋友圈"：如果 A 能通过好友链找到 B，他们就在同一个朋友圈（分量）；如果找不到，就是两个独立的圈子。
- **环检测**像找"绕圈路"：无向图里，如果走到一个已经到过的路口（而且不是你来的方向），说明有环；有向图里更微妙——要区分"正在走这条路"（灰）和"已经探完这条路"（黑）。

## 定义

| 概念 | 定义 |
|------|------|
| **DFS** | 沿一条路径深入到底再回溯；递归天然用调用栈，迭代用显式栈 |
| **连通分量(无向图)** | 极大连通子图：分量内任意两点可达，分量间不可达 |
| **环(无向图)** | 存在一条路径从顶点出发能回到自身，且边不重复 |
| **环(有向图)** | 存在有向回路 v₁→v₂→…→v₁ |
| **三色标记法** | 白(未访问) → 灰(在递归栈中) → 黑(已完成)；灰→灰的边即回边 |

**DFS 递归伪代码:**
```
dfs(u):
    visited[u] = true
    for v in adj[u]:
        if not visited[v]: dfs(v)
```

**有向图三色环检测:**
```
dfs(u):
    state[u] = GRAY            // 进入
    for v in adj[u]:
        if state[v] == GRAY: return true   // 回边 → 环
        if state[v] == WHITE && dfs(v): return true
    state[u] = BLACK           // 完成
    return false
```

## 为什么需要

- **DFS 的核心价值:** 相比 BFS 的"层层扩散"，DFS 更适合需要"走到底再回头"的场景：连通性、拓扑排序、路径搜索、Tarjan SCC 等。
- **连通分量:** 判断网络连通性——地图上哪些岛屿互不相连？社交网络有多少独立社区？
- **环检测:** 编译器做依赖分析时检测循环依赖（死锁）；课程先修关系是否存在矛盾（A 依赖 B，B 依赖 A）。
- **三色标记 vs 双状态:** 无向图只需 visited + parent（区分"来路"）；有向图需要三色——因为"已访问"分两种：还在栈中（灰，回边=环）和已探完（黑，不是环）。

## 逐字拆解

### DFS 递归 vs 迭代

**递归版**直接用调用栈；**迭代版**用显式 `Deque`，逆序压栈保证最小邻居先弹出：
```
stack.push(start)
while stack 非空:
    u = stack.pop()
    if visited[u]: continue       // 可能多次入栈，跳过已访问
    visited[u] = true
    for v in reversed(adj[u]):    // 逆序压入 → 升序弹出
        if not visited[v]: stack.push(v)
```

为什么迭代版要"逆序压栈"？因为栈是 LIFO：先压 2 再压 1，弹出时 1 先出，与递归（先访问 1）行为一致。

### 连通分量
```
count = 0
for i in 0..n-1:
    if not visited[i]:
        comp = []
        dfsCollect(i, comp)       // 从 i 出发收集整个分量
        count++
```
每个分量只需一次 DFS 调用，总复杂度 O(V+E)。

### 无向图环检测
```
dfs(u, parent):
    visited[u] = true
    for v in adj[u]:
        if not visited[v]:
            if dfs(v, u): return true
        else if v != parent:      // v 已访问且不是父节点 → 回边 → 环
            return true
    return false
```
**关键:** `v != parent` 排除了"原路返回"——无向图中每条边会被两个方向各看到一次。

### 有向图环检测（三色标记）
- **WHITE(0):** 未访问
- **GRAY(1):** 在当前 DFS 路径上（递归栈中）
- **BLACK(2):** 子树已全部探完

当从 GRAY 节点 u 发现邻居 v 也是 GRAY → v 是 u 的祖先 → 存在环。
当 u 发现 v 是 BLACK → v 已探完，不是环，跳过。

**环路径重建:** 回边 `backEdge[0] → backEdge[1]`，从 `backEdge[0]` 沿 parent 数组回溯到 `backEdge[1]`，即为环上节点。

## 易错点

1. **无向图环检测忘记排除 parent** — 不加 `v != parent`，每条无向边都会被误报为环。
2. **有向图用 visited 布尔数组检测环** — 布尔只能区分"访问过/没访问"，无法区分"在栈中"和"已完成"。已完成的节点被再次到达不是环，但布尔数组会误报。
3. **DFS 迭代版不检查 visited 就处理** — 同一顶点可能多次入栈（被多个邻居压入），必须在 pop 时检查 `if visited[u]: continue`。
4. **环路径重建方向搞反** — parent 数组是从子指向父，回溯时收集的是逆序，需要 reverse 才得到正向路径。
5. **自环（self-loop）的处理** — 顶点有边指向自己。无向图中 `v == parent` 不会排除自环（因为 parent 是上一个节点，不是自己），需要额外判断 `v == u`；有向图中 GRAY→GRAY 会正确捕获。
6. **多重边（平行边）** — 两条相同的无向边构成环，但 `v != parent` 不会检测到。如果题目需要检测平行边，需额外处理。
