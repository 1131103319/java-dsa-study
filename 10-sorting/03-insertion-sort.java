import java.util.Arrays;

/**
 * 插入排序 (Insertion Sort)
 * 将未排序区元素逐个插入已排序区的正确位置。
 */
class InsertionSort {

    static void insertionSort(int[] a) {
        int n = a.length;
        for (int i = 1; i < n; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
            System.out.println("插入 " + key + " 后: " + Arrays.toString(a));
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("排序前: " + Arrays.toString(a));
        insertionSort(a);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// 插入 2 后: [2, 5, 8, 1, 3]
// 插入 8 后: [2, 5, 8, 1, 3]
// 插入 1 后: [1, 2, 5, 8, 3]
// 插入 3 后: [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
