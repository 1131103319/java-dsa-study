/**
 * 朴素字符串匹配 (Naive String Matching)
 * 对每个起始位置 i，逐字符比较 pattern 与 text[i..i+m-1]。
 * 时间 O((n-m+1)*m)，最坏 O(n*m)。
 */
class NaiveStringMatch {

    static int naiveSearch(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        int comparisons = 0;
        for (int i = 0; i <= n - m; i++) {
            int j = 0;
            while (j < m && text.charAt(i + j) == pattern.charAt(j)) {
                comparisons++;
                j++;
            }
            if (j < m) comparisons++; // 最后一次不匹配的比较
            if (j == m) {
                System.out.println("  匹配位置: " + i + " (总比较次数: " + comparisons + ")");
                return i;
            }
        }
        System.out.println("  未匹配 (总比较次数: " + comparisons + ")");
        return -1;
    }

    public static void main(String[] args) {
        String text = "ABABDABACDABABCABAB";
        String pattern = "ABABC";
        System.out.println("文本: " + text);
        System.out.println("模式: " + pattern);
        naiveSearch(text, pattern);

        System.out.println();
        pattern = "ABABX";
        System.out.println("模式: " + pattern);
        naiveSearch(text, pattern);
    }
}
// 预期输出:
// 文本: ABABDABACDABABCABAB
// 模式: ABABC
//   匹配位置: 10 (总比较次数: 25)
//
// 模式: ABABX
//   未匹配 (总比较次数: 31)
