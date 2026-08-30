import java.util.*;

/**
 * ch08-02: 二叉堆实现与堆排序
 *
 * 手写最大堆: 上浮/下沉操作 + 堆排序(原地排序)。
 */
class BinaryHeapHeapSort {

    // ===== 手写最大堆 =====
    static class MaxHeap {
        private int[] heap;
        private int size;
        private int capacity;

        MaxHeap(int capacity) {
            this.capacity = capacity;
            this.heap = new int[capacity];
            this.size = 0;
        }

        // 父节点下标
        private int parent(int i) { return (i - 1) / 2; }
        // 左子节点下标
        private int leftChild(int i) { return 2 * i + 1; }
        // 右子节点下标
        private int rightChild(int i) { return 2 * i + 2; }

        // ===== 插入: 先放末尾, 再上浮 =====
        void insert(int val) {
            if (size >= capacity) throw new RuntimeException("Heap full");
            heap[size] = val;
            siftUp(size);
            size++;
        }

        // 上浮操作
        private void siftUp(int i) {
            while (i > 0 && heap[parent(i)] < heap[i]) {
                swap(i, parent(i));
                i = parent(i);
            }
        }

        // ===== 取出堆顶(最大值): 交换末尾, size--, 再下沉 =====
        int extractMax() {
            if (size == 0) throw new RuntimeException("Heap empty");
            int max = heap[0];
            heap[0] = heap[size - 1];
            size--;
            siftDown(0);
            return max;
        }

        // 下沉操作
        private void siftDown(int i) {
            while (true) {
                int largest = i;
                int l = leftChild(i);
                int r = rightChild(i);
                if (l < size && heap[l] > heap[largest]) largest = l;
                if (r < size && heap[r] > heap[largest]) largest = r;
                if (largest == i) break;
                swap(i, largest);
                i = largest;
            }
        }

        // ===== 查看堆顶(不取出) =====
        int peek() {
            if (size == 0) throw new RuntimeException("Heap empty");
            return heap[0];
        }

        int size() { return size; }

        private void swap(int i, int j) {
            int tmp = heap[i];
            heap[i] = heap[j];
            heap[j] = tmp;
        }

        // 打印堆数组
        int[] toArray() {
            return Arrays.copyOf(heap, size);
        }
    }

    // ===== 堆排序 (原地, 最大堆) =====
    // 1. 建堆: 从最后一个非叶子节点开始, 逐个下沉 → O(n)
    // 2. 排序: 交换堆顶与末尾, 缩小堆范围, 下沉堆顶 → O(n log n)
    static void heapSort(int[] arr) {
        int n = arr.length;

        // 建最大堆 (从底向上)
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDownArr(arr, i, n);
        }

        // 逐个提取最大值放到末尾
        for (int i = n - 1; i > 0; i--) {
            swapArr(arr, 0, i);
            siftDownArr(arr, 0, i);
        }
    }

    private static void siftDownArr(int[] arr, int i, int n) {
        while (true) {
            int largest = i;
            int l = 2 * i + 1;
            int r = 2 * i + 2;
            if (l < n && arr[l] > arr[largest]) largest = l;
            if (r < n && arr[r] > arr[largest]) largest = r;
            if (largest == i) break;
            swapArr(arr, i, largest);
            i = largest;
        }
    }

    private static void swapArr(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    public static void main(String[] args) {
        System.out.println("===== 1. 最大堆操作演示 =====");
        MaxHeap heap = new MaxHeap(20);
        int[] vals = {3, 10, 5, 8, 2, 7, 15, 1, 12};
        for (int v : vals) heap.insert(v);
        System.out.println("插入: " + Arrays.toString(vals));
        System.out.println("堆数组: " + Arrays.toString(heap.toArray()));
        System.out.println("堆顶(peek): " + heap.peek());

        System.out.println("\n依次取出最大值:");
        while (heap.size() > 0) {
            System.out.print(heap.extractMax() + " ");
        }
        System.out.println();

        System.out.println("\n===== 2. 堆排序演示 =====");
        int[] arr = {9, 3, 7, 1, 8, 2, 5, 10, 4, 6};
        System.out.println("排序前: " + Arrays.toString(arr));
        heapSort(arr);
        System.out.println("排序后: " + Arrays.toString(arr));

        System.out.println("\n===== 3. 堆排序 - 已排序数组 =====");
        int[] arr2 = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        System.out.println("排序前: " + Arrays.toString(arr2));
        heapSort(arr2);
        System.out.println("排序后: " + Arrays.toString(arr2));

        System.out.println("\n===== 4. 堆排序 - 逆序数组 =====");
        int[] arr3 = {10, 9, 8, 7, 6, 5, 4, 3, 2, 1};
        System.out.println("排序前: " + Arrays.toString(arr3));
        heapSort(arr3);
        System.out.println("排序后: " + Arrays.toString(arr3));
    }
}
// 预期输出:
// ===== 1. 最大堆操作演示 =====
// 插入: [3, 10, 5, 8, 2, 7, 15, 1, 12]
// 堆数组: [15, 12, 10, 8, 2, 5, 7, 1, 3]
// 堆顶(peek): 15
//
// 依次取出最大值:
// 15 12 10 8 7 5 3 2 1
//
// ===== 2. 堆排序演示 =====
// 排序前: [9, 3, 7, 1, 8, 2, 5, 10, 4, 6]
// 排序后: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
//
// ===== 3. 堆排序 - 已排序数组 =====
// 排序前: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
// 排序后: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
//
// ===== 4. 堆排序 - 逆序数组 =====
// 排序前: [10, 9, 8, 7, 6, 5, 4, 3, 2, 1]
// 排序后: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
