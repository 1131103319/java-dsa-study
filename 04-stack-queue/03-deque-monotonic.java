// 双端队列 Deque 与单调栈/单调队列
// 预期输出:
// === ArrayDeque 演示 ===
// addFirst(1): [1]
// addLast(2): [1, 2]
// addFirst(0): [0, 1, 2]
// addLast(3): [0, 1, 2, 3]
// peekFirst: 0
// peekLast: 3
// removeFirst: 0
// removeLast: 3
// size: 2
// pollFirst: 1
// pollLast: 2
// isEmpty: true
// === 扩容测试 ===
// 插入 20 个元素后 size=20, 容量从 4 扩到 32
// === 单调栈：下一个更大元素 ===
// 数组: [2, 1, 2, 4, 3]
// nextGreater: [4, 2, 4, -1, -1]
// === 单调栈：每日温度 ===
// 温度: [73, 74, 75, 71, 69, 72, 76, 73]
// 等几天: [1, 1, 4, 2, 1, 1, 0, 0]
// === 单调栈：柱状图最大矩形 ===
// 柱高: [2, 1, 5, 6, 2, 3]
// 最大矩形面积: 10
// === 单调队列：滑动窗口最大值 ===
// 数组: [1, 3, -1, -3, 5, 3, 6, 7], k=3
// 窗口 [1, 3, -1] -> max=3
// 窗口 [3, -1, -3] -> max=3
// 窗口 [-1, -3, 5] -> max=5
// 窗口 [-3, 5, 3] -> max=5
// 窗口 [5, 3, 6] -> max=6
// 窗口 [3, 6, 7] -> max=7
// 结果: [3, 3, 5, 5, 6, 7]
// === 单调队列：滑动窗口最小值 ===
// 结果: [-1, -3, -3, -3, 3, 3]

import java.util.NoSuchElementException;

/** 手写双端队列（动态数组实现） */
class MyArrayDeque<E> {
    private Object[] data;
    private int head; // 队首下标
    private int tail; // 下一个写入位置
    private int count;
    private static final int DEFAULT_CAP = 4;

    MyArrayDeque() {
        data = new Object[DEFAULT_CAP];
        head = 0;
        tail = 0;
        count = 0;
    }

    void addFirst(E e) {
        ensureCap();
        head = (head - 1 + data.length) % data.length;
        data[head] = e;
        count++;
    }

    void addLast(E e) {
        ensureCap();
        data[tail] = e;
        tail = (tail + 1) % data.length;
        count++;
    }

    @SuppressWarnings("unchecked")
    E removeFirst() {
        if (count == 0) throw new NoSuchElementException("deque is empty");
        E v = (E) data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        count--;
        return v;
    }

    @SuppressWarnings("unchecked")
    E removeLast() {
        if (count == 0) throw new NoSuchElementException("deque is empty");
        tail = (tail - 1 + data.length) % data.length;
        E v = (E) data[tail];
        data[tail] = null;
        count--;
        return v;
    }

    @SuppressWarnings("unchecked")
    E peekFirst() {
        if (count == 0) throw new NoSuchElementException("deque is empty");
        return (E) data[head];
    }

    @SuppressWarnings("unchecked")
    E peekLast() {
        if (count == 0) throw new NoSuchElementException("deque is empty");
        return (E) data[(tail - 1 + data.length) % data.length];
    }

    int size() { return count; }
    boolean isEmpty() { return count == 0; }

    /** 返回当前内部数组容量（用于演示扩容） */
    int capacity() { return data.length; }

    /** 从前到后打印元素 */
    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            int idx = (head + i) % data.length;
            sb.append(data[idx]);
            if (i < count - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    private void ensureCap() {
        if (count == data.length) {
            resize(data.length * 2);
        }
    }

    private void resize(int newCap) {
        Object[] nd = new Object[newCap];
        for (int i = 0; i < count; i++) {
            nd[i] = data[(head + i) % data.length];
        }
        data = nd;
        head = 0;
        tail = count;
    }
}

/** 单调栈：从左到右维护递减栈，找下一个更大元素 */
class MonotonicStack {

    /** 找每个元素右边第一个比它大的元素下标，没有则 -1 */
    static int[] nextGreaterElement(int[] nums) {
        int n = nums.length;
        int[] result = new int[n];
        java.util.Deque<Integer> stack = new java.util.ArrayDeque<>();
        // 用手写栈也可以，这里用标准库演示算法逻辑
        // 栈存下标，栈中下标对应的值保持递减
        for (int i = 0; i < n; i++) {
            while (!stack.isEmpty() && nums[stack.peek()] < nums[i]) {
                int idx = stack.pop();
                result[idx] = nums[i]; // nums[i] 是 nums[idx] 的下一个更大元素
            }
            stack.push(i);
        }
        while (!stack.isEmpty()) {
            result[stack.pop()] = -1;
        }
        return result;
    }

    /** 每日温度：等几天才能等到更高温度 */
    static int[] dailyTemperatures(int[] temps) {
        int n = temps.length;
        int[] result = new int[n];
        java.util.Deque<Integer> stack = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!stack.isEmpty() && temps[stack.peek()] < temps[i]) {
                int idx = stack.pop();
                result[idx] = i - idx;
            }
            stack.push(i);
        }
        // 栈中剩余的都是没有更高温度的，result 默认 0
        return result;
    }

    /** 柱状图最大矩形面积：单调递增栈 */
    static int largestRectangleArea(int[] heights) {
        int n = heights.length;
        // 哨兵技巧：在两端加高度 0 的虚拟柱，避免栈残留处理
        int[] h = new int[n + 2];
        System.arraycopy(heights, 0, h, 1, n);
        h[0] = 0;
        h[n + 1] = 0;

        java.util.Deque<Integer> stack = new java.util.ArrayDeque<>();
        int maxArea = 0;
        for (int i = 0; i < h.length; i++) {
            while (!stack.isEmpty() && h[stack.peek()] > h[i]) {
                int height = h[stack.pop()];
                int width = i - stack.peek() - 1;
                maxArea = Math.max(maxArea, height * width);
            }
            stack.push(i);
        }
        return maxArea;
    }
}

/** 单调队列：双端队列维护窗口极值 */
class MonotonicQueue {

    /** 滑动窗口最大值：维护递减的双端队列 */
    static int[] maxSlidingWindow(int[] nums, int k) {
        int n = nums.length;
        int[] result = new int[n - k + 1];
        // 队列存下标，对应值保持递减
        java.util.Deque<Integer> dq = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            // 1. 移除超出窗口的队首
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) {
                dq.pollFirst();
            }
            // 2. 从队尾移除所有比当前小的（它们不可能再成为最大值）
            while (!dq.isEmpty() && nums[dq.peekLast()] <= nums[i]) {
                dq.pollLast();
            }
            // 3. 当前下标入队
            dq.addLast(i);
            // 4. 窗口形成后，队首就是最大值
            if (i >= k - 1) {
                result[i - k + 1] = nums[dq.peekFirst()];
            }
        }
        return result;
    }

    /** 滑动窗口最小值：维护递增的双端队列 */
    static int[] minSlidingWindow(int[] nums, int k) {
        int n = nums.length;
        int[] result = new int[n - k + 1];
        java.util.Deque<Integer> dq = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) {
                dq.pollFirst();
            }
            while (!dq.isEmpty() && nums[dq.peekLast()] >= nums[i]) {
                dq.pollLast();
            }
            dq.addLast(i);
            if (i >= k - 1) {
                result[i - k + 1] = nums[dq.peekFirst()];
            }
        }
        return result;
    }
}

/** 演示主类 */
class DequeMonotonic {
    public static void main(String[] args) {
        System.out.println("=== ArrayDeque 演示 ===");
        MyArrayDeque<Integer> dq = new MyArrayDeque<>();
        dq.addFirst(1);
        System.out.println("addFirst(1): " + dq);
        dq.addLast(2);
        System.out.println("addLast(2): " + dq);
        dq.addFirst(0);
        System.out.println("addFirst(0): " + dq);
        dq.addLast(3);
        System.out.println("addLast(3): " + dq);
        System.out.println("peekFirst: " + dq.peekFirst());
        System.out.println("peekLast: " + dq.peekLast());
        System.out.println("removeFirst: " + dq.removeFirst());
        System.out.println("removeLast: " + dq.removeLast());
        System.out.println("size: " + dq.size());
        System.out.println("pollFirst: " + dq.removeFirst());
        System.out.println("pollLast: " + dq.removeLast());
        System.out.println("isEmpty: " + dq.isEmpty());

        System.out.println("=== 扩容测试 ===");
        MyArrayDeque<Integer> dq2 = new MyArrayDeque<>();
        int initialCap = dq2.capacity();
        for (int i = 0; i < 20; i++) dq2.addLast(i);
        System.out.println("插入 20 个元素后 size=" + dq2.size()
            + ", 容量从 " + initialCap + " 扩到 " + dq2.capacity());

        System.out.println("=== 单调栈：下一个更大元素 ===");
        int[] arr = {2, 1, 2, 4, 3};
        System.out.println("数组: " + java.util.Arrays.toString(arr));
        int[] nge = MonotonicStack.nextGreaterElement(arr);
        System.out.println("nextGreater: " + java.util.Arrays.toString(nge));

        System.out.println("=== 单调栈：每日温度 ===");
        int[] temps = {73, 74, 75, 71, 69, 72, 76, 73};
        System.out.println("温度: " + java.util.Arrays.toString(temps));
        int[] wait = MonotonicStack.dailyTemperatures(temps);
        System.out.println("等几天: " + java.util.Arrays.toString(wait));

        System.out.println("=== 单调栈：柱状图最大矩形 ===");
        int[] heights = {2, 1, 5, 6, 2, 3};
        System.out.println("柱高: " + java.util.Arrays.toString(heights));
        System.out.println("最大矩形面积: " + MonotonicStack.largestRectangleArea(heights));

        System.out.println("=== 单调队列：滑动窗口最大值 ===");
        int[] win = {1, 3, -1, -3, 5, 3, 6, 7};
        int k = 3;
        System.out.println("数组: " + java.util.Arrays.toString(win) + ", k=" + k);
        int[] wmax = MonotonicQueue.maxSlidingWindow(win, k);
        for (int i = 0; i < wmax.length; i++) {
            int lo = i, hi = i + k - 1;
            StringBuilder sb = new StringBuilder("窗口 [");
            for (int j = lo; j <= hi; j++) {
                sb.append(win[j]);
                if (j < hi) sb.append(", ");
            }
            sb.append("] -> max=").append(wmax[i]);
            System.out.println(sb);
        }
        System.out.println("结果: " + java.util.Arrays.toString(wmax));

        System.out.println("=== 单调队列：滑动窗口最小值 ===");
        int[] wmin = MonotonicQueue.minSlidingWindow(win, k);
        System.out.println("结果: " + java.util.Arrays.toString(wmin));
    }
}
