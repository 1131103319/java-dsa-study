import java.util.Arrays;

/**
 * 斐波那契查找 (Fibonacci Search)
 * 用斐波那契数列替代二分来划分区间，分割比例为黄金比。
 * 与二分类似 O(log n)，但只做加减法不做除法（硬件友好）。
 */
class FibonacciSearch {

    static int fibSearch(int[] a, int key) {
        int n = a.length;
        int fib2 = 0; // F(k-2)
        int fib1 = 1; // F(k-1)
        int fib = 1;  // F(k)

        while (fib < n) {
            fib2 = fib1;
            fib1 = fib;
            fib = fib1 + fib2;
        }
        System.out.println("  初始: fib=" + fib + " fib1=" + fib1 + " fib2=" + fib2);

        int offset = -1;
        while (fib > 1) {
            int i = Math.min(offset + fib2, n - 1);
            System.out.println("  i=" + i + " a[i]=" + a[i] + " (fib=" + fib + " fib1=" + fib1 + " fib2=" + fib2 + ")");
            if (a[i] < key) {
                fib = fib1;
                fib1 = fib2;
                fib2 = fib - fib1;
                offset = i;
            } else if (a[i] > key) {
                fib = fib2;
                fib1 = fib1 - fib2;
                fib2 = fib - fib1;
            } else {
                return i;
            }
        }
        if (fib1 == 1 && offset + 1 < n && a[offset + 1] == key) {
            return offset + 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {10, 22, 35, 40, 45, 50, 80, 82, 85, 90, 100};
        System.out.println("数组: " + Arrays.toString(a));

        System.out.println("查找 85:");
        System.out.println("结果: " + fibSearch(a, 85));

        System.out.println("查找 86:");
        System.out.println("结果: " + fibSearch(a, 86));
    }
}
// 预期输出:
// 数组: [10, 22, 35, 40, 45, 50, 80, 82, 85, 90, 100]
// 查找 85:
//   初始: fib=13 fib1=8 fib2=5
//   i=4 a[i]=45 (fib=13 fib1=8 fib2=5)
//   i=7 a[i]=82 (fib=8 fib1=5 fib2=3)
//   i=9 a[i]=90 (fib=5 fib1=3 fib2=2)
//   i=8 a[i]=85 (fib=2 fib1=1 fib2=1)
// 结果: 8
// 查找 86:
//   初始: fib=13 fib1=8 fib2=5
//   i=4 a[i]=45 (fib=13 fib1=8 fib2=5)
//   i=7 a[i]=82 (fib=8 fib1=5 fib2=3)
//   i=9 a[i]=90 (fib=5 fib1=3 fib2=2)
//   i=8 a[i]=85 (fib=2 fib1=1 fib2=1)
// 结果: -1
