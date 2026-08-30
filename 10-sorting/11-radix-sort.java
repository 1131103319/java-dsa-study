import java.util.Arrays;

/**
 * 基数排序 (Radix Sort) — LSD 最低位优先
 * 从个位开始，逐位用计数排序（稳定）排列。
 * 时间 O(d*(n+k))，d 为最大位数，k 为基数（此处 10）。
 */
class RadixSort {

    static void countingByDigit(int[] a, int exp) {
        int n = a.length;
        int[] output = new int[n];
        int[] count = new int[10];

        for (int v : a) count[(v / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int digit = (a[i] / exp) % 10;
            output[--count[digit]] = a[i];
        }
        System.arraycopy(output, 0, a, 0, n);
    }

    static void radixSort(int[] a) {
        int max = a[0];
        for (int v : a) if (v > max) max = v;
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingByDigit(a, exp);
            System.out.println("按 " + exp + " 位排序: " + Arrays.toString(a));
        }
    }

    public static void main(String[] args) {
        int[] a = {170, 45, 75, 90, 802, 24, 2, 66};
        System.out.println("排序前: " + Arrays.toString(a));
        radixSort(a);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [170, 45, 75, 90, 802, 24, 2, 66]
// 按 1 位排序: [170, 90, 802, 2, 24, 45, 75, 66]
// 按 10 位排序: [802, 2, 24, 45, 66, 170, 75, 90]
// 按 100 位排序: [2, 24, 45, 66, 75, 90, 170, 802]
// 排序后: [2, 24, 45, 66, 75, 90, 170, 802]
