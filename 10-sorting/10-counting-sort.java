import java.util.Arrays;

/**
 * 计数排序 (Counting Sort)
 * 统计每个值出现次数，做前缀和确定位置，输出有序数组。
 * 时间 O(n+k)，空间 O(k)，k 为值域大小。稳定。
 */
class CountingSort {

    static int[] countingSort(int[] a) {
        int max = a[0], min = a[0];
        for (int v : a) { if (v > max) max = v; if (v < min) min = v; }
        int range = max - min + 1;
        int[] count = new int[range];

        // 1. 计数
        for (int v : a) count[v - min]++;
        System.out.println("计数: " + Arrays.toString(count));

        // 2. 前缀和（count[i] 表示值 i 应放在哪个位置之后）
        for (int i = 1; i < range; i++) count[i] += count[i - 1];
        System.out.println("前缀和: " + Arrays.toString(count));

        // 3. 反向填充（保证稳定性）
        int[] output = new int[a.length];
        for (int i = a.length - 1; i >= 0; i--) {
            int idx = --count[a[i] - min];
            output[idx] = a[i];
        }
        return output;
    }

    public static void main(String[] args) {
        int[] a = {3, 1, 4, 1, 5, 9, 2, 6};
        System.out.println("排序前: " + Arrays.toString(a));
        int[] sorted = countingSort(a);
        System.out.println("排序后: " + Arrays.toString(sorted));
    }
}
// 预期输出:
// 排序前: [3, 1, 4, 1, 5, 9, 2, 6]
// 计数: [2, 1, 1, 1, 1, 1, 0, 0, 1]
// 前缀和: [2, 3, 4, 5, 6, 7, 7, 7, 8]
// 排序后: [1, 1, 2, 3, 4, 5, 6, 9]
