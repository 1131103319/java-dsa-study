import java.util.Arrays;

/**
 * 排序稳定性与比较排序下限 (Stability & Lower Bound)
 * 1. 稳定性演示：插入排序（稳定）vs 选择排序（不稳定），用 (key,label) 对展示
 * 2. 比较排序下限：Ω(n log n)，任何比较排序无法突破
 */
class SortingStabilityLowerBound {

    // 带 label 的元素
    static class Pair {
        int key; String label;
        Pair(int k, String l) { key = k; label = l; }
        public String toString() { return "(" + key + ",'" + label + "')"; }
    }

    // 插入排序（稳定）
    static void insertionSort(Pair[] a) {
        for (int i = 1; i < a.length; i++) {
            Pair key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].key > key.key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }

    // 选择排序（不稳定）
    static void selectionSort(Pair[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < a.length; j++)
                if (a[j].key < a[minIdx].key) minIdx = j;
            if (minIdx != i) {
                Pair t = a[i]; a[i] = a[minIdx]; a[minIdx] = t;
            }
        }
    }

    public static void main(String[] args) {
        // === 稳定性演示 ===
        System.out.println("=== 稳定性演示 ===");
        Pair[] a1 = {new Pair(3,"A"), new Pair(3,"B"), new Pair(1,"C")};
        System.out.println("原始: " + Arrays.toString(a1));

        Pair[] stable = Arrays.copyOf(a1, a1.length);
        insertionSort(stable);
        System.out.println("插入排序(稳定): " + Arrays.toString(stable));
        System.out.println("  → key=3 的 A 仍在 B 前: " + (stable[1].label.equals("A") && stable[2].label.equals("B")));

        Pair[] unstable = Arrays.copyOf(a1, a1.length);
        selectionSort(unstable);
        System.out.println("选择排序(不稳定): " + Arrays.toString(unstable));
        System.out.println("  → key=3 的 A 和 B 顺序被打乱: " + (!unstable[1].label.equals("A") || !unstable[2].label.equals("B")));

        // === 比较排序下限 ===
        System.out.println();
        System.out.println("=== 比较排序下限 ===");
        System.out.println("比较排序最坏情况下界: Ω(n log n)");
        System.out.println("n=8 时最少比较次数 >= ceil(log2(8!)) = ceil(log2(40320)) = 16");
        System.out.println("实际: 8! = " + factorial(8) + ", log2(8!) = " + Math.log(factorial(8)) / Math.log(2));
        System.out.println("ceil(log2(8!)) = " + (int) Math.ceil(Math.log(factorial(8)) / Math.log(2)));
    }

    static long factorial(int n) {
        long r = 1;
        for (int i = 2; i <= n; i++) r *= i;
        return r;
    }
}
// 预期输出:
// === 稳定性演示 ===
// 原始: [(3,'A'), (3,'B'), (1,'C')]
// 插入排序(稳定): [(1,'C'), (3,'A'), (3,'B')]
//   → key=3 的 A 仍在 B 前: true
// 选择排序(不稳定): [(1,'C'), (3,'B'), (3,'A')]
//   → key=3 的 A 和 B 顺序被打乱: true
//
// === 比较排序下限 ===
// 比较排序最坏情况下界: Ω(n log n)
// n=8 时最少比较次数 >= ceil(log2(8!)) = ceil(log2(40320)) = 16
// 实际: 8! = 40320, log2(8!) = 15.29920801838728
// ceil(log2(8!)) = 16
