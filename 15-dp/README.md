# 第 15 章: 动态规划 (DP)

本章覆盖 DP 基础（一维/二维/状态转移设计）、经典 DP（背包/最长子序列/编辑距离/路径）、DP 优化与高级变体（滚动数组/状态压缩/区间DP/树形DP/数位DP/博弈DP）。

## 知识点目录

| 序号 | 主题 | 代码文件 | 讲解文件 |
|------|------|---------|---------|
| 01 | DP 基础(一维/二维/状态转移方程设计) | `01-dp-basics.java` | `01-dp-basics.md` |
| 02 | 经典 DP(背包/最长子序列/编辑距离/路径) | `02-classic-dp.java` | `02-classic-dp.md` |
| 03 | DP 优化与高级变体(滚动数组/状态压缩/区间DP/树形DP/数位/博弈DP) | `03-dp-optimization.java` | `03-dp-optimization.md` |

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-dp-basics.java && java -cp /tmp/jchk DpBasics
javac -d /tmp/jchk 02-classic-dp.java && java -cp /tmp/jchk ClassicDp
javac -d /tmp/jchk 03-dp-optimization.java && java -cp /tmp/jchk DpOptimization
```

## 学习路径

1. **DP 基础** — 掌握三要素（状态/转移/边界）与四步设计法。用爬楼梯、打家劫舍练一维滚动，用网格路径练二维填表与路径回溯。
2. **经典 DP** — 四大母题：0/1 背包（选/不选）、LIS（单序列）、LCS（双序列）、编辑距离（三操作）。重点练 dp 表含义与回溯还原方案。
3. **优化与高级变体** — 空间优化（滚动数组倒序）、状态压缩（bitmask TSP）、区间 DP（按长度递增）、树形 DP（后序 DFS）、数位 DP（按位统计）、博弈 DP（必胜态/Nim XOR）。

## 核心概念速查

| 概念 | 要点 |
|------|------|
| 状态转移方程 | dp[i] 由哪些更小状态推出，DP 的灵魂 |
| 最优子结构 | 最优解含子问题最优解（DP 前提） |
| 重叠子问题 | DP 用表缓存避免重复计算 |
| 0/1 背包 | `dp[i][j]=max(不选, 选)`，O(nW)，答案 dp[n][W] |
| LIS | `dp[i]`="以 i 结尾"长度，答案取 max over i |
| LCS | 相等走对角+1，不等取左/上较大；回溯反转 |
| 编辑距离 | 相等免费，不等 1+min(替/删/插) |
| 滚动数组 | 0/1 背包 j 倒序；正序=完全背包 |
| 状态压缩 | bitmask 编码子集，n≤20，TSP=dp[mask][i] |
| 区间 DP | 按长度递增，dp[i][j]=min over k + cost(i,j) |
| 树形 DP | dp[u][0/1]，后序 DFS，子节点汇报 |
| 数位 DP | 按位统计，cur 分 0/1/>1 三分支 |
| Bash 博弈 | 取1..m，N%(m+1)==0 先手必败 |
| Nim 博弈 | XOR==0 后手胜，!=0 先手胜 |

## 易错速查

- 0/1 背包滚动数组必须 **j 倒序**（正序变完全背包）。
- LIS 答案是 `max over all dp[i]`，不是 `dp[n-1]`。
- LCS/编辑距离回溯取字符后需**反转**。
- 区间 DP 必须按**区间长度**递增填表。
- 状态压缩位判断写 `(mask & (1<<i)) == 0`，注意括号。
- Nim XOR==0 是**后手**胜，别记反。
