// 双指针 / 滑动窗口技巧
// 预期输出:
// twoSumSorted: [0, 1]
// removeDupInPlace: 5
// maxSubarraySum (k=3): 18
// minWindowLen (target>=12, all positive): 3
// longestNoRepeat: 3
// TWO_POINTER_OK

class TwoPointersSlidingWindow {

    // ---- 1. 对撞双指针：有序数组两数之和 ----
    // 返回下标（0-based），不存在返回 null
    static int[] twoSumSorted(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo < hi) {
            int sum = sorted[lo] + sorted[hi];
            if (sum == target) return new int[]{lo, hi};
            else if (sum < target) lo++;    // 和太小，左指针右移
            else hi--;                      // 和太大，右指针左移
        }
        return null;
    }

    // ---- 2. 快慢双指针：有序数组原地去重，返回新长度 ----
    static int removeDupInPlace(int[] sorted) {
        if (sorted.length == 0) return 0;
        int slow = 0;                       // slow 指向"已确定的唯一段末尾"
        for (int fast = 1; fast < sorted.length; fast++) {
            if (sorted[fast] != sorted[slow]) {
                slow++;
                sorted[slow] = sorted[fast]; // 把新值搬到 slow 位置
            }
        }
        return slow + 1;                     // 长度 = 末尾下标 + 1
    }

    // ---- 3. 固定窗口：长度为 k 的最大子数组和 ----
    static int maxSubarraySum(int[] a, int k) {
        if (a.length < k) return -1;
        int win = 0;
        for (int i = 0; i < k; i++) win += a[i];  // 先算第一个窗口
        int max = win;
        for (int i = k; i < a.length; i++) {
            win += a[i] - a[i - k];                // 右边进一个、左边出一个
            if (win > max) max = win;
        }
        return max;
    }

    // ---- 4. 可变窗口：正整数数组中和 >= target 的最短子数组长度 ----
    static int minWindowLen(int[] a, int target) {
        int lo = 0, sum = 0, minLen = Integer.MAX_VALUE;
        for (int hi = 0; hi < a.length; hi++) {
            sum += a[hi];                          // 右边界扩张
            while (sum >= target) {                // 满足条件就尝试收缩
                if (hi - lo + 1 < minLen) minLen = hi - lo + 1;
                sum -= a[lo++];                    // 左边界收缩
            }
        }
        return minLen == Integer.MAX_VALUE ? 0 : minLen;
    }

    // ---- 5. 可变窗口：最长无重复字符子串（字符为小写字母）----
    static int longestNoRepeat(String s) {
        boolean[] seen = new boolean[26];
        int lo = 0, max = 0;
        for (int hi = 0; hi < s.length(); hi++) {
            int c = s.charAt(hi) - 'a';
            while (seen[c]) {                      // 出现重复，收缩左端
                seen[s.charAt(lo) - 'a'] = false;
                lo++;
            }
            seen[c] = true;
            if (hi - lo + 1 > max) max = hi - lo + 1;
        }
        return max;
    }

    public static void main(String[] args) {
        // 1. 两数之和
        int[] sorted = {1, 2, 3, 4, 6};
        int[] r = twoSumSorted(sorted, 3);
        System.out.println("twoSumSorted: [" + r[0] + ", " + r[1] + "]");

        // 2. 原地去重
        int[] dup = {1, 1, 2, 3, 3, 3, 4, 5};
        int newLen = removeDupInPlace(dup);
        System.out.println("removeDupInPlace: " + newLen);

        // 3. 固定窗口最大和：数组 {1,3,5,7,6,2}, k=3
        //    窗口 [1,3,5]=9, [3,5,7]=15, [5,7,6]=18, [7,6,2]=15 → max=18
        int[] a2 = {1, 3, 5, 7, 6, 2};
        System.out.println("maxSubarraySum (k=3): " + maxSubarraySum(a2, 3));

        // 4. 最短窗口和 >= 12：数组 {1,2,3,4,5}
        //    {3,4,5}=12 长度3 是最短
        int[] a3 = {1, 2, 3, 4, 5};
        System.out.println("minWindowLen (target>=12, all positive): " + minWindowLen(a3, 12));

        // 5. 最长无重复子串
        System.out.println("longestNoRepeat: " + longestNoRepeat("abcabcbb")); // abc → 3

        System.out.println("TWO_POINTER_OK");
    }
}
