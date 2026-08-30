import java.util.Arrays;

/**
 * 归并排序求逆序对 (Count Inversions via Merge Sort)
 * 合并时若左子数组元素 a[i] > 右子数组元素 a[j]，
 * 则 a[i..mid] 全部与 a[j] 构成逆序对，计数 += (mid - i + 1)。
 */
class MergeInversionCount {

    static long count = 0;

    static void merge(int[] a, int lo, int mid, int hi) {
        int[] tmp = new int[hi - lo + 1];
        int i = lo, j = mid + 1, k = 0;
        while (i <= mid && j <= hi) {
            if (a[i] <= a[j]) {
                tmp[k++] = a[i++];
            } else {
                // a[i] > a[j]：a[i..mid] 都比 a[j] 大
                count += (mid - i + 1);
                tmp[k++] = a[j++];
            }
        }
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, lo, tmp.length);
    }

    static void mergeSort(int[] a, int lo, int hi) {
        if (lo < hi) {
            int mid = (lo + hi) / 2;
            mergeSort(a, lo, mid);
            mergeSort(a, mid + 1, hi);
            merge(a, lo, mid, hi);
            System.out.println("合并 [" + lo + "," + hi + "]: " + Arrays.toString(a));
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("数组: " + Arrays.toString(a));
        mergeSort(a, 0, a.length - 1);
        System.out.println("排序后: " + Arrays.toString(a));
        System.out.println("逆序对数: " + count);
    }
}
// 预期输出:
// 数组: [5, 2, 8, 1, 3]
// 合并 [0,1]: [2, 5, 8, 1, 3]
// 合并 [0,2]: [2, 5, 8, 1, 3]
// 合并 [3,4]: [2, 5, 8, 1, 3]
// 合并 [0,4]: [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
// 逆序对数: 6
