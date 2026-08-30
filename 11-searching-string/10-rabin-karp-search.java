/**
 * Rabin-Karp 字符串匹配
 * 用滚动哈希计算文本子串与模式的哈希值，哈希匹配时再逐字符验证。
 * 平均 O(n+m)，最坏 O(n*m)（哈希冲突多时）。
 * 滚动哈希: hash(s[i+1..i+m]) = (base * (hash(s[i..i+m-1]) - s[i]*base^(m-1)) + s[i+m]) % mod
 */
class RabinKarpSearch {

    static final int BASE = 256;
    static final int MOD = 101; // 小质数便于演示

    static int rabinKarpSearch(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        if (m > n) return -1;

        // 计算 pattern 的哈希和 text 第一个窗口的哈希
        int patHash = 0, txtHash = 0, h = 1;
        for (int i = 0; i < m - 1; i++) h = (h * BASE) % MOD;
        for (int i = 0; i < m; i++) {
            patHash = (patHash * BASE + pattern.charAt(i)) % MOD;
            txtHash = (txtHash * BASE + text.charAt(i)) % MOD;
        }
        System.out.println("  pattern哈希: " + patHash);

        int comparisons = 0;
        for (int i = 0; i <= n - m; i++) {
            if (patHash == txtHash) {
                System.out.println("  哈希匹配于位置 " + i + " (txtHash=" + txtHash + ")");
                // 逐字符验证
                int j = 0;
                while (j < m && text.charAt(i + j) == pattern.charAt(j)) {
                    comparisons++;
                    j++;
                }
                if (j == m) {
                    comparisons += (j > 0 ? 0 : 0); // 全部匹配，比较数已计
                    System.out.println("  确认匹配位置: " + i + " (字符比较: " + comparisons + "次)");
                    return i;
                }
                comparisons++; // 最后一次不匹配
                System.out.println("  哈希冲突(伪匹配)于位置 " + i);
            }
            // 滚动哈希
            if (i < n - m) {
                txtHash = (BASE * (txtHash - text.charAt(i) * h) + text.charAt(i + m)) % MOD;
                if (txtHash < 0) txtHash += MOD;
            }
        }
        System.out.println("  未匹配 (字符比较: " + comparisons + "次)");
        return -1;
    }

    public static void main(String[] args) {
        String text = "ABABDABACDABABCABAB";
        String pattern = "ABABC";
        System.out.println("文本: " + text);
        System.out.println("模式: " + pattern);
        rabinKarpSearch(text, pattern);
    }
}
// 预期输出:
// 文本: ABABDABACDABABCABAB
// 模式: ABABC
//   pattern哈希: 62
//   哈希匹配于位置 10 (txtHash=62)
//   确认匹配位置: 10 (字符比较: 5次)
