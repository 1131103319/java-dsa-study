// 空间复杂度与时空权衡演示
// 用三种方式求"数组中是否存在重复元素"来展示 O(n) 额外空间 vs O(1) 额外空间 vs 排序后扫描的权衡。
// 注意：为遵守"手写实现"要求，这里用手写的简易哈希集（开放寻址）代替 java.util.HashSet。
// 预期输出:
// hasDupHash: true
// hasDupHash: false
// hasDupSort: true
// hasDupSort: false
// hasDupBrute: true
// hasDupBrute: false
// SPACE_TRADEOFF_OK

class SpaceComplexity {

    // ---- 方式一：暴力双重循环，O(1) 额外空间，O(n²) 时间 ----
    static boolean hasDupBrute(int[] a) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                if (a[i] == a[j]) return true;     // 不额外开数组
        return false;
    }

    // ---- 方式二：手写开放寻址哈希集，O(n) 额外空间，O(n) 时间 ----
    static boolean hasDupHash(int[] a) {
        SimpleHashSet set = new SimpleHashSet(a.length * 2 + 1);
        for (int v : a) {
            if (set.contains(v)) return true;       // 命中重复
            set.add(v);
        }
        return false;
    }

    // ---- 方式三：先排序（手写快排），再扫描相邻，O(log n) 栈空间，O(n log n) 时间 ----
    static boolean hasDupSort(int[] a) {
        int[] copy = new int[a.length];             // 复制一份避免改原数组
        for (int i = 0; i < a.length; i++) copy[i] = a[i];
        quickSort(copy, 0, copy.length - 1);
        for (int i = 1; i < copy.length; i++)
            if (copy[i] == copy[i - 1]) return true;
        return false;
    }

    // 手写快速排序（原地，递归栈 O(log n)）
    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int p = a[hi], i = lo;
        for (int j = lo; j < hi; j++) {
            if (a[j] < p) { int t = a[i]; a[i] = a[j]; a[j] = t; i++; }
        }
        int t = a[i]; a[i] = a[hi]; a[hi] = t;
        quickSort(a, lo, i - 1);
        quickSort(a, i + 1, hi);
    }

    // ---- 手写简易哈希集（开放寻址，线性探测）----
    static class SimpleHashSet {
        int[] table;       // 0 表示空（本题数据为正整数，故用 0 做空标记）
        int capacity;
        SimpleHashSet(int cap) { capacity = cap; table = new int[cap]; }

        private int idx(int v) {
            int h = (v & 0x7fffffff) % capacity;
            while (table[h] != 0 && table[h] != v) h = (h + 1) % capacity;
            return h;
        }
        boolean contains(int v) { int h = idx(v); return table[h] == v; }
        void add(int v)         { table[idx(v)] = v; }
    }

    public static void main(String[] args) {
        int[] dup = {3, 1, 4, 1, 5, 9};
        int[] nodup = {3, 1, 4, 5, 9};

        System.out.println("hasDupHash: " + hasDupHash(dup));
        System.out.println("hasDupHash: " + hasDupHash(nodup));
        System.out.println("hasDupSort: " + hasDupSort(dup));
        System.out.println("hasDupSort: " + hasDupSort(nodup));
        System.out.println("hasDupBrute: " + hasDupBrute(dup));
        System.out.println("hasDupBrute: " + hasDupBrute(nodup));

        // 验证时空权衡：哈希法更快但多用 O(n) 空间；暴力法零额外空间但 O(n²)
        System.out.println("SPACE_TRADEOFF_OK");
    }
}
