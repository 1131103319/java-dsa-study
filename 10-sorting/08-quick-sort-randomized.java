import java.util.Arrays;
import java.util.Random;

/**
 * 随机化快速排序 (Randomized Quick Sort)
 * 在分区前随机选一个元素与最右元素交换，再以最右为 pivot 分区。
 * 固定种子保证输出确定性。
 */
class QuickSortRandomized {

    static Random rng = new Random(42);

    static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi];
        int i = lo - 1;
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
            // 随机选 pivot：在 [lo, hi] 中随机取一个下标与 hi 交换
            int randIdx = lo + rng.nextInt(hi - lo + 1);
            int t = a[randIdx]; a[randIdx] = a[hi]; a[hi] = t;

            int p = partition(a, lo, hi);
            System.out.println("pivot=" + a[p] + ", 分区后: " + Arrays.toString(a)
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
// pivot=5, 分区后: [3, 2, 1, 5, 8] (lo=0, hi=4, p=3)
// pivot=3, 分区后: [1, 2, 3, 5, 8] (lo=0, hi=2, p=2)
// pivot=2, 分区后: [1, 2, 3, 5, 8] (lo=0, hi=1, p=1)
// 排序后: [1, 2, 3, 5, 8]
