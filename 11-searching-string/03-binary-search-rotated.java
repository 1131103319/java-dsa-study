import java.util.Arrays;

/**
 * 旋转有序数组中的二分查找
 * 旋转数组如 [4,5,6,7,0,1,2]：一半有序，另一半含旋转点。
 * 每次取 mid 后判断哪半有序，再决定搜索方向。
 */
class BinarySearchRotated {

    static int search(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            System.out.println("  lo=" + lo + " hi=" + hi + " mid=" + mid + " a[mid]=" + a[mid]);
            if (a[mid] == key) return mid;
            if (a[lo] <= a[mid]) { // 左半有序
                if (a[lo] <= key && key < a[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else { // 右半有序
                if (a[mid] < key && key <= a[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {4, 5, 6, 7, 0, 1, 2};
        System.out.println("数组: " + Arrays.toString(a));

        System.out.println("查找 0:");
        System.out.println("结果: " + search(a, 0));

        System.out.println("查找 3:");
        System.out.println("结果: " + search(a, 3));
    }
}
// 预期输出:
// 数组: [4, 5, 6, 7, 0, 1, 2]
// 查找 0:
//   lo=0 hi=6 mid=3 a[mid]=7
//   lo=4 hi=6 mid=5 a[mid]=1
//   lo=4 hi=4 mid=4 a[mid]=0
// 结果: 4
// 查找 3:
//   lo=0 hi=6 mid=3 a[mid]=7
//   lo=4 hi=6 mid=5 a[mid]=1
//   lo=6 hi=6 mid=6 a[mid]=2
// 结果: -1
