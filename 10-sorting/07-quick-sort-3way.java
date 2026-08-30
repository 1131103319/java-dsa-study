import java.util.Arrays;

/**
 * 三路快速排序 (3-Way Quick Sort) — Dijkstra 荷兰国旗分区
 * 将数组分为 <pivot / ==pivot / >pivot 三段，对 < 和 > 段递归。
 * 优势：大量重复元素时避免重复处理相等键，退化接近 O(n)。
 */
class QuickSort3Way {

    static void quickSort3Way(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = a[lo];
        int lt = lo, gt = hi, i = lo + 1;
        while (i <= gt) {
            if (a[i] < pivot) {
                int t = a[lt]; a[lt] = a[i]; a[i] = t;
                lt++; i++;
            } else if (a[i] > pivot) {
                int t = a[i]; a[i] = a[gt]; a[gt] = t;
                gt--;
            } else {
                i++;
            }
        }
        System.out.println("pivot=" + pivot + ", 分区后: " + Arrays.toString(a)
                + " (lt=" + lt + ", gt=" + gt + ")");
        quickSort3Way(a, lo, lt - 1);
        quickSort3Way(a, gt + 1, hi);
    }

    public static void main(String[] args) {
        int[] a = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5};
        System.out.println("排序前: " + Arrays.toString(a));
        quickSort3Way(a, 0, a.length - 1);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5]
// pivot=3, 分区后: [1, 1, 2, 3, 3, 9, 6, 5, 5, 5, 4] (lt=3, gt=4)
// pivot=1, 分区后: [1, 1, 2, 3, 3, 9, 6, 5, 5, 5, 4] (lt=0, gt=1)
// pivot=9, 分区后: [1, 1, 2, 3, 3, 6, 5, 5, 5, 4, 9] (lt=10, gt=10)
// pivot=6, 分区后: [1, 1, 2, 3, 3, 5, 5, 5, 4, 6, 9] (lt=9, gt=9)
// pivot=5, 分区后: [1, 1, 2, 3, 3, 4, 5, 5, 5, 6, 9] (lt=6, gt=8)
// 排序后: [1, 1, 2, 3, 3, 4, 5, 5, 5, 6, 9]
