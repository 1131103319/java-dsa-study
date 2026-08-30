import java.util.Arrays;

/**
 * 标准二分查找 (Binary Search)
 * 在有序数组中每次取中点比较，缩小一半搜索区间。
 * 时间 O(log n)，空间 O(1)。
 */
class BinarySearchStandard {

    static int binarySearch(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2; // 防溢出
            System.out.println("  lo=" + lo + " hi=" + hi + " mid=" + mid + " a[mid]=" + a[mid]);
            if (a[mid] == key) return mid;
            else if (a[mid] < key) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 5, 7, 9, 11, 13, 15, 17, 19};
        System.out.println("数组: " + Arrays.toString(a));

        System.out.println("查找 7:");
        int r1 = binarySearch(a, 7);
        System.out.println("结果: " + r1);

        System.out.println("查找 8:");
        int r2 = binarySearch(a, 8);
        System.out.println("结果: " + r2);
    }
}
// 预期输出:
// 数组: [1, 3, 5, 7, 9, 11, 13, 15, 17, 19]
// 查找 7:
//   lo=0 hi=9 mid=4 a[mid]=9
//   lo=0 hi=3 mid=1 a[mid]=3
//   lo=2 hi=3 mid=2 a[mid]=5
//   lo=3 hi=3 mid=3 a[mid]=7
// 结果: 3
// 查找 8:
//   lo=0 hi=9 mid=4 a[mid]=9
//   lo=0 hi=3 mid=1 a[mid]=3
//   lo=2 hi=3 mid=2 a[mid]=5
//   lo=3 hi=3 mid=3 a[mid]=7
// 结果: -1
