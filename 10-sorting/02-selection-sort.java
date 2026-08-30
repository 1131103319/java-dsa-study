import java.util.Arrays;

/**
 * 选择排序 (Selection Sort)
 * 每轮在未排序区找最小值，与未排序区首位交换。
 */
class SelectionSort {

    static void selectionSort(int[] a) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (a[j] < a[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                int t = a[i];
                a[i] = a[minIdx];
                a[minIdx] = t;
            }
            System.out.println("第" + (i + 1) + "轮 (minIdx=" + minIdx + "): " + Arrays.toString(a));
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("排序前: " + Arrays.toString(a));
        selectionSort(a);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// 第1轮 (minIdx=3): [1, 2, 8, 5, 3]
// 第2轮 (minIdx=1): [1, 2, 8, 5, 3]
// 第3轮 (minIdx=4): [1, 2, 3, 5, 8]
// 第4轮 (minIdx=3): [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
