# ch11 查找与字符串匹配 — 层2合并验证评估报告

> 验证 agent: Java 层2合并验证 (隔离)
> 验证日期: 2026-08-29
> 负责章: ch11 (11-searching-string), 10 个知识点文件
> 工具链: Java 25, javac + java

## 一、编译与运行验证

| # | 文件 | 编译 | 运行 | 预期输出一致性 |
|---|------|------|------|---------------|
| 01 | 01-binary-search-standard.java | PASS | PASS | 完全一致 |
| 02 | 02-binary-search-left-right-bound.java | PASS | PASS | 完全一致 |
| 03 | 03-binary-search-rotated.java | PASS | PASS | 完全一致 |
| 04 | 04-interpolation-search.java | PASS | PASS | 完全一致 |
| 05 | 05-fibonacci-search.java | PASS | PASS | 完全一致 |
| 06 | 06-bst-search.java | PASS | PASS | 完全一致 |
| 07 | 07-hash-search.java | PASS | PASS | 完全一致 |
| 08 | 08-naive-string-match.java | PASS | PASS | 完全一致 |
| 09 | 09-kmp-search.java | PASS | PASS | 完全一致 |
| 10 | 10-rabin-karp-search.java | PASS | PASS | 完全一致 |

10/10 编译通过, 10/10 运行通过, 10/10 预期输出注释与实际输出完全一致。

## 二、章内角色互验

### 2.1 比喻与定义一致性

- **01 标准二分**: 比喻"猜价格每次折半"与定义"取中点比较，缩半区间"一致 ✓
- **02 左右边界**: 比喻"字典找第一个/最后一个张姓"与定义"左边界找第一个≥key，右边界找最后一个≤key"一致 ✓
- **03 旋转数组**: 比喻"字典撕开贴前面，至少一半有序"与定义"判断哪半有序再决定方向"一致 ✓
- **04 插值查找**: 比喻"字典按估算位置翻"与定义"按 key 在值域比例估算 pos"一致 ✓
- **05 斐波那契**: 比喻"黄金比切蛋糕只用加减法"与定义"用斐波那契数列分割区间"一致 ✓
- **06 BST**: 比喻"决策树小走左大走右"与定义"左子树<根<右子树"一致 ✓
- **07 哈希**: 比喻"按首字母分书架"与定义"hash(key)映射到桶，链地址法处理冲突"一致 ✓
- **08 朴素匹配**: 比喻"逐字对比失败从头来"与定义"每个起始位置逐字符比较"一致 ✓
- **09 KMP**: 比喻"死胡同看地图找分叉口"与定义"LPS数组跳过不可能位置"一致 ✓
- **10 Rabin-Karp**: 比喻"算指纹滚动更新"与定义"滚动哈希比较，匹配时验证"一致 ✓

### 2.2 代码演示与定义/拆解对得上

重点抽样验证:

- **二分查找 (01)**: md 拆解的 `lo + (hi - lo) / 2` 防溢出与 java 一致。查找 7 的 4 步追踪 (mid=4→1→2→3) 与运行输出完全吻合 ✓
- **左右边界 (02)**: md 追踪左边界 (返回 1) 和右边界 (返回 3) 与运行输出 `左边界: 1` / `右边界: 3` 一致 ✓
- **旋转数组 (03)**: md 追踪查找 0 的路径 (mid=3→5→4) 与运行输出一致。a[lo]<=a[mid] 判断左半有序的逻辑与代码一致 ✓
- **KMP (09)**: md 构建 LPS=[0,0,1,2,0] 与运行输出 `LPS数组: [0, 0, 1, 2, 0]` 一致。手动验证: pattern "ABABC" 的 LPS 正确 ✓
- **Rabin-Karp (10)**: md 说 pattern 哈希=62，运行输出 `pattern哈希: 62` 一致。手动验证: ABABC 的 BASE=256 MOD=101 哈希确实为 62 ✓

### 2.3 易错点与代码行为吻合

- **二分易错点 #1** "mid 溢出": 代码用 `lo + (hi - lo) / 2` 而非 `(lo + hi) / 2` ✓
- **左右边界易错点 #3** "lo 可能等于 a.length, hi 可能等于 -1": 代码 `if (lo < a.length && a[lo] == key)` 和 `if (hi >= 0 && a[hi] == key)` 有越界检查 ✓
- **旋转数组易错点 #1** "a[lo]<=a[mid] 用 <=": 代码 `if (a[lo] <= a[mid])` 含等号 ✓
- **插值查找易错点 #1** "除零 a[hi]==a[lo]": 代码有 `if (lo == hi)` 特殊处理 ✓
- **哈希查找易错点 #1** "负数取模": 代码 `Math.abs(key % size)` ✓
- **KMP 易错点 #3** "j=lps[j-1] 不是 lps[j]": 代码 `j = lps[j - 1]` ✓
- **Rabin-Karp 易错点 #1** "负数取模": 代码 `if (txtHash < 0) txtHash += MOD` ✓

### 2.4 发现的冲突与修复

**修复 1: 05-fibonacci-search.md 区间分割图示不一致**

- 位置: `05-fibonacci-search.md` 第 48-51 行的图示
- 问题: 顶部分割条写 `├─ F(k-1) ─┤── F(k-2) ──┤`（左 F(k-1) 右 F(k-2)），但底部分割条写 `|-- 左半 F(k-2) --|-- 右半 F(k-1) --|`（左 F(k-2) 右 F(k-1)），两者矛盾。探测位置 i = offset + fib2 = offset + F(k-2)，说明左半为 F(k-2)，底部正确，顶部错误
- 修复: 顶部改为 `├── F(k-2) ──┤─── F(k-1) ───┤`，与底部一致
- 影响: 仅文档图示错误，java 代码逻辑正确，不影响运行结果

## 三、层2两视角答题

### 子主题一: 二分查找 (标准/边界/旋转) 与插值/斐波那契

**Q1: 二分查找左右边界分别用什么比较符号? 循环结束后 lo 和 hi 指向什么?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | 左边界用 `a[mid] >= key` 向左收缩，右边界用 `a[mid] <= key` 向右收缩。结束后 lo 指向第一个≥key，hi 指向最后一个≤key，需验证是否等于 key | ✓ 正确 |
| 代码视角 | leftBound: `if (a[mid] >= key) hi = mid-1`，返回 `a[lo]==key ? lo : -1`；rightBound: `if (a[mid] <= key) lo = mid+1`，返回 `a[hi]==key ? hi : -1` | ✓ 正确 |

**Q2: 旋转数组二分查找如何判断哪半有序? key 在有序半的条件是什么?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | `a[lo] <= a[mid]` 判断左半有序（含等号处理 lo==mid）。左半有序时检查 `a[lo] <= key && key < a[mid]`，右半有序时检查 `a[mid] < key && key <= a[hi]` | ✓ 正确 |
| 代码视角 | `if (a[lo] <= a[mid]) { if (a[lo] <= key && key < a[mid]) hi = mid-1; else lo = mid+1; } else { if (a[mid] < key && key <= a[hi]) lo = mid+1; else hi = mid-1; }` | ✓ 正确 |

**Q3: 斐波那契查找中 offset 初始值为什么是 -1? 向右和向左移动时 fib 如何更新?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | offset=-1 表示"已排除的元素数"，初始未排除任何元素。向右: fib=fib1, fib1=fib2, fib2=fib-fib1, offset=i。向左: fib=fib2, fib1=fib1-fib2, fib2=fib-fib1 | ✓ 正确 |
| 代码视角 | `int offset = -1`。向右: `fib=fib1; fib1=fib2; fib2=fib-fib1; offset=i`。向左: `fib=fib2; fib1=fib1-fib2; fib2=fib-fib1` | ✓ 正确 |

### 子主题二: BST 查找与哈希查找对比

**Q1: BST 和哈希查找各自的时间复杂度? 什么场景选 BST?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | BST 平均 O(log n) 最坏 O(n)；哈希平均 O(1) 最坏 O(n)。需要有序遍历/范围查询/前驱后继时选 BST (TreeMap) | ✓ 正确 |
| 代码视角 | BstSearch `while(cur!=null)` 沿树走；HashSearch `hash(key)` 定位桶 O(1)。BST 中序遍历输出有序序列；哈希表无序 | ✓ 正确 |

### 子主题三: 字符串匹配 (朴素/KMP/Rabin-Karp)

**Q1: KMP 的 LPS 数组含义? 匹配失败时 i 和 j 如何变化?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | LPS[i] = pattern[0..i] 最长公共前后缀长度。失败时 j=lps[j-1]（回退），i 不动（核心: i 永不回退） | ✓ 正确 |
| 代码视角 | buildLPS 构建 lps 数组。失败时 `if (j != 0) j = lps[j-1]`，i 不变；j==0 时 i++ | ✓ 正确 |

**Q2: Rabin-Karp 滚动哈希公式? 为什么哈希匹配后还需逐字符验证?**

| 视角 | 回答 | 判定 |
|------|------|------|
| 文档视角 | `hash = (base*(hash - text[i]*base^(m-1)) + text[i+m]) % mod`。哈希冲突: 不同串可能同哈希，必须验证防误匹配 | ✓ 正确 |
| 代码视角 | `txtHash = (BASE*(txtHash - text.charAt(i)*h) + text.charAt(i+m)) % MOD`。匹配后 `while(j<m && text.charAt(i+j)==pattern.charAt(j))` 逐字符验证 | ✓ 正确 |

## 四、总结

- **编译运行**: 10/10 全部通过，所有预期输出注释与实际输出一致
- **角色互验**: 比喻/定义/拆解/易错点/代码行为之间无矛盾
- **修复**: 1 处 (fibonacci-search.md 区间分割图示上下矛盾，仅文档)
- **两视角答题**: 7 题全部双视角通过，无返工
- **结论: PASS**
