# 09 KMP 字符串匹配 (Knuth-Morris-Pratt)

> 配对文件: `09-kmp-search.java`

## 比喻

你在迷宫里按地图走，走到死胡同时不退回起点，而是看地图"我上一步在哪个分叉口可以走另一条路"。KMP 的 LPS 数组就是这张地图——匹配失败时告诉你 pattern 的前缀有多少已经匹配过了，直接从那里继续，不用从头来。

## 定义

KMP 算法分两步：(1) 预处理 pattern 构建 LPS（Longest Proper Prefix which is also Suffix）数组；(2) 匹配时利用 LPS 跳过已知不可能匹配的位置。LPS[i] 表示 `pattern[0..i]` 的最长公共前后缀长度。

- **时间复杂度**: O(n + m)，预处理 O(m)，匹配 O(n)
- **空间复杂度**: O(m)（LPS 数组）

## 为什么需要

朴素匹配在最坏情况下 O(n×m)，对长文本效率不可接受。KMP 将其优化到 O(n+m)，是字符串匹配的里程碑算法。其核心思想——"利用已匹配信息避免重复比较"——影响了后续的 Boyer-Moore、Aho-Corasick 等算法。KMP 也是理解正则表达式引擎（NFA/DFA）的基础。

## 逐字拆解

### 构建 LPS 数组

```java
int[] lps = new int[m];
int len = 0, i = 1;
while (i < m) {
    if (pattern.charAt(i) == pattern.charAt(len)) {
        len++;         // 前后缀匹配，长度+1
        lps[i] = len;
        i++;
    } else {
        if (len != 0) len = lps[len - 1];  // 回退到更短的前后缀
        else { lps[i] = 0; i++; }           // 无公共前后缀
    }
}
```

以 pattern = `"ABABC"` 为例构建 LPS：

```
i=0: A    → lps[0]=0 (单个字符无 proper 前后缀)
i=1: AB   → A≠B, lps[1]=0
i=2: ABA  → A==A, lps[2]=1 (前缀"A"=后缀"A")
i=3: ABAB → AB==AB, lps[3]=2 (前缀"AB"=后缀"AB")
i=4: ABABC → C≠A(len=2指向pattern[2]), 回退len=lps[1]=0, C≠A, lps[4]=0

LPS = [0, 0, 1, 2, 0]
```

### 匹配过程

```java
int i = 0, j = 0;  // i: text 指针, j: pattern 指针
while (i < n) {
    if (text.charAt(i) == pattern.charAt(j)) {
        i++; j++;
        if (j == m) return i - j;  // 完全匹配
    } else {
        if (j != 0) j = lps[j - 1];  // 利用 LPS 回退 j，i 不动！
        else i++;                     // pattern 开头就不匹配，i 前进
    }
}
```

以 text=`"ABABDABACDABABCABAB"`, pattern=`"ABABC"` 为例：

```
匹配到 i=4, j=4: text[4]='D' ≠ pattern[4]='C'
  j = lps[3] = 2  → 不用从头开始，pattern 的 "AB" 已匹配
  i=4 继续比较 pattern[2]='A' vs text[4]='D' → 不匹配
  j = lps[1] = 0  → pattern 开头
  i=5 继续比较...
...
最终在 i=10 处完全匹配，返回 10
```

关键点拆解：
- **LPS 的含义**: `lps[j]` 告诉你 `pattern[0..j]` 的前 `lps[j]` 个字符 = 后 `lps[j]` 个字符。匹配失败时，后 `lps[j]` 个字符已和 text 匹配，所以前 `lps[j]` 个字符也匹配，j 可以直接跳到 `lps[j]`
- **i 永不回退**: 朴素匹配失败后 i 前进 1，KMP 中 i 要么前进要么不动，永不后退
- **j 的回退**: `j = lps[j-1]` 利用已匹配部分的最长公共前后缀跳过重复比较
- **LPS 构建 vs 匹配**: 两者结构几乎相同，都是"匹配则前进，不匹配则按 LPS 回退"

## 易错点

1. **LPS vs 前缀函数**: LPS 数组有时也叫 prefix function 或 failure function，不同教材命名不同但含义相同
2. **proper 前后缀**: LPS 要求"proper"（不等于自身）。`"AAAA"` 的 LPS 是 3（前3=后3="AAA"），不是 4
3. **j 回退的索引**: `j = lps[j - 1]` 不是 `lps[j]`。因为 j 指向的是失败位置，已匹配部分是 `pattern[0..j-1]`
4. **i 不动是核心**: 失败时 i 不变，只有 j 回退。如果误写 i-- 或 i++ 会破坏算法正确性
5. **LPS 构建中的回退**: 构建 LPS 时 `len = lps[len - 1]` 是递归回退，不是 `len = 0`。否则无法找到次长的公共前后缀
6. **总比较次数**: KMP 保证 O(n+m)，但常数不一定比朴素小。短模式或随机文本时朴素可能更快
