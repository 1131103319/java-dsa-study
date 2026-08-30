# 10 Rabin-Karp 字符串匹配

> 配对文件: `10-rabin-karp-search.java`

## 比喻

你给每个长度为 m 的子串算一个"指纹"（哈希值）。先算出 pattern 的指纹，再扫描文本中每个长度为 m 的子串的指纹。指纹不同肯定不匹配，直接跳过；指纹相同再逐字验证（因为不同串可能有相同指纹——哈希冲突）。关键是"滚动"算指纹：窗口右移一位时，去掉最左字符的指纹贡献，加上新字符的指纹，不用重算整个窗口。

## 定义

Rabin-Karp 用滚动哈希（rolling hash）计算文本各子串的哈希值，与模式哈希比较。哈希匹配时逐字符验证防止冲突。滚动哈希公式：

```
hash(s[i+1..i+m]) = (base * (hash(s[i..i+m-1]) - s[i] * base^(m-1)) + s[i+m]) % mod
```

- **时间复杂度**: 平均 O(n + m)；最坏 O(n×m)（大量哈希冲突时）
- **空间复杂度**: O(1)

## 为什么需要

Rabin-Karp 的核心优势是滚动哈希 O(1) 更新窗口哈希值。在多维模式匹配（如二维图像匹配）、多模式同时匹配（Aho-Corasick 的替代）场景中表现出色。它也是理解一致性哈希、Bloom Filter 等哈希应用的基础。与 KMP 相比，Rabin-Karp 的实现更直观，且在哈希函数设计良好时实际性能优秀。

## 逐字拆解

```java
final int BASE = 256;  // 字符集大小
final int MOD = 101;   // 质数模数

// 预计算 base^(m-1) % mod
int h = 1;
for (int i = 0; i < m - 1; i++) h = (h * BASE) % MOD;

// 计算 pattern 哈希和 text 第一个窗口哈希
int patHash = 0, txtHash = 0;
for (int i = 0; i < m; i++) {
    patHash = (patHash * BASE + pattern.charAt(i)) % MOD;
    txtHash = (txtHash * BASE + text.charAt(i)) % MOD;
}

// 滚动哈希匹配
for (int i = 0; i <= n - m; i++) {
    if (patHash == txtHash) {
        // 哈希匹配 → 逐字符验证
        if (verify(text, pattern, i)) return i;
    }
    if (i < n - m) {
        // 滚动更新：去掉最左字符，加上新字符
        txtHash = (BASE * (txtHash - text.charAt(i) * h) + text.charAt(i + m)) % MOD;
        if (txtHash < 0) txtHash += MOD;  // Java 取模可能为负
    }
}
```

以 text=`"ABABDABACDABABCABAB"`, pattern=`"ABABC"` 为例：

```
pattern 哈希 = 62 (mod 101)

扫描各窗口哈希（滚动更新）:
  位置 0-9: 哈希值均 ≠ 62，跳过
  位置 10: txtHash = 62 == patHash → 逐字符验证 → "ABABC" 完全匹配 ✓
```

关键点拆解：
- **BASE 的选择**: 通常取字符集大小（ASCII 取 256）。BASE 越大冲突越少但哈希值越大
- **MOD 的选择**: 取质数减少冲突。MOD 越大冲突越少。教学用小质数 101 便于演示
- **h = base^(m-1) % mod**: 预计算最高位的权重，用于滚动时去掉最左字符
- **滚动更新**: `txtHash = base * (txtHash - text[i]*h) + text[i+m]`。减去最左字符贡献，乘 base，加新字符
- **负数处理**: Java 的 `%` 对负数返回负值，需 `+ MOD` 转正

## 易错点

1. **负数取模**: Java 中 `(-5) % 101 = -5`，不是 96。必须 `if (txtHash < 0) txtHash += MOD`
2. **h 的预计算**: `h = base^(m-1) % mod` 不是 `base^m`。因为要去掉的是最高位字符的权重
3. **哈希冲突**: 不同子串可能有相同哈希值，必须逐字符验证。不验证直接返回会导致误匹配
4. **MOD 太小**: MOD=101 对长模式冲突率高。生产环境用大质数（如 10^9+7）或双重哈希
5. **溢出处理**: 不取模时哈希值指数增长会溢出 long。必须每步取模
6. **与 KMP 的对比**: KMP 保证 O(n+m) 无最坏退化；Rabin-Karp 平均 O(n+m) 但哈希冲突多时退化。Rabin-Karp 实现更简洁，且扩展到多模式匹配更自然
