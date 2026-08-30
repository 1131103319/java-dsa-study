# ch06 (06-recursion-divideconquer) 层2合并验证评估报告

验证人：Java 层2合并验证 agent（隔离）
日期：2026-08-29
负责章：ch06 递归与分治

## 一、章内角色互验结论

### 01-recursion-thinking（递归思维与递归树）
- 比喻（俄罗斯套娃）与定义（base case / recursive case、三要素）一致；阶乘、fib 朴素/记忆化/迭代、汉诺塔、递归树——.md 拆解与代码吻合。
- fib(10) 朴素177次/记忆化19次、fib(5) 递归树15节点、汉诺塔 n=3 共7步、factorial(5)=120 深度5——预期注释与实际运行**完全一致**。
- **发现冲突1（已修复）**：.md Master 定理表第3行（Case 3, c > log_b(a)）的示例写成"T(n)=4T(n/2)+O(n²) → O(n² log n)"，但该例 a=4,b=2 ⇒ log_b(a)=2 = c，属 Case 2（相等），且结果 O(n²log n) 与本行结论 Θ(f(n))（无 log）自相矛盾。已改为真正的 Case 3 示例"T(n)=2T(n/2)+O(n²) → O(n²)"（a=2,b=2,log_b(a)=1 < c=2）。与 .md 口诀"取大的、相等才乘 log"及结论列一致。
- **发现冲突2（已修复）**：.java masterTheorem 的 Case 3 分支（logBA < fExp）返回"O(n^fExp log n)"，但 Master 定理 Case 3 结论应为 Θ(f(n))=O(n^fExp)（无 log）。原5个测试用例均未触发该分支，故预期输出恰好全对、bug 隐匿。已将返回值改为"O(n^fExp)"，并新增案例6 T(n)=2T(n/2)+O(n²) 验证 Case 3 输出"O(n^2)"。重编译重运行确认输出与更新后预期注释逐行一致。
- 编译运行：通过，输出与预期注释逐行匹配。

### 02-divide-conquer（归并/快排/最近点对）
- 比喻（分卷子排序/折纸找最近点对）与定义（分治三步曲）一致。
- 归并 merge 用 `<=` 保稳定性（与易错点#2 一致）；快排 partition 选 arr[lo] 做 pivot、swap 回正确位（与易错点#4 一致）；最近点对 base case ≤3 暴力、strip 按 y 排序、内层 y 差 < d（与易错点#5/#6 一致）。
- 归并排序分/合过程、快排分区过程、最近点对 (2,3)-(3,4) 距离1.4142——预期注释与实际运行**完全一致**。
- .md mid 溢出写法 `lo+(hi-lo)/2` 与代码一致。
- 编译运行：通过，输出与预期注释逐行匹配。**无冲突。**

### 03-backtracking-branchbound（回溯/分支限界）
- 比喻（走迷宫退回/带预算剪枝）与定义（决策树 DFS+剪枝 / 分支限界 bound 剪枝）一致。
- 全排列 swap 法（做-递归-撤销 swap 回）、子集 add/remove（每节点记录子集+new ArrayList 拷贝）、N皇后 isValid 对角线 |cols[r]-col|==|r-row|、0/1背包 upperBound 贪心拆分上界——.md 拆解与代码一致。
- 全排列6个+调用16次、子集8个、N=4 皇后2解且尝试60/成功16/剪枝44、背包最优220选[1,2]——预期注释与实际运行**完全一致**。
- 易错点（忘记撤销/全排列重复元素/子集忘拷贝/对角线判断/上界须≥最优）均与代码行为吻合。
- 编译运行：通过，输出与预期注释逐行匹配。**无冲突。**

### ch06 修复数：2

## 二、层2两视角答题验证

| 子主题 | 问题 | 文档视角(.md) | 代码视角(.java) | 判定 |
|--------|------|--------------|----------------|------|
| ①递归思维与递归树 | fib(5) 递归深度 vs 调用次数？区别？ | 深度=树高=栈空间5；次数=节点总数15 | fibTreeViz(5) nodeCount=15; factorial maxDepth=5 | PASS |
| ①递归思维与递归树 | 朴素fib(10) vs 记忆化调用次数？ | 朴素177 / 记忆化19 | naiveCalls=177 / memoCalls=19 | PASS |
| ②分治(归并/快排/最近点对) | 归并 merge 为何用 <= 不用 <？ | 相等左半先放，保稳定性 | merge: if(left[i]<=right[j]) | PASS |
| ②分治(归并/快排/最近点对) | 快排最坏情况与复杂度？ | 已排序+选首元素 pivot，O(n²) | partition: pivot=arr[lo]; 输出标注最坏 O(n²) | PASS |
| ③回溯/分支限界 | N皇后对角线冲突如何判？ | |r1-r2|==|c1-c2| | isValid: abs(cols[r]-col)==abs(r-row) | PASS |
| ③回溯/分支限界 | 0/1背包上界如何算？为何须≥最优？ | 当前价值+剩余容量按单位价值贪心拆分；上界<最优会误剪 | upperBound 贪心+拆分; if(bound<=bestValue) return | PASS |

所有子主题两视角均能答出且与 required_facts 一致。**无返工。**

## 三、总判

- verdict: **PASS**
- fixes: 2（.md Master 定理 Case 3 示例错用 Case 2 例子；.java masterTheorem Case 3 分支多乘 log n 的隐匿 bug + 新增 Case 3 测试用例）
- 编译硬验证：3/3 文件通过，输出全部匹配预期注释（ch06-01 含新增案例6）。
- notes: ch06 关键冲突在 Master 定理 Case 3——文档示例与代码实现各自出错且互相掩盖（测试未覆盖 Case 3 致代码 bug 隐匿）。已双向修复并补测试覆盖，文档口诀/结论/代码/输出现已完全一致。
