# ch02 (02-array-bit) 层2合并验证报告

## 验证范围

| 子文件 | 类型 | required_facts |
|--------|------|----------------|
| 01-dynamic-array.md / .java | 文档+代码 | ① 动态数组手写(扩容) |
| 02-two-pointers-sliding-window.md / .java | 文档+代码 | ② 双指针/滑动窗口 |
| 03-bit-tricks.md / .java | 文档+代码 | ③ 位运算技巧 |

## 第一件·章内角色互验

### 编译运行结果（Java 25）

| 文件 | 编译 | 实际输出 vs 预期输出 |
|------|------|----------------------|
| 01-dynamic-array.java | OK | 全部一致 |
| 02-two-pointers-sliding-window.java | OK | 修复后一致（见修复清单） |
| 03-bit-tricks.java | OK | 全部一致 |

### 一致性校验

**01-dynamic-array**
- 比喻(能伸缩的停车场)与定义(连续内存/满则翻倍搬移)一致。
- ensureCap 倍增 `while(newCap<minCap) newCap*=2` 与 .md 逐字拆解一致。
- 初始 cap=4，add 5 个触发 4→8 扩容，实际输出 cap=8，与 .java 注释「第5个触发扩容 4→8」一致。
- 中间插入从后往前搬 `for(i=size;i>idx;i--)`，删除从前往后搬 `for(i=idx;i<size-1;i++)`，与 .md 易错点完全吻合。
- 复杂度表 get/set O(1)、add 尾部均摊 O(1)、add/remove 中间 O(n)、indexOf O(n) 均与代码行为一致。
- 无冲突。

**02-two-pointers-sliding-window**  ⚠ 发现冲突已修复
- 比喻(走廊两头走/快慢跑/火车车窗)与定义(对撞/快慢/滑动窗口)一致。
- **冲突**: .java 预期输出注释写 `// twoSumSorted: [1, 2]`，但实际输出为 `twoSumSorted: [0, 1]`。
  - 验算: sorted={1,2,3,4,6}, target=3。1+2=3，1 在 index 0、2 在 index 1 → 返回 [0,1]。实际输出正确，注释错误。
  - 已修复: 注释改为 `// twoSumSorted: [0, 1]`，重编译重运行确认一致。
- removeDupInPlace 返回 5（{1,1,2,3,3,3,4,5} 去重后 5 个唯一值），与 .md「slow+1=新长度」一致。
- maxSubarraySum k=3 数组{1,3,5,7,6,2}，窗口最大 [5,7,6]=18，实际输出 18，与 .java 注释演算一致。
- minWindowLen target=12 数组{1,2,3,4,5}，{3,4,5}=12 长度 3，实际输出 3，与注释一致。
- longestNoRepeat("abcabcbb")=3，实际输出 3，一致。
- 易错点「对撞前提有序」「快慢去重先 slow++再赋值」「可变窗口用 while 不是 if」均与代码行为吻合。
- 修复后无冲突。

**03-bit-tricks**
- 比喻(找不同/一排开关)与定义(异或性质/掩码)一致。
- xorFindSingle({1,2,3,2,1,4,3})=4，验算 (1^1)^(2^2)^(3^3)^4=4，实际输出 4，一致。
- countBits(13=1101)=3，Brian Kernighan 算法 n&=(n-1) 三次清零，实际输出 3，一致。
- isPow2(16)=true, isPow2(18)=false，n&(n-1)==0 判断，一致。
- 位操作四件套: toggleBit(10,3)=2(1010^1000=0010)、setBit(10,0)=11、clearBit(10,1)=8、getBit(10,3)=1，全部与 .md 拆解和实际输出吻合。
- reverseBits8(1)=128(00000001→10000000)，一致。
- bitState set 0,1,3 → [1,1,0,1,0,0,0,0]=9，一致。
- 易错点「^是异或不是乘方(2^3=1不是8)」「运算符优先级要加括号」「>> vs >>>」「1<<31 得负数」「~0=-1」「异或交换不能对同一变量」均正确。
- 无冲突。

## 第二件·层2两视角答题

### ① 动态数组手写(扩容)

**Q1: 为什么用倍增而不是固定增量扩容？**
- 文档视角: 固定 +10 会让 n 次插入退化 O(n²)；倍增才能均摊 O(1)。(✓)
- 代码视角: ensureCap 用 `while(newCap<minCap) newCap*=2` 倍增，add 尾部均摊 O(1)。(✓)

**Q2: 中间插入和删除时元素搬移方向分别是什么？为什么？**
- 文档视角: 插入从后往前搬(避免覆盖后段)，删除从前往后搬(填补空洞)。(✓)
- 代码视角: add(idx,v) `for(i=size;i>idx;i--) data[i]=data[i-1]` 从后往前；removeAt `for(i=idx;i<size-1;i++) data[i]=data[i+1]` 从前往后。(✓)

### ② 双指针/滑动窗口

**Q1: 对撞双指针求两数之和的前提是什么？快慢去重 slow 的作用？**
- 文档视角: 前提数组已排序。slow 指向已确定唯一段末尾，遇新值先 slow++ 再赋值。(✓)
- 代码视角: twoSumSorted 参数名 sorted，lo<hi 对撞；removeDupInPlace 中 slow 指向唯一段末尾，先 slow++ 再 sorted[slow]=sorted[fast]。(✓)

**Q2: 可变窗口收缩为什么用 while 不用 if？**
- 文档视角: 可能要连续收缩多次才能退出满足条件。(✓)
- 代码视角: minWindowLen 中 `while(sum>=target)` 连续收缩左端 sum-=a[lo++]。(✓)

### ③ 位运算技巧

**Q1: 异或找落单数原理？a^a 和 a^0 等于什么？**
- 文档视角: a^a=0, a^0=a，满足交换律结合律，成对抵消剩落单的。(✓)
- 代码视角: xorFindSingle 中 r=0; r^=v 循环，0^x=x, x^x=0，成对抵消。(✓)

**Q2: 如何判断 2 的幂？为什么？**
- 文档视角: n>0 && (n&(n-1))==0。2 的幂只有一个 1，n-1 把该位变 0 其余变 1，相与为 0。(✓)
- 代码视角: isPow2 实现 `n>0 && (n&(n-1))==0`。(✓)

**两视角结论: 全部 PASS，无返工。**

## 修复清单

| # | 文件 | 问题 | 修复 |
|---|------|------|------|
| 1 | 02-two-pointers-sliding-window.java | 预期输出注释 `twoSumSorted: [1, 2]` 与实际 `twoSumSorted: [0, 1]` 不符（实际输出正确，注释错误） | 注释改为 `// twoSumSorted: [0, 1]`，重编译重运行确认一致 |

## 最终编译状态

- 01-dynamic-array.java: 编译通过，运行输出与预期完全一致。
- 02-two-pointers-sliding-window.java: 编译通过，修复后运行输出与预期完全一致。
- 03-bit-tricks.java: 编译通过，运行输出与预期完全一致。

**verdict: PASS**
