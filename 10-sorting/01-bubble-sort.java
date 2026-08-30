import java.util.Arrays;

/**
 * 冒泡排序 (Bubble Sort)
 * 每轮比较相邻元素，将最大值"冒泡"到末尾。
 */
class BubbleSort {

    static void bubbleSort(int[] a) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (a[j] > a[j + 1]) {
                    int t = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = t;
                    swapped = true;
                }
            }
            System.out.println("第" + (i + 1) + "轮: " + Arrays.toString(a));
            if (!swapped) break; // 优化：本轮无交换则已有序
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("排序前: " + Arrays.toString(a));
        bubbleSort(a);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// 第1轮: [2, 5, 1, 3, 8]
// 第2轮: [2, 1, 3, 5, 8]
// 第3轮: [1, 2, 3, 5, 8]
// 第4轮: [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
