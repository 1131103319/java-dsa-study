import java.util.Arrays;
import java.util.Random;

// 分治: 归并排序 / 快速排序 / 最近点对
// 预期输出:
// ====== 1. 归并排序 Merge Sort ======
// 原始数组: [38, 27, 43, 3, 9, 82, 10]
// 分: [38, 27, 43, 3] | [9, 82, 10]
// 分: [38, 27] | [43, 3]
// 分: [38] | [27]
// 合并: [27, 38]
// 分: [43] | [3]
// 合并: [3, 43]
// 合并: [3, 27, 38, 43]
// 分: [9, 82] | [10]
// 分: [9] | [82]
// 合并: [9, 82]
// 合并: [9, 10, 82]
// 合并: [3, 9, 10, 27, 38, 43, 82]
// 排序结果: [3, 9, 10, 27, 38, 43, 82]
// ====== 2. 快速排序 Quick Sort ======
// 原始数组: [5, 3, 8, 1, 9, 2, 7, 4, 6]
// 分区(pivot=5): [4, 3, 1, 2] 5 [8, 7, 9, 6]
//   分区(pivot=4): [2, 3, 1] 4 []
//     分区(pivot=2): [1] 2 [3]
//   分区(pivot=8): [6, 7] 8 [9]
//     分区(pivot=6): [] 6 [7]
// 排序结果: [1, 2, 3, 4, 5, 6, 7, 8, 9]
// ====== 3. 最近点对 Closest Pair of Points ======
// 点集: [(2,3), (12,30), (40,50), (5,1), (12,10), (3,4)]
// 按x排序后: [(2,3), (3,4), (5,1), (12,30), (12,10), (40,50)]
// 分治求解...
// 最近点对: (2,3) 和 (3,4)
// 最小距离: 1.4142
// 暴力验证最小距离: 1.4142
// ====== 4. 复杂度对比 ======
// 归并排序: O(n log n) — 稳定排序，需要 O(n) 额外空间
// 快速排序: 平均 O(n log n)，最坏 O(n^2) — 原地排序，不稳定
// 最近点对: O(n log n) — 分治优于暴力 O(n^2)

class DivideConquer {

    // ====== 1. 归并排序 ======
    static String arrStr(int[] arr, int lo, int hi) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = lo; i <= hi; i++) {
            sb.append(arr[i]);
            if (i < hi) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    static void mergeSort(int[] arr, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        System.out.println("分: " + arrStr(arr, lo, mid) + " | " + arrStr(arr, mid + 1, hi));
        mergeSort(arr, lo, mid);
        mergeSort(arr, mid + 1, hi);
        merge(arr, lo, mid, hi);
    }

    static void merge(int[] arr, int lo, int mid, int hi) {
        int[] left = Arrays.copyOfRange(arr, lo, mid + 1);
        int[] right = Arrays.copyOfRange(arr, mid + 1, hi + 1);
        int i = 0, j = 0, k = lo;
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) arr[k++] = left[i++];
            else arr[k++] = right[j++];
        }
        while (i < left.length) arr[k++] = left[i++];
        while (j < right.length) arr[k++] = right[j++];
        System.out.println("合并: " + arrStr(arr, lo, hi));
    }

    // ====== 2. 快速排序 ======
    static void quickSort(int[] arr, int lo, int hi) {
        if (lo >= hi) return;
        int pivot = arr[lo];
        int[] part = partition(arr, lo, hi);
        System.out.println("  ".repeat(indentLevel) + "分区(pivot=" + pivot + "): " +
            arrStr(arr, lo, part[0] - 1) + " " + pivot + " " + arrStr(arr, part[0] + 1, hi));
        indentLevel++;
        quickSort(arr, lo, part[0] - 1);
        quickSort(arr, part[0] + 1, hi);
        indentLevel--;
    }

    static int indentLevel = 0;

    static int[] partition(int[] arr, int lo, int hi) {
        int pivot = arr[lo];
        int i = lo;
        for (int j = lo + 1; j <= hi; j++) {
            if (arr[j] < pivot) {
                i++;
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        int tmp = arr[lo]; arr[lo] = arr[i]; arr[i] = tmp;
        return new int[]{i};
    }

    // ====== 3. 最近点对 ======
    static class Point implements Comparable<Point> {
        double x, y;
        Point(double x, double y) { this.x = x; this.y = y; }
        public int compareTo(Point o) { return Double.compare(this.x, o.x); }
        @Override public String toString() { return "(" + (int)x + "," + (int)y + ")"; }
        double distTo(Point o) { return Math.sqrt((x-o.x)*(x-o.x) + (y-o.y)*(y-o.y)); }
    }

    static double bruteForce(Point[] pts, int lo, int hi, Point[] closest) {
        double min = Double.MAX_VALUE;
        for (int i = lo; i <= hi; i++)
            for (int j = i + 1; j <= hi; j++) {
                double d = pts[i].distTo(pts[j]);
                if (d < min) { min = d; closest[0] = pts[i]; closest[1] = pts[j]; }
            }
        return min;
    }

    static double closestPair(Point[] px, int lo, int hi, Point[] closest) {
        if (hi - lo + 1 <= 3) return bruteForce(px, lo, hi, closest);
        int mid = lo + (hi - lo) / 2;
        Point midPoint = px[mid];
        Point[] leftClosest = new Point[2];
        Point[] rightClosest = new Point[2];
        double dl = closestPair(px, lo, mid, leftClosest);
        double dr = closestPair(px, mid + 1, hi, rightClosest);
        double d;
        if (dl < dr) { d = dl; closest[0] = leftClosest[0]; closest[1] = leftClosest[1]; }
        else { d = dr; closest[0] = rightClosest[0]; closest[1] = rightClosest[1]; }
        // Build strip of points within d of midPoint.x
        Point[] strip = new Point[hi - lo + 1];
        int stripLen = 0;
        for (int i = lo; i <= hi; i++) {
            if (Math.abs(px[i].x - midPoint.x) < d) strip[stripLen++] = px[i];
        }
        // Sort strip by y
        Point[] stripSorted = Arrays.copyOf(strip, stripLen);
        Arrays.sort(stripSorted, (a, b) -> Double.compare(a.y, b.y));
        for (int i = 0; i < stripLen; i++) {
            for (int j = i + 1; j < stripLen && (stripSorted[j].y - stripSorted[i].y) < d; j++) {
                double dd = stripSorted[i].distTo(stripSorted[j]);
                if (dd < d) { d = dd; closest[0] = stripSorted[i]; closest[1] = stripSorted[j]; }
            }
        }
        return d;
    }

    static double bruteForceAll(Point[] pts, Point[] closest) {
        double min = Double.MAX_VALUE;
        for (int i = 0; i < pts.length; i++)
            for (int j = i + 1; j < pts.length; j++) {
                double d = pts[i].distTo(pts[j]);
                if (d < min) { min = d; closest[0] = pts[i]; closest[1] = pts[j]; }
            }
        return min;
    }

    public static void main(String[] args) {
        // 1. 归并排序
        System.out.println("====== 1. 归并排序 Merge Sort ======");
        int[] arr1 = {38, 27, 43, 3, 9, 82, 10};
        System.out.println("原始数组: " + Arrays.toString(arr1));
        mergeSort(arr1, 0, arr1.length - 1);
        System.out.println("排序结果: " + Arrays.toString(arr1));

        // 2. 快速排序
        System.out.println("====== 2. 快速排序 Quick Sort ======");
        int[] arr2 = {5, 3, 8, 1, 9, 2, 7, 4, 6};
        System.out.println("原始数组: " + Arrays.toString(arr2));
        indentLevel = 0;
        quickSort(arr2, 0, arr2.length - 1);
        System.out.println("排序结果: " + Arrays.toString(arr2));

        // 3. 最近点对
        System.out.println("====== 3. 最近点对 Closest Pair of Points ======");
        Point[] pts = {
            new Point(2, 3), new Point(12, 30), new Point(40, 50),
            new Point(5, 1), new Point(12, 10), new Point(3, 4)
        };
        System.out.println("点集: " + Arrays.toString(pts));
        Point[] px = pts.clone();
        Arrays.sort(px);
        System.out.println("按x排序后: " + Arrays.toString(px));
        System.out.println("分治求解...");
        Point[] closest = new Point[2];
        double minDist = closestPair(px, 0, px.length - 1, closest);
        System.out.println("最近点对: " + closest[0] + " 和 " + closest[1]);
        System.out.println("最小距离: " + String.format("%.4f", minDist));
        Point[] closestBF = new Point[2];
        double minDistBF = bruteForceAll(pts, closestBF);
        System.out.println("暴力验证最小距离: " + String.format("%.4f", minDistBF));

        // 4. 复杂度对比
        System.out.println("====== 4. 复杂度对比 ======");
        System.out.println("归并排序: O(n log n) — 稳定排序，需要 O(n) 额外空间");
        System.out.println("快速排序: 平均 O(n log n)，最坏 O(n^2) — 原地排序，不稳定");
        System.out.println("最近点对: O(n log n) — 分治优于暴力 O(n^2)");
    }
}
