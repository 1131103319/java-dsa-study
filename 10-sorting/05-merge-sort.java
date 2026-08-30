import java.util.Arrays;

/**
 * 归并排序 (Merge Sort)
 * 分治：递归拆半 → 合并两个有序子数组。
 */
class MergeSort {

    static void merge(int[] a, int lo, int mid, int hi) {
        int[] tmp = new int[hi - lo + 1];
        int i = lo, j = mid + 1, k = 0;
        while (i <= mid && j <= hi) {
            if (a[i] <= a[j]) tmp[k++] = a[i++];
            else tmp[k++] = a[j++];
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
        System.out.println("排序前: " + Arrays.toString(a));
        mergeSort(a, 0, a.length - 1);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// 合并 [0,1]: [2, 5, 8, 1, 3]
// 合并 [0,2]: [2, 5, 8, 1, 3]
// 合并 [3,4]: [2, 5, 8, 1, 3]
// 合并 [0,4]: [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
