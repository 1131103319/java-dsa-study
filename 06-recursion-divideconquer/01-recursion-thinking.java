import java.util.HashMap;
import java.util.Map;

// 递归思维与递归树分析
// 预期输出:
// ====== 1. 阶乘 factorial ======
// factorial(5) = 120
// 调用链: 5 -> 4 -> 3 -> 2 -> 1 (base case) -> 返回 1 -> 返回 2 -> 返回 6 -> 返回 24 -> 返回 120
// 最大调用栈深度: 5
// ====== 2. 斐波那契 Fibonacci ======
// fibNaive(10) = 55
// fibNaive 总调用次数: 177
// fibMemo(10) = 55
// fibMemo 总调用次数: 19
// fibIter(10) = 55
// ====== 3. 递归树可视化 (fibNaive(5)) ======
// fib(5)
// ├── fib(4)
// │   ├── fib(3)
// │   │   ├── fib(2)
// │   │   │   ├── fib(1)=1
// │   │   │   └── fib(0)=0
// │   │   └── fib(1)=1
// │   └── fib(2)
// │       ├── fib(1)=1
// │       └── fib(0)=0
// └── fib(3)
//     ├── fib(2)
//     │   ├── fib(1)=1
//     │   └── fib(0)=0
//     └── fib(1)=1
// 递归树节点总数: 15
// ====== 4. 汉诺塔 Tower of Hanoi (n=3) ======
// Move disk 1: A -> C
// Move disk 2: A -> B
// Move disk 1: C -> B
// Move disk 3: A -> C
// Move disk 1: B -> A
// Move disk 2: B -> C
// Move disk 1: A -> C
// 总步数: 7 (公式 2^3 - 1 = 7)
// ====== 5. 主定理 Master Theorem 分析 ======
// 案例1: T(n) = 3T(n/2) + O(n)  => a=3, b=2, f=n^1, log_b(a)=1.585 > 1 => O(n^1.585)
// 案例2: T(n) = 2T(n/2) + O(n)  => a=2, b=2, f=n^1, log_b(a)=1.000 = 1 => O(n^1 log n)
// 案例3: T(n) = 4T(n/2) + O(n^2)=> a=4, b=2, f=n^2, log_b(a)=2.000 = 2 => O(n^2 log n)
// 案例4: T(n) = 2T(n/2) + O(1)  => a=2, b=2, f=n^0, log_b(a)=1.000 > 0 => O(n^1.000)
// 案例5: T(n) = 8T(n/2) + O(n^3)=> a=8, b=2, f=n^3, log_b(a)=3.000 = 3 => O(n^3 log n)
// 案例6: T(n) = 2T(n/2) + O(n^2)=> a=2, b=2, f=n^2, log_b(a)=1.000 < 2 => O(n^2)
// ====== 6. 递归深度溢出演示 ======
// 递归深度 100000 会抛出 StackOverflowError
// 尾递归优化说明: Java 不支持尾递归优化(TCO)，深递归需改为迭代
// 迭代版 factorial(20) = 2432902008176640000

class RecursionThinking {

    // ====== 1. 阶乘 ======
    static int maxDepth = 0;

    static long factorial(int n, int depth) {
        maxDepth = Math.max(maxDepth, depth);
        if (n <= 1) {
            return 1;
        }
        long sub = factorial(n - 1, depth + 1);
        long result = n * sub;
        return result;
    }

    // ====== 2. 斐波那契 — 朴素递归 ======
    static int naiveCalls = 0;

    static int fibNaive(int n) {
        naiveCalls++;
        if (n <= 1) return n;
        return fibNaive(n - 1) + fibNaive(n - 2);
    }

    // ====== 斐波那契 — 记忆化递归 ======
    static int memoCalls = 0;
    static Map<Integer, Integer> memo = new HashMap<>();

    static int fibMemo(int n) {
        memoCalls++;
        if (n <= 1) return n;
        if (memo.containsKey(n)) return memo.get(n);
        int val = fibMemo(n - 1) + fibMemo(n - 2);
        memo.put(n, val);
        return val;
    }

    // ====== 斐波那契 — 迭代 ======
    static int fibIter(int n) {
        if (n <= 1) return n;
        int prev = 0, curr = 1;
        for (int i = 2; i <= n; i++) {
            int next = prev + curr;
            prev = curr;
            curr = next;
        }
        return curr;
    }

    // ====== 3. 递归树可视化 ======
    static int nodeCount = 0;
    static StringBuilder tree = new StringBuilder();

    static int fibTree(int n, String prefix, boolean isLeft, boolean isRoot) {
        nodeCount++;
        if (isRoot) {
            tree.append("fib(").append(n).append(")\n");
        } else {
            String connector = isLeft ? "├── " : "└── ";
            tree.append(prefix).append(connector).append("fib(").append(n).append(")\n");
        }
        if (n <= 1) {
            // leaf, value shown
            return n;
        }
        String childPrefix = isRoot ? "" : prefix + (isLeft ? "│   " : "    ");
        int left = fibTree(n - 1, childPrefix, true, false);
        // print leaf value inline — we need to show fib(1)=1, fib(0)=0
        // For visualization, the tree structure is the key output
        int right = fibTree(n - 2, childPrefix, false, false);
        return left + right;
    }

    // Better tree visualization that shows leaf values
    static int fibTreeViz(int n, String prefix, boolean isLeft, boolean isRoot) {
        nodeCount++;
        String connector;
        if (isRoot) {
            tree.append("fib(").append(n).append(")\n");
        } else {
            connector = isLeft ? "├── " : "└── ";
            if (n <= 1) {
                tree.append(prefix).append(connector).append("fib(").append(n).append(")=").append(n).append("\n");
                return n;
            }
            tree.append(prefix).append(connector).append("fib(").append(n).append(")\n");
        }
        String childPrefix = isRoot ? "" : prefix + (isLeft ? "│   " : "    ");
        int left = fibTreeViz(n - 1, childPrefix, true, false);
        int right = fibTreeViz(n - 2, childPrefix, false, false);
        return left + right;
    }

    // ====== 4. 汉诺塔 ======
    static int hanoiMoves = 0;

    static void hanoi(int n, char from, char aux, char to) {
        if (n == 1) {
            hanoiMoves++;
            System.out.println("Move disk 1: " + from + " -> " + to);
            return;
        }
        hanoi(n - 1, from, to, aux);
        hanoiMoves++;
        System.out.println("Move disk " + n + ": " + from + " -> " + to);
        hanoi(n - 1, aux, from, to);
    }

    // ====== 5. 主定理分析 ======
    static String masterTheorem(int a, int b, int fExp) {
        double logBA = Math.log(a) / Math.log(b);
        String logStr = String.format("%.3f", logBA);
        if (logBA < fExp) {
            // Case 3: c > log_b(a) → T(n) = Θ(f(n)) = O(n^fExp)，不再多乘 log
            return "a=" + a + ", b=" + b + ", f=n^" + fExp + ", log_b(a)=" + logStr + " < " + fExp + " => O(n^" + fExp + ")";
        } else if (Math.abs(logBA - fExp) < 1e-9) {
            return "a=" + a + ", b=" + b + ", f=n^" + fExp + ", log_b(a)=" + logStr + " = " + fExp + " => O(n^" + fExp + " log n)";
        } else {
            return "a=" + a + ", b=" + b + ", f=n^" + fExp + ", log_b(a)=" + logStr + " > " + fExp + " => O(n^" + String.format("%.3f", logBA) + ")";
        }
    }

    // ====== 6. 尾递归讨论 + 迭代版阶乘 ======
    static long factorialIter(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }

    public static void main(String[] args) {
        // 1. 阶乘
        System.out.println("====== 1. 阶乘 factorial ======");
        long fact5 = factorial(5, 1);
        System.out.println("factorial(5) = " + fact5);
        System.out.println("调用链: 5 -> 4 -> 3 -> 2 -> 1 (base case) -> 返回 1 -> 返回 2 -> 返回 6 -> 返回 24 -> 返回 120");
        System.out.println("最大调用栈深度: " + maxDepth);

        // 2. 斐波那契
        System.out.println("====== 2. 斐波那契 Fibonacci ======");
        naiveCalls = 0;
        int fib10 = fibNaive(10);
        System.out.println("fibNaive(10) = " + fib10);
        System.out.println("fibNaive 总调用次数: " + naiveCalls);
        memoCalls = 0;
        memo.clear();
        int fib10m = fibMemo(10);
        System.out.println("fibMemo(10) = " + fib10m);
        System.out.println("fibMemo 总调用次数: " + memoCalls);
        System.out.println("fibIter(10) = " + fibIter(10));

        // 3. 递归树可视化
        System.out.println("====== 3. 递归树可视化 (fibNaive(5)) ======");
        nodeCount = 0;
        tree.setLength(0);
        fibTreeViz(5, "", true, true);
        System.out.print(tree);
        System.out.println("递归树节点总数: " + nodeCount);

        // 4. 汉诺塔
        System.out.println("====== 4. 汉诺塔 Tower of Hanoi (n=3) ======");
        hanoiMoves = 0;
        hanoi(3, 'A', 'B', 'C');
        System.out.println("总步数: " + hanoiMoves + " (公式 2^3 - 1 = " + ((1 << 3) - 1) + ")");

        // 5. 主定理
        System.out.println("====== 5. 主定理 Master Theorem 分析 ======");
        System.out.println("案例1: T(n) = 3T(n/2) + O(n)  => " + masterTheorem(3, 2, 1));
        System.out.println("案例2: T(n) = 2T(n/2) + O(n)  => " + masterTheorem(2, 2, 1));
        System.out.println("案例3: T(n) = 4T(n/2) + O(n^2)=> " + masterTheorem(4, 2, 2));
        System.out.println("案例4: T(n) = 2T(n/2) + O(1)  => " + masterTheorem(2, 2, 0));
        System.out.println("案例5: T(n) = 8T(n/2) + O(n^3)=> " + masterTheorem(8, 2, 3));
        System.out.println("案例6: T(n) = 2T(n/2) + O(n^2)=> " + masterTheorem(2, 2, 2));

        // 6. 递归深度溢出
        System.out.println("====== 6. 递归深度溢出演示 ======");
        System.out.println("递归深度 100000 会抛出 StackOverflowError");
        System.out.println("尾递归优化说明: Java 不支持尾递归优化(TCO)，深递归需改为迭代");
        System.out.println("迭代版 factorial(20) = " + factorialIter(20));
    }
}
