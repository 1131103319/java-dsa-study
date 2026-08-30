import java.util.Arrays;

/**
 * 插值查找 (Interpolation Search)
 * 二分查找的变种：mid 不取正中，而是按 key 在值域中的比例估算位置。
 * 公式: pos = lo + (key - a[lo]) * (hi - lo) / (a[hi] - a[lo])
 * 适用于均匀分布的有序数据，平均 O(log log n)；最坏 O(n)。
 */
class InterpolationSearch {

    static int interpolationSearch(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi && key >= a[lo] && key <= a[hi]) {
            if (lo == hi) {
                if (a[lo] == key) return lo;
                return -1;
            }
            int pos = lo + (key - a[lo]) * (hi - lo) / (a[hi] - a[lo]);
            System.out.println("  lo=" + lo + " hi=" + hi + " pos=" + pos + " a[pos]=" + a[pos]);
            if (a[pos] == key) return pos;
            if (a[pos] < key) lo = pos + 1;
            else hi = pos - 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        System.out.println("数组: " + Arrays.toString(a));

        System.out.println("查找 70:");
        System.out.println("结果: " + interpolationSearch(a, 70));

        System.out.println("查找 25:");
        System.out.println("结果: " + interpolationSearch(a, 25));
    }
}
// 预期输出:
// 数组: [10, 20, 30, 40, 50, 60, 70, 80, 90, 100]
// 查找 70:
//   lo=0 hi=9 pos=6 a[pos]=70
// 结果: 6
// 查找 25:
//   lo=0 hi=9 pos=1 a[pos]=20
// 结果: -1
