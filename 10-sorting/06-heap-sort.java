import java.util.Arrays;

/**
 * 堆排序 (Heap Sort)
 * 1. 建大顶堆  2. 逐次将堆顶（最大值）与末尾交换，缩小堆并下沉调整。
 */
class HeapSort {

    static void siftDown(int[] a, int i, int size) {
        while (true) {
            int left = 2 * i + 1, right = 2 * i + 2, largest = i;
            if (left < size && a[left] > a[largest]) largest = left;
            if (right < size && a[right] > a[largest]) largest = right;
            if (largest == i) break;
            int t = a[i]; a[i] = a[largest]; a[largest] = t;
            i = largest;
        }
    }

    static void heapSort(int[] a) {
        int n = a.length;
        // 建堆：从最后一个非叶子节点开始下沉
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(a, i, n);
        }
        System.out.println("建堆后: " + Arrays.toString(a));
        // 排序：堆顶交换到末尾，缩小堆，下沉
        for (int size = n - 1; size > 0; size--) {
            int t = a[0]; a[0] = a[size]; a[size] = t;
            siftDown(a, 0, size);
            System.out.println("取出 " + a[size] + " 后: " + Arrays.toString(a));
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 8, 1, 3};
        System.out.println("排序前: " + Arrays.toString(a));
        heapSort(a);
        System.out.println("排序后: " + Arrays.toString(a));
    }
}
// 预期输出:
// 排序前: [5, 2, 8, 1, 3]
// 建堆后: [8, 3, 5, 1, 2]
// 取出 8 后: [5, 3, 2, 1, 8]
// 取出 5 后: [3, 1, 2, 5, 8]
// 取出 3 后: [2, 1, 3, 5, 8]
// 取出 2 后: [1, 2, 3, 5, 8]
// 排序后: [1, 2, 3, 5, 8]
