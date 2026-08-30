import java.util.Arrays;

/**
 * 快速排序 (Quick Sort) — Lomuto 分区方案
 * 选最右元素为 pivot，小于 pivot 的放左，大于的放右，递归处理两侧。
 */
class QuickSort {

    static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi];
        int i = lo - 1; // i 指向"小于 pivot 区"的末尾
        for (int j = lo; j < hi; j++) {
            if (a[j] <= pivot) {
                i++;
                int t = a[i]; a[i] = a[j]; a[j] = t;
            }
        }
        int t = a[i + 1]; a[i + 1] = a[hi]; a[hi] = t;
        return i + 1;
    }

    static void quickSort(int[] a, int lo, int hi) {
        if (lo < hi) {
            int p = partition(a, lo, hi);
            System.out.println("pivot=" + a[p] + " 分区后: " + Arrays.toString(a)
                    + " (lo=" + lo + ", hi=" + hi + ", p=" + p + ")");
            quickSort(a, lo, p - 1);
            quickSort(a, p + 1, hi);
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("排序前: " + Arrays.toString(a));
        quickSort(a, 0, a.length - 1);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// pivot=3 分区后: [2, 1, 3, 5, 8] (lo=0, hi=4, p=2)
// pivot=1 分区后: [1, 2, 3, 5, 8] (lo=0, hi=1, p=0)
// pivot=8 分区后: [1, 2, 3, 5, 8] (lo=3, hi=4, p=4)
// 排序后: [1, 2, 3, 5, 8]
