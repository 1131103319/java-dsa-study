import java.util.Arrays;

/**
 * 二分查找：左边界与右边界 (Leftmost / Rightmost Binary Search)
 * 左边界：找到目标后继续向左搜索，返回第一个等于目标的位置。
 * 右边界：找到目标后继续向右搜索，返回最后一个等于目标的位置。
 */
class BinarySearchLeftRightBound {

    // 左边界：第一个 >= key 的位置（也即第一个 == key 的位置）
    static int leftBound(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= key) hi = mid - 1;
            else lo = mid + 1;
        }
        // lo 是第一个 >= key 的位置
        if (lo < a.length && a[lo] == key) return lo;
        return -1;
    }

    // 右边界：最后一个 <= key 的位置（也即最后一个 == key 的位置）
    static int rightBound(int[] a, int key) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] <= key) lo = mid + 1;
            else hi = mid - 1;
        }
        // hi 是最后一个 <= key 的位置
        if (hi >= 0 && a[hi] == key) return hi;
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 2, 2, 3, 4, 5};
        System.out.println("数组: " + Arrays.toString(a));

        System.out.println("查找 2:");
        System.out.println("  左边界: " + leftBound(a, 2));
        System.out.println("  右边界: " + rightBound(a, 2));

        System.out.println("查找 6:");
        System.out.println("  左边界: " + leftBound(a, 6));
        System.out.println("  右边界: " + rightBound(a, 6));
    }
}
// 预期输出:
// 数组: [1, 2, 2, 2, 3, 4, 5]
// 查找 2:
//   左边界: 1
//   右边界: 3
// 查找 6:
//   左边界: -1
//   右边界: -1
