import java.util.Arrays;

/**
 * KMP 字符串匹配 (Knuth-Morris-Pratt)
 * 预处理 pattern 构建 LPS（最长公共前后缀）数组，
 * 匹配失败时利用 LPS 跳过已知不可能匹配的位置。
 * 时间 O(n + m)，空间 O(m)。
 */
class KmpSearch {

    // 构建 LPS 数组
    static int[] buildLPS(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        int len = 0; // 当前最长公共前后缀长度
        int i = 1;
        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        return lps;
    }

    static int kmpSearch(String text, String pattern) {
        int n = text.length(), m = pattern.length();
        int[] lps = buildLPS(pattern);
        System.out.println("  LPS数组: " + Arrays.toString(lps));

        int i = 0, j = 0; // i: text指针, j: pattern指针
        int comparisons = 0;
        while (i < n) {
            comparisons++;
            if (text.charAt(i) == pattern.charAt(j)) {
                i++;
                j++;
                if (j == m) {
                    System.out.println("  匹配位置: " + (i - j) + " (总比较次数: " + comparisons + ")");
                    return i - j;
                }
            } else {
                if (j != 0) {
                    j = lps[j - 1]; // 利用 LPS 回退
                } else {
                    i++;
                }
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
        kmpSearch(text, pattern);
    }
}
// 预期输出:
// 文本: ABABDABACDABABCABAB
// 模式: ABABC
//   LPS数组: [0, 0, 1, 2, 0]
//   匹配位置: 10 (总比较次数: 19)
