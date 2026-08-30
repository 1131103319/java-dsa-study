import java.util.*;

/**
 * ch08-03: 优先队列与 Top-K 问题
 *
 * 手写最小堆实现的优先队列 + Top-K 问题求解。
 */
class PriorityQueueTopK {

    // ===== 手写最小堆优先队列 =====
    static class MinHeapPQ {
        private int[] heap;
        private int size;
        private int capacity;

        MinHeapPQ(int capacity) {
            this.capacity = capacity;
            this.heap = new int[capacity];
            this.size = 0;
        }

        private int parent(int i) { return (i - 1) / 2; }
        private int left(int i) { return 2 * i + 1; }
        private int right(int i) { return 2 * i + 2; }

        void offer(int val) {
            if (size >= capacity) throw new RuntimeException("PQ full");
            heap[size] = val;
            siftUp(size);
            size++;
        }

        int poll() {
            if (size == 0) throw new RuntimeException("PQ empty");
            int min = heap[0];
            heap[0] = heap[size - 1];
            size--;
            siftDown(0);
            return min;
        }

        int peek() {
            if (size == 0) throw new RuntimeException("PQ empty");
            return heap[0];
        }

        int size() { return size; }
        boolean isEmpty() { return size == 0; }

        private void siftUp(int i) {
            while (i > 0 && heap[parent(i)] > heap[i]) {
                swap(i, parent(i));
                i = parent(i);
            }
        }

        private void siftDown(int i) {
            while (true) {
                int smallest = i;
                int l = left(i), r = right(i);
                if (l < size && heap[l] < heap[smallest]) smallest = l;
                if (r < size && heap[r] < heap[smallest]) smallest = r;
                if (smallest == i) break;
                swap(i, smallest);
                i = smallest;
            }
        }

        private void swap(int i, int j) {
            int tmp = heap[i]; heap[i] = heap[j]; heap[j] = tmp;
        }

        int[] toArray() { return Arrays.copyOf(heap, size); }
    }

    // ===== Top-K: 找最大的 K 个元素 (用最小堆, 堆大小 K) =====
    // 思路: 维护大小为 K 的最小堆
    //   - 新元素 > 堆顶 → 替换堆顶并下沉
    //   - 最终堆中就是最大的 K 个元素
    static int[] topK(int[] nums, int k) {
        MinHeapPQ pq = new MinHeapPQ(k);
        for (int num : nums) {
            if (pq.size() < k) {
                pq.offer(num);
            } else if (num > pq.peek()) {
                // 替换堆顶
                pq.poll();
                pq.offer(num);
            }
        }
        // 堆中元素就是 Top-K, 取出排序
        int[] result = pq.toArray();
        Arrays.sort(result);
        // 降序排列
        int[] desc = new int[result.length];
        for (int i = 0; i < result.length; i++) {
            desc[i] = result[result.length - 1 - i];
        }
        return desc;
    }

    // ===== Top-K: 找最小的 K 个元素 (用最大堆, 堆大小 K) =====
    static int[] bottomK(int[] nums, int k) {
        // 用最大堆, 维护大小K, 新元素 < 堆顶 → 替换
        int[] maxHeap = new int[k];
        int size = 0;
        for (int num : nums) {
            if (size < k) {
                maxHeap[size] = num;
                siftUpMax(maxHeap, size);
                size++;
            } else if (num < maxHeap[0]) {
                maxHeap[0] = num;
                siftDownMax(maxHeap, 0, k);
            }
        }
        Arrays.sort(maxHeap);
        return maxHeap;
    }

    private static void siftUpMax(int[] arr, int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (arr[p] >= arr[i]) break;
            int tmp = arr[p]; arr[p] = arr[i]; arr[i] = tmp;
            i = p;
        }
    }

    private static void siftDownMax(int[] arr, int i, int n) {
        while (true) {
            int largest = i;
            int l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && arr[l] > arr[largest]) largest = l;
            if (r < n && arr[r] > arr[largest]) largest = r;
            if (largest == i) break;
            int tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            i = largest;
        }
    }

    public static void main(String[] args) {
        System.out.println("===== 1. 优先队列(最小堆)演示 =====");
        MinHeapPQ pq = new MinHeapPQ(20);
        int[] vals = {5, 3, 8, 1, 9, 2, 7, 4, 6};
        for (int v : vals) pq.offer(v);
        System.out.println("插入: " + Arrays.toString(vals));
        System.out.println("堆顶(最小): " + pq.peek());
        System.out.print("依次出队(从小到大): ");
        while (!pq.isEmpty()) {
            System.out.print(pq.poll() + " ");
        }
        System.out.println();

        System.out.println("\n===== 2. 优先队列模拟任务调度 =====");
        // 每个任务有优先级, 数字越小优先级越高
        String[] tasks = {"写文档", "修复Bug", "开会", "代码评审", "部署"};
        int[] priorities = {3, 1, 4, 2, 5};
        MinHeapPQ schedulePQ = new MinHeapPQ(10);
        for (int p : priorities) schedulePQ.offer(p);
        System.out.println("任务优先级: " + Arrays.toString(priorities));
        System.out.print("执行顺序(按优先级): ");
        Map<Integer, String> taskMap = new HashMap<>();
        for (int i = 0; i < tasks.length; i++) taskMap.put(priorities[i], tasks[i]);
        while (!schedulePQ.isEmpty()) {
            int p = schedulePQ.poll();
            System.out.print("[" + p + ":" + taskMap.get(p) + "] ");
        }
        System.out.println();

        System.out.println("\n===== 3. Top-K 问题: 找最大的 K 个元素 =====");
        int[] nums = {3, 1, 5, 7, 2, 8, 6, 4, 9, 0, 10};
        System.out.println("数组: " + Arrays.toString(nums));
        for (int k : new int[]{3, 5}) {
            int[] top = topK(nums, k);
            System.out.println("Top-" + k + ": " + Arrays.toString(top));
        }

        System.out.println("\n===== 4. Bottom-K 问题: 找最小的 K 个元素 =====");
        System.out.println("数组: " + Arrays.toString(nums));
        for (int k : new int[]{3, 5}) {
            int[] bottom = bottomK(nums, k);
            System.out.println("Bottom-" + k + ": " + Arrays.toString(bottom));
        }

        System.out.println("\n===== 5. Top-K 应用: 数据流中实时维护前3大 =====");
        int[] stream = {10, 5, 20, 3, 15, 8, 25, 1, 30, 12};
        System.out.println("数据流: " + Arrays.toString(stream));
        MinHeapPQ top3 = new MinHeapPQ(3);
        for (int val : stream) {
            if (top3.size() < 3) {
                top3.offer(val);
            } else if (val > top3.peek()) {
                top3.poll();
                top3.offer(val);
            }
            int[] current = top3.toArray();
            Arrays.sort(current);
            System.out.println("  插入" + val + " → 当前Top3: " + Arrays.toString(current));
        }
    }
}
// 预期输出:
// ===== 1. 优先队列(最小堆)演示 =====
// 插入: [5, 3, 8, 1, 9, 2, 7, 4, 6]
// 堆顶(最小): 1
// 依次出队(从小到大): 1 2 3 4 5 6 7 8 9
//
// ===== 2. 优先队列模拟任务调度 =====
// 任务优先级: [3, 1, 4, 2, 5]
// 执行顺序(按优先级): [1:修复Bug] [2:代码评审] [3:写文档] [4:开会] [5:部署]
//
// ===== 3. Top-K 问题: 找最大的 K 个元素 =====
// 数组: [3, 1, 5, 7, 2, 8, 6, 4, 9, 0, 10]
// Top-3: [10, 9, 8]
// Top-5: [10, 9, 8, 7, 6]
//
// ===== 4. Bottom-K 问题: 找最小的 K 个元素 =====
// 数组: [3, 1, 5, 7, 2, 8, 6, 4, 9, 0, 10]
// Bottom-3: [0, 1, 2]
// Bottom-5: [0, 1, 2, 3, 4]
//
// ===== 5. Top-K 应用: 数据流中实时维护前3大 =====
// 数据流: [10, 5, 20, 3, 15, 8, 25, 1, 30, 12]
//   插入10 → 当前Top3: [10]
//   插入5 → 当前Top3: [5, 10]
//   插入20 → 当前Top3: [5, 10, 20]
//   插入3 → 当前Top3: [5, 10, 20]
//   插入15 → 当前Top3: [10, 15, 20]
//   插入8 → 当前Top3: [10, 15, 20]
//   插入25 → 当前Top3: [15, 20, 25]
//   插入1 → 当前Top3: [15, 20, 25]
//   插入30 → 当前Top3: [20, 25, 30]
//   插入12 → 当前Top3: [20, 25, 30]
