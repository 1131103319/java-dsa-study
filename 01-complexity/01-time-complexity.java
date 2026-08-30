// 时间复杂度演示：大O表示法 / 最好·最坏·平均 / 均摊分析
// 本文件用一个手写的"动态栈 push/pop"来演示均摊，用线性/二分搜索演示最好最坏。
// 预期输出:
// linearSearch found at index: 4
// linearSearch best-case (target at 0): 0
// linearSearch worst-case (target not found): -1
// binarySearch found at index: 4
// binarySearch best-case (mid hit): 2
// binarySearch worst-case (not found): -1
// stack pushes 8 elements, size=8, capacity=8
// stack pops 4 elements, last popped=5
// stack pushes 1 more, size=5, capacity=8
// AMORTIZED_OK

class TimeComplexity {

    // ---- 线性搜索：最好 O(1)，最坏 O(n)，平均 O(n) ----
    static int linearSearch(int[] arr, int target) {
        for (int i = 0; i < arr.length; i++) { // 最多走 n 次
            if (arr[i] == target) return i;     // 命中即返回
        }
        return -1;
    }

    // ---- 二分搜索（迭代）：最好 O(1)，最坏 O(log n)，平均 O(log n) ----
    static int binarySearch(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {                  // 每次把区间折半
            int mid = lo + (hi - lo) / 2;   // 防溢出写法
            if (sorted[mid] == target) return mid;
            else if (sorted[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    // ---- 手写动态栈：演示均摊 O(1) ----
    // 倍增扩容策略：满了就翻倍。n 次 push 中扩容总拷贝次数 < 2n，
    // 所以单次 push 均摊 O(1)，尽管单次扩容那一步是 O(n)。
    static class IntStack {
        int[] data;
        int size = 0;

        IntStack(int initCap) { data = new int[initCap]; }

        void push(int v) {
            if (size == data.length) {       // 触发扩容
                int[] bigger = new int[data.length * 2];
                for (int i = 0; i < size; i++) bigger[i] = data[i]; // O(n) 拷贝
                data = bigger;
            }
            data[size++] = v;                // O(1) 写入
        }

        int pop() { return data[--size]; }   // O(1)

        int capacity() { return data.length; }
    }

    public static void main(String[] args) {
        // 线性搜索
        int[] a = {10, 20, 30, 40, 50};
        System.out.println("linearSearch found at index: " + linearSearch(a, 50)); // 最坏 n 步
        System.out.println("linearSearch best-case (target at 0): " + linearSearch(a, 10)); // 最好 1 步
        System.out.println("linearSearch worst-case (target not found): " + linearSearch(a, 999));

        // 二分搜索
        int[] s = {10, 20, 30, 40, 50};
        System.out.println("binarySearch found at index: " + binarySearch(s, 50));
        System.out.println("binarySearch best-case (mid hit): " + binarySearch(s, 30)); // 第一次 mid 就命中
        System.out.println("binarySearch worst-case (not found): " + binarySearch(s, 999));

        // 均摊演示：push 8 个元素到初始容量 1 的栈
        IntStack st = new IntStack(1);
        for (int i = 1; i <= 8; i++) st.push(i);
        System.out.println("stack pushes 8 elements, size=" + st.size + ", capacity=" + st.capacity());

        int last = 0;
        for (int i = 0; i < 4; i++) last = st.pop();
        System.out.println("stack pops 4 elements, last popped=" + last);

        st.push(100);
        System.out.println("stack pushes 1 more, size=" + st.size + ", capacity=" + st.capacity());

        // 均摊验证：n 次 push 总操作数应 <= 2n（n 次 push + n 次拷贝上限）
        int n = 1024;
        IntStack st2 = new IntStack(1);
        long ops = 0;
        for (int i = 0; i < n; i++) {
            if (st2.size == st2.data.length) ops += st2.size; // 扩容拷贝次数
            st2.push(i);
            ops++; // 写入
        }
        System.out.println(ops <= 2L * n ? "AMORTIZED_OK" : "AMORTIZED_FAIL");
    }
}
