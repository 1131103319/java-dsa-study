import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 桶排序 (Bucket Sort)
 * 将元素按值分配到若干桶中，桶内排序后依次拼接。
 * 适用于均匀分布的浮点数。时间平均 O(n+k)，最坏 O(n^2)。
 */
class BucketSort {

    static void bucketSort(double[] a) {
        int n = a.length;
        int bucketCount = 5;
        @SuppressWarnings("unchecked")
        List<Double>[] buckets = new ArrayList[bucketCount];
        for (int i = 0; i < bucketCount; i++) buckets[i] = new ArrayList<>();

        // 分配到桶
        for (double v : a) {
            int idx = Math.min((int) (v * bucketCount), bucketCount - 1);
            buckets[idx].add(v);
        }

        // 桶内排序 + 输出
        for (int i = 0; i < bucketCount; i++) {
            Collections.sort(buckets[i]);
            System.out.println("桶 " + i + ": " + buckets[i]);
        }

        // 拼接
        int k = 0;
        for (int i = 0; i < bucketCount; i++) {
            for (double v : buckets[i]) {
                a[k++] = v;
            }
        }
    }

    public static void main(String[] args) {
        double[] a = {0.78, 0.17, 0.39, 0.26, 0.72, 0.94, 0.21, 0.12, 0.23, 0.68};
        System.out.print("排序前: [");
        for (int i = 0; i < a.length; i++) System.out.print(a[i] + (i < a.length - 1 ? ", " : ""));
        System.out.println("]");
        bucketSort(a);
        System.out.print("排序后: [");
        for (int i = 0; i < a.length; i++) System.out.print(a[i] + (i < a.length - 1 ? ", " : ""));
        System.out.println("]");
    }
}
// 预期输出:
// 排序前: [0.78, 0.17, 0.39, 0.26, 0.72, 0.94, 0.21, 0.12, 0.23, 0.68]
// 桶 0: [0.12, 0.17]
// 桶 1: [0.21, 0.23, 0.26, 0.39]
// 桶 2: []
// 桶 3: [0.68, 0.72, 0.78]
// 桶 4: [0.94]
// 排序后: [0.12, 0.17, 0.21, 0.23, 0.26, 0.39, 0.68, 0.72, 0.78, 0.94]
